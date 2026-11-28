package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.model.PlayerUiState
import com.example.data.model.QueueTrack
import com.example.data.model.RepeatModeState
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuranPlayerController(
    private val context: Context,
    private val repository: QuranRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var progressJob: Job? = null
    private var pendingAction: ((MediaController) -> Unit)? = null
    private var accumulatedTickSeconds = 0
    private var lastSavedSnapshotTick = 0

    init {
        connectController()
    }

    private fun connectController() {
        val sessionToken = SessionToken(
            context,
            ComponentName(context, QuranPlaybackService::class.java)
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { mediaController ->
                    controller = mediaController
                    attachListener(mediaController)
                    pendingAction?.invoke(mediaController)
                    pendingAction = null
                    startProgressLoop()
                }.onFailure { err ->
                    _state.update {
                        it.copy(errorMessage = "Audio service unavailable: ${err.localizedMessage ?: "Unknown error"}")
                    }
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    private fun attachListener(player: Player) {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                _state.update {
                    it.copy(
                        isBuffering = buffering,
                        activeReaderAyahGlobal = if (playbackState == Player.STATE_ENDED) null else it.activeReaderAyahGlobal
                    )
                }
                if (playbackState == Player.STATE_READY) {
                    _state.update { it.copy(errorMessage = null, durationMs = player.duration.coerceAtLeast(0L)) }
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val idx = player.currentMediaItemIndex
                val queue = _state.value.queue
                val track = queue.getOrNull(idx)
                _state.update {
                    it.copy(
                        currentIndex = idx.coerceAtLeast(0),
                        currentTrack = track ?: it.currentTrack,
                        activeReaderAyahGlobal = track?.globalAyahNumber,
                        errorMessage = null
                    )
                }
                if (track != null && !track.isSingleAyah) {
                    scope.launch {
                        repository.recordPlaybackStarted(
                            surahNumber = track.surahNumber,
                            reciterId = track.reciterId,
                            reciterName = track.reciterName
                        )
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Audio unavailable for this stream right now. Try another reciter or check connection."
                    )
                }
            }
        })
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                delay(500L)
                val player = controller ?: continue
                val pos = player.currentPosition.coerceAtLeast(0L)
                val dur = player.duration.coerceAtLeast(0L)
                _state.update {
                    it.copy(
                        positionMs = pos,
                        durationMs = dur,
                        isPlaying = player.isPlaying
                    )
                }
                if (player.isPlaying) {
                    accumulatedTickSeconds++
                    if (accumulatedTickSeconds >= 2) {
                        accumulatedTickSeconds = 0
                        repository.addListeningSeconds(1L)
                    }
                    lastSavedSnapshotTick++
                    if (lastSavedSnapshotTick >= 6) {
                        lastSavedSnapshotTick = 0
                        val track = _state.value.currentTrack
                        if (track != null && !track.isSingleAyah) {
                            repository.saveLastPlayback(
                                surahNumber = track.surahNumber,
                                reciterId = track.reciterId,
                                positionMs = pos,
                                durationMs = dur
                            )
                        }
                    }
                }
            }
        }
    }

    fun playQueue(
        tracks: List<QueueTrack>,
        startIndex: Int = 0,
        startPositionMs: Long = 0L
    ) {
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        val firstTrack = tracks[safeIndex]
        _state.update {
            it.copy(
                queue = tracks,
                currentIndex = safeIndex,
                currentTrack = firstTrack,
                isBuffering = true,
                errorMessage = null,
                activeReaderAyahGlobal = firstTrack.globalAyahNumber
            )
        }
        val mediaItems = tracks.map { it.toMediaItem() }
        withController { player ->
            player.setMediaItems(mediaItems, safeIndex, startPositionMs)
            player.setPlaybackSpeed(_state.value.playbackSpeed)
            player.prepare()
            player.play()
        }
        if (!firstTrack.isSingleAyah) {
            scope.launch {
                repository.recordPlaybackStarted(
                    surahNumber = firstTrack.surahNumber,
                    reciterId = firstTrack.reciterId,
                    reciterName = firstTrack.reciterName
                )
                repository.saveLastPlayback(
                    surahNumber = firstTrack.surahNumber,
                    reciterId = firstTrack.reciterId,
                    positionMs = startPositionMs,
                    durationMs = 0L
                )
            }
        }
    }

    fun togglePlayPause() {
        withController { player ->
            if (player.isPlaying) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_IDLE && _state.value.queue.isNotEmpty()) {
                    val items = _state.value.queue.map { it.toMediaItem() }
                    player.setMediaItems(items, _state.value.currentIndex, _state.value.positionMs)
                    player.prepare()
                }
                player.play()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        withController { player ->
            player.seekTo(positionMs.coerceAtLeast(0L))
            _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
        }
    }

    fun skipNext() {
        withController { player ->
            if (player.hasNextMediaItem()) {
                player.seekToNextMediaItem()
            }
        }
    }

    fun skipPrevious() {
        withController { player ->
            if (player.currentPosition > 4000L) {
                player.seekTo(0L)
            } else if (player.hasPreviousMediaItem()) {
                player.seekToPreviousMediaItem()
            }
        }
    }

    fun jumpToQueueIndex(index: Int) {
        val queue = _state.value.queue
        if (index !in queue.indices) return
        withController { player ->
            player.seekTo(index, 0L)
            player.play()
        }
    }

    fun removeFromQueue(index: Int) {
        val queue = _state.value.queue.toMutableList()
        if (index !in queue.indices || queue.size <= 1) return
        queue.removeAt(index)
        val currentIdx = _state.value.currentIndex
        val newCurrentIdx = when {
            index < currentIdx -> currentIdx - 1
            index == currentIdx -> currentIdx.coerceAtMost(queue.lastIndex)
            else -> currentIdx
        }
        _state.update {
            it.copy(
                queue = queue,
                currentIndex = newCurrentIdx,
                currentTrack = queue.getOrNull(newCurrentIdx)
            )
        }
        withController { player ->
            player.removeMediaItem(index)
        }
    }

    fun addToQueue(track: QueueTrack) {
        val updated = _state.value.queue + track
        _state.update { it.copy(queue = updated) }
        withController { player ->
            player.addMediaItem(track.toMediaItem())
            if (updated.size == 1) {
                player.prepare()
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        withController { player ->
            player.setPlaybackSpeed(speed)
        }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatModeState.OFF -> RepeatModeState.REPEAT_ALL
            RepeatModeState.REPEAT_ALL -> RepeatModeState.REPEAT_ONE
            RepeatModeState.REPEAT_ONE -> RepeatModeState.OFF
        }
        _state.update { it.copy(repeatMode = next) }
        withController { player ->
            player.repeatMode = when (next) {
                RepeatModeState.OFF -> Player.REPEAT_MODE_OFF
                RepeatModeState.REPEAT_ALL -> Player.REPEAT_MODE_ALL
                RepeatModeState.REPEAT_ONE -> Player.REPEAT_MODE_ONE
            }
        }
    }

    fun toggleShuffle() {
        val next = !_state.value.shuffleEnabled
        _state.update { it.copy(shuffleEnabled = next) }
        withController { player ->
            player.shuffleModeEnabled = next
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun withController(action: (MediaController) -> Unit) {
        val c = controller
        if (c != null) {
            action(c)
        } else {
            pendingAction = action
        }
    }

    private fun QueueTrack.toMediaItem(): MediaItem {
        val subtitle = if (isSingleAyah && ayahNumberInSurah != null) {
            "$reciterName · Verse $ayahNumberInSurah"
        } else {
            reciterName
        }
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle("$surahNumber. $surahNameEnglish")
            .setArtist(subtitle)
            .setAlbumTitle("LOVE QURAN")
        if (!reciterPhotoUrl.isNullOrBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(reciterPhotoUrl))
        }
        return MediaItem.Builder()
            .setUri(audioUrl)
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }
}
