package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.model.BackgroundTheme
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ScenicBackground(
    theme: BackgroundTheme,
    animationsEnabled: Boolean,
    overlayStrength: Float = 0.62f,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scenic_motion")

    val driftPhase by if (animationsEnabled) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 26000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "drift_phase"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val breatheScale by if (animationsEnabled) {
        infiniteTransition.animateFloat(
            initialValue = 1.05f,
            targetValue = 1.13f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathe_scale"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1.04f) }
    }

    val panX = if (animationsEnabled) sin(driftPhase * 2f * PI.toFloat()) * 18f else 0f
    val panY = if (animationsEnabled) cos(driftPhase * 2f * PI.toFloat()) * 12f else 0f

    Box(modifier = modifier.fillMaxSize().background(ObsidianBlack)) {
        Crossfade(
            targetState = theme,
            animationSpec = tween(durationMillis = 900),
            label = "bg_theme_crossfade"
        ) { activeTheme ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (activeTheme) {
                    BackgroundTheme.MOUNTAIN_MIST -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_bg_mountain_mist),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = breatheScale
                                    scaleY = breatheScale
                                    translationX = panX
                                    translationY = panY
                                }
                        )
                    }

                    BackgroundTheme.MADINAH_ATMOSPHERE -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_bg_madinah_atmosphere),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = breatheScale
                                    scaleY = breatheScale
                                    translationX = panX * 0.8f
                                    translationY = panY * 0.8f
                                }
                        )
                    }

                    BackgroundTheme.NIGHT_SKY -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_bg_night_sky),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = breatheScale
                                    scaleY = breatheScale
                                    translationX = panX * 0.6f
                                    translationY = panY * 0.6f
                                }
                        )
                    }

                    BackgroundTheme.RAINY_MOUNTAINS -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_bg_rainy_mountains),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = breatheScale
                                    scaleY = breatheScale
                                    translationX = panX
                                    translationY = panY
                                }
                        )
                    }

                    BackgroundTheme.PEACEFUL_NATURE -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFF061522),
                                            Color(0xFF0B2532),
                                            Color(0xFF0A172D),
                                            ObsidianBlack
                                        )
                                    )
                                )
                        )
                    }

                    BackgroundTheme.DARK_MINIMAL -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            DeepMidnightNavy,
                                            Color(0xFF0D0924),
                                            ObsidianBlack
                                        )
                                    )
                                )
                        )
                    }
                }

                // Atmospheric Canvas overlays (mist, stars, rain, lantern motes, aurora)
                AtmosphericCanvasOverlay(
                    theme = activeTheme,
                    phase = driftPhase,
                    animationsEnabled = animationsEnabled
                )

                // Readability dark gradient scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = (overlayStrength * 0.72f).coerceIn(0.25f, 0.9f)),
                                    DeepMidnightNavy.copy(alpha = (overlayStrength * 0.55f).coerceIn(0.2f, 0.85f)),
                                    ObsidianBlack.copy(alpha = (overlayStrength + 0.18f).coerceIn(0.45f, 0.94f))
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun AtmosphericCanvasOverlay(
    theme: BackgroundTheme,
    phase: Float,
    animationsEnabled: Boolean
) {
    val stars = remember {
        List(32) { idx ->
            Triple(
                ((idx * 73 + 17) % 100) / 100f,
                ((idx * 41 + 29) % 100) / 100f,
                (idx % 3 + 1) * 1.1f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (theme) {
            BackgroundTheme.MOUNTAIN_MIST -> {
                // Drifting mist clouds & soft lavender sunlight glow
                val mistOffset1 = if (animationsEnabled) (phase * w * 0.35f) else 0f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SoftLavender.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.3f + mistOffset1 % (w * 0.3f), h * 0.25f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.3f + mistOffset1 % (w * 0.3f), h * 0.25f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(w * 0.75f - mistOffset1 % (w * 0.25f), h * 0.65f),
                        radius = w * 0.55f
                    ),
                    center = Offset(w * 0.75f - mistOffset1 % (w * 0.25f), h * 0.65f),
                    radius = w * 0.55f
                )
            }

            BackgroundTheme.MADINAH_ATMOSPHERE -> {
                // Soft golden lantern motes rising gently
                stars.take(18).forEachIndexed { idx, (rx, ry, r) ->
                    val driftY = if (animationsEnabled) ((ry - phase * 0.25f + 1f) % 1f) else ry
                    val pulse = if (animationsEnabled) {
                        0.25f + 0.35f * sin((phase * 2f * PI.toFloat()) + idx)
                    } else 0.35f
                    drawCircle(
                        color = SacredGold.copy(alpha = pulse.coerceIn(0.08f, 0.55f)),
                        radius = r * 2.2f,
                        center = Offset(rx * w, driftY * h * 0.85f)
                    )
                }
            }

            BackgroundTheme.NIGHT_SKY -> {
                // Subtle twinkling stars
                stars.forEachIndexed { idx, (rx, ry, r) ->
                    val twinkle = if (animationsEnabled) {
                        0.3f + 0.5f * sin((phase * 4f * PI.toFloat()) + idx * 0.9f)
                    } else 0.55f
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle.coerceIn(0.15f, 0.85f)),
                        radius = r,
                        center = Offset(rx * w, ry * h * 0.75f)
                    )
                }
            }

            BackgroundTheme.RAINY_MOUNTAINS -> {
                // Gentle diagonal rain streaks + soft mist
                val dropCount = 36
                for (i in 0 until dropCount) {
                    val baseX = ((i * 67 + 13) % 100) / 100f * w
                    val baseY = ((i * 53 + 7) % 100) / 100f
                    val animY = if (animationsEnabled) ((baseY + phase * 3f) % 1f) * h else baseY * h
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f),
                        start = Offset(baseX, animY),
                        end = Offset(baseX - 8f, animY + 26f),
                        strokeWidth = 1.5f
                    )
                }
            }

            BackgroundTheme.PEACEFUL_NATURE -> {
                val shift = if (animationsEnabled) sin(phase * 2f * PI.toFloat()) * w * 0.12f else 0f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1F7A6D).copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(w * 0.5f + shift, h * 0.3f),
                        radius = w * 0.7f
                    ),
                    center = Offset(w * 0.5f + shift, h * 0.3f),
                    radius = w * 0.7f
                )
            }

            BackgroundTheme.DARK_MINIMAL -> {
                val shift = if (animationsEnabled) cos(phase * 2f * PI.toFloat()) * 40f else 0f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RoyalPurple.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.22f + shift),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.5f, h * 0.22f + shift),
                    radius = w * 0.75f
                )
            }
        }
    }
}
