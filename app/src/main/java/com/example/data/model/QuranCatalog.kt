package com.example.data.model

object QuranCatalog {

    val allSurahs: List<SurahMeta> = listOf(
        SurahMeta(1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", "The Opening", 7, "Meccan", 1, 1),
        SurahMeta(2, "سُورَةُ البَقَرَةِ", "Al-Baqarah", "The Cow", 286, "Medinan", 1, 2),
        SurahMeta(3, "سُورَةُ آلِ عِمۡرَانَ", "Ali 'Imran", "Family of Imran", 200, "Medinan", 3, 50),
        SurahMeta(4, "سُورَةُ النِّسَاءِ", "An-Nisa", "The Women", 176, "Medinan", 4, 77),
        SurahMeta(5, "سُورَةُ المَائـِدَةِ", "Al-Ma'idah", "The Table Spread", 120, "Medinan", 6, 106),
        SurahMeta(6, "سُورَةُ الأَنۡعَامِ", "Al-An'am", "The Cattle", 165, "Meccan", 7, 128),
        SurahMeta(7, "سُورَةُ الأَعۡرَافِ", "Al-A'raf", "The Heights", 206, "Meccan", 8, 151),
        SurahMeta(8, "سُورَةُ الأَنفَالِ", "Al-Anfal", "The Spoils of War", 75, "Medinan", 9, 177),
        SurahMeta(9, "سُورَةُ التَّوۡبَةِ", "At-Tawbah", "The Repentance", 129, "Medinan", 10, 187),
        SurahMeta(10, "سُورَةُ يُونُسَ", "Yunus", "Jonah", 109, "Meccan", 11, 208),
        SurahMeta(11, "سُورَةُ هُودٍ", "Hud", "Hud", 123, "Meccan", 11, 221),
        SurahMeta(12, "سُورَةُ يُوسُفَ", "Yusuf", "Joseph", 111, "Meccan", 12, 235),
        SurahMeta(13, "سُورَةُ الرَّعۡدِ", "Ar-Ra'd", "The Thunder", 43, "Medinan", 13, 249),
        SurahMeta(14, "سُورَةُ إِبۡرَاهِيمَ", "Ibrahim", "Abraham", 52, "Meccan", 13, 255),
        SurahMeta(15, "سُورَةُ الحِجۡرِ", "Al-Hijr", "The Rocky Tract", 99, "Meccan", 14, 262),
        SurahMeta(16, "سُورَةُ النَّحۡلِ", "An-Nahl", "The Bee", 128, "Meccan", 14, 267),
        SurahMeta(17, "سُورَةُ الإِسۡرَاءِ", "Al-Isra", "The Night Journey", 111, "Meccan", 15, 282),
        SurahMeta(18, "سُورَةُ الكَهۡفِ", "Al-Kahf", "The Cave", 110, "Meccan", 15, 293),
        SurahMeta(19, "سُورَةُ مَرۡيَمَ", "Maryam", "Mary", 98, "Meccan", 16, 305),
        SurahMeta(20, "سُورَةُ طه", "Taha", "Ta-Ha", 135, "Meccan", 16, 312),
        SurahMeta(21, "سُورَةُ الأَنبِيَاءِ", "Al-Anbya", "The Prophets", 112, "Meccan", 17, 322),
        SurahMeta(22, "سُورَةُ الحَجِّ", "Al-Hajj", "The Pilgrimage", 78, "Medinan", 17, 332),
        SurahMeta(23, "سُورَةُ المُؤۡمِنُونَ", "Al-Mu'minun", "The Believers", 118, "Meccan", 18, 342),
        SurahMeta(24, "سُورَةُ النُّورِ", "An-Nur", "The Light", 64, "Medinan", 18, 350),
        SurahMeta(25, "سُورَةُ الفُرۡقَانِ", "Al-Furqan", "The Criterion", 77, "Meccan", 18, 359),
        SurahMeta(26, "سُورَةُ الشُّعَرَاءِ", "Ash-Shu'ara", "The Poets", 227, "Meccan", 19, 367),
        SurahMeta(27, "سُورَةُ النَّمۡلِ", "An-Naml", "The Ant", 93, "Meccan", 19, 377),
        SurahMeta(28, "سُورَةُ القَصَصِ", "Al-Qasas", "The Stories", 88, "Meccan", 20, 385),
        SurahMeta(29, "سُورَةُ العَنكَبُوتِ", "Al-'Ankabut", "The Spider", 69, "Meccan", 20, 396),
        SurahMeta(30, "سُورَةُ الرُّومِ", "Ar-Rum", "The Romans", 60, "Meccan", 21, 404),
        SurahMeta(31, "سُورَةُ لُقۡمَانَ", "Luqman", "Luqman", 34, "Meccan", 21, 411),
        SurahMeta(32, "سُورَةُ السَّجۡدَةِ", "As-Sajdah", "The Prostration", 30, "Meccan", 21, 415),
        SurahMeta(33, "سُورَةُ الأَحۡزَابِ", "Al-Ahzab", "The Combined Forces", 73, "Medinan", 21, 418),
        SurahMeta(34, "سُورَةُ سَبَإٍ", "Saba", "Sheba", 54, "Meccan", 22, 428),
        SurahMeta(35, "سُورَةُ فَاطِرٍ", "Fatir", "Originator", 45, "Meccan", 22, 434),
        SurahMeta(36, "سُورَةُ يسٓ", "Ya-Sin", "Ya Sin", 83, "Meccan", 22, 440),
        SurahMeta(37, "سُورَةُ الصَّافَّاتِ", "As-Saffat", "Those Who Set the Ranks", 182, "Meccan", 23, 446),
        SurahMeta(38, "سُورَةُ صٓ", "Sad", "The Letter Sad", 88, "Meccan", 23, 453),
        SurahMeta(39, "سُورَةُ الزُّمَرِ", "Az-Zumar", "The Troops", 75, "Meccan", 23, 458),
        SurahMeta(40, "سُورَةُ غَافِرٍ", "Ghafir", "The Forgiver", 85, "Meccan", 24, 467),
        SurahMeta(41, "سُورَةُ فُصِّلَتۡ", "Fussilat", "Explained in Detail", 54, "Meccan", 24, 477),
        SurahMeta(42, "سُورَةُ الشُّورَىٰ", "Ash-Shuraa", "The Consultation", 53, "Meccan", 25, 483),
        SurahMeta(43, "سُورَةُ الزُّخۡرُفِ", "Az-Zukhruf", "The Ornaments of Gold", 89, "Meccan", 25, 489),
        SurahMeta(44, "سُورَةُ الدُّخَانِ", "Ad-Dukhan", "The Smoke", 59, "Meccan", 25, 496),
        SurahMeta(45, "سُورَةُ الجَاثِيَةِ", "Al-Jathiyah", "The Crouching", 37, "Meccan", 25, 499),
        SurahMeta(46, "سُورَةُ الأَحۡقَافِ", "Al-Ahqaf", "The Wind-Curved Sandhills", 35, "Meccan", 26, 502),
        SurahMeta(47, "سُورَةُ مُحَمَّدٍ", "Muhammad", "Muhammad", 38, "Medinan", 26, 507),
        SurahMeta(48, "سُورَةُ الفَتۡحِ", "Al-Fath", "The Victory", 29, "Medinan", 26, 511),
        SurahMeta(49, "سُورَةُ الحُجُرَاتِ", "Al-Hujurat", "The Rooms", 18, "Medinan", 26, 515),
        SurahMeta(50, "سُورَةُ قٓ", "Qaf", "The Letter Qaf", 45, "Meccan", 26, 518),
        SurahMeta(51, "سُورَةُ الذَّارِيَاتِ", "Adh-Dhariyat", "The Winnowing Winds", 60, "Meccan", 26, 520),
        SurahMeta(52, "سُورَةُ الطُّورِ", "At-Tur", "The Mount", 49, "Meccan", 27, 523),
        SurahMeta(53, "سُورَةُ النَّجۡمِ", "An-Najm", "The Star", 62, "Meccan", 27, 526),
        SurahMeta(54, "سُورَةُ القَمَرِ", "Al-Qamar", "The Moon", 55, "Meccan", 27, 528),
        SurahMeta(55, "سُورَةُ الرَّحۡمَٰن", "Ar-Rahman", "The Beneficent", 78, "Medinan", 27, 531),
        SurahMeta(56, "سُورَةُ الوَاقِعَةِ", "Al-Waqi'ah", "The Inevitable", 96, "Meccan", 27, 534),
        SurahMeta(57, "سُورَةُ الحَدِيدِ", "Al-Hadid", "The Iron", 29, "Medinan", 27, 537),
        SurahMeta(58, "سُورَةُ المُجَادِلَةِ", "Al-Mujadila", "The Pleading Woman", 22, "Medinan", 28, 542),
        SurahMeta(59, "سُورَةُ الحَشۡرِ", "Al-Hashr", "The Exile", 24, "Medinan", 28, 545),
        SurahMeta(60, "سُورَةُ المُمۡتَحَنَةِ", "Al-Mumtahanah", "She That Is to Be Examined", 13, "Medinan", 28, 549),
        SurahMeta(61, "سُورَةُ الصَّفِّ", "As-Saf", "The Ranks", 14, "Medinan", 28, 551),
        SurahMeta(62, "سُورَةُ الجُمُعَةِ", "Al-Jumu'ah", "The Congregation, Friday", 11, "Medinan", 28, 553),
        SurahMeta(63, "سُورَةُ المُنَافِقُونَ", "Al-Munafiqun", "The Hypocrites", 11, "Medinan", 28, 554),
        SurahMeta(64, "سُورَةُ التَّغَابُنِ", "At-Taghabun", "The Mutual Disillusion", 18, "Medinan", 28, 556),
        SurahMeta(65, "سُورَةُ الطَّلَاقِ", "At-Talaq", "The Divorce", 12, "Medinan", 28, 558),
        SurahMeta(66, "سُورَةُ التَّحۡرِيمِ", "At-Tahrim", "The Prohibition", 12, "Medinan", 28, 560),
        SurahMeta(67, "سُورَةُ المُلۡكِ", "Al-Mulk", "The Sovereignty", 30, "Meccan", 29, 562),
        SurahMeta(68, "سُورَةُ القَلَمِ", "Al-Qalam", "The Pen", 52, "Meccan", 29, 564),
        SurahMeta(69, "سُورَةُ الحَاقَّةِ", "Al-Haqqah", "The Reality", 52, "Meccan", 29, 566),
        SurahMeta(70, "سُورَةُ المَعَارِجِ", "Al-Ma'arij", "The Ascending Stairways", 44, "Meccan", 29, 568),
        SurahMeta(71, "سُورَةُ نُوحٍ", "Nuh", "Noah", 28, "Meccan", 29, 570),
        SurahMeta(72, "سُورَةُ الجِنِّ", "Al-Jinn", "The Jinn", 28, "Meccan", 29, 572),
        SurahMeta(73, "سُورَةُ المُزَّمِّلِ", "Al-Muzzammil", "The Enshrouded One", 20, "Meccan", 29, 574),
        SurahMeta(74, "سُورَةُ المُدَّثِّرِ", "Al-Muddaththir", "The Cloaked One", 56, "Meccan", 29, 575),
        SurahMeta(75, "سُورَةُ القِيَامَةِ", "Al-Qiyamah", "The Resurrection", 40, "Meccan", 29, 577),
        SurahMeta(76, "سُورَةُ الإِنسَانِ", "Al-Insan", "The Man", 31, "Medinan", 29, 578),
        SurahMeta(77, "سُورَةُ المُرۡسَلَاتِ", "Al-Mursalat", "The Emissaries", 50, "Meccan", 29, 580),
        SurahMeta(78, "سُورَةُ النَّبَإِ", "An-Naba", "The Tidings", 40, "Meccan", 30, 582),
        SurahMeta(79, "سُورَةُ النَّازِعَاتِ", "An-Nazi'at", "Those Who Drag Forth", 46, "Meccan", 30, 583),
        SurahMeta(80, "سُورَةُ عَبَسَ", "Abasa", "He Frowned", 42, "Meccan", 30, 585),
        SurahMeta(81, "سُورَةُ التَّكۡوِيرِ", "At-Takwir", "The Overthrowing", 29, "Meccan", 30, 586),
        SurahMeta(82, "سُورَةُ الانفِطَارِ", "Al-Infitar", "The Cleaving", 19, "Meccan", 30, 587),
        SurahMeta(83, "سُورَةُ المُطَفِّفِينَ", "Al-Mutaffifin", "The Defrauding", 36, "Meccan", 30, 587),
        SurahMeta(84, "سُورَةُ الانشِقَاقِ", "Al-Inshiqaq", "The Sundering", 25, "Meccan", 30, 589),
        SurahMeta(85, "سُورَةُ البُرُوجِ", "Al-Buruj", "The Mansions of the Stars", 22, "Meccan", 30, 590),
        SurahMeta(86, "سُورَةُ الطَّارِقِ", "At-Tariq", "The Nightcommer", 17, "Meccan", 30, 591),
        SurahMeta(87, "سُورَةُ الأَعۡلَىٰ", "Al-A'la", "The Most High", 19, "Meccan", 30, 591),
        SurahMeta(88, "سُورَةُ الغَاشِيَةِ", "Al-Ghashiyah", "The Overwhelming", 26, "Meccan", 30, 592),
        SurahMeta(89, "سُورَةُ الفَجۡرِ", "Al-Fajr", "The Dawn", 30, "Meccan", 30, 593),
        SurahMeta(90, "سُورَةُ البَلَدِ", "Al-Balad", "The City", 20, "Meccan", 30, 594),
        SurahMeta(91, "سُورَةُ الشَّمۡسِ", "Ash-Shams", "The Sun", 15, "Meccan", 30, 595),
        SurahMeta(92, "سُورَةُ اللَّيۡلِ", "Al-Layl", "The Night", 21, "Meccan", 30, 595),
        SurahMeta(93, "سُورَةُ الضُّحَىٰ", "Ad-Duhaa", "The Morning Hours", 11, "Meccan", 30, 596),
        SurahMeta(94, "سُورَةُ الشَّرۡحِ", "Ash-Sharh", "The Relief", 8, "Meccan", 30, 596),
        SurahMeta(95, "سُورَةُ التِّينِ", "At-Tin", "The Fig", 8, "Meccan", 30, 597),
        SurahMeta(96, "سُورَةُ العَلَقِ", "Al-'Alaq", "The Clot", 19, "Meccan", 30, 597),
        SurahMeta(97, "سُورَةُ القَدۡرِ", "Al-Qadr", "The Power", 5, "Meccan", 30, 598),
        SurahMeta(98, "سُورَةُ البَيِّنَةِ", "Al-Bayyinah", "The Clear Proof", 8, "Medinan", 30, 598),
        SurahMeta(99, "سُورَةُ الزَّلۡزَلَةِ", "Az-Zalzalah", "The Earthquake", 8, "Medinan", 30, 599),
        SurahMeta(100, "سُورَةُ العَادِيَاتِ", "Al-'Adiyat", "The Courser", 11, "Meccan", 30, 599),
        SurahMeta(101, "سُورَةُ القَارِعَةِ", "Al-Qari'ah", "The Calamity", 11, "Meccan", 30, 600),
        SurahMeta(102, "سُورَةُ التَّكَاثُرِ", "At-Takathur", "The Rivalry in World Increase", 8, "Meccan", 30, 600),
        SurahMeta(103, "سُورَةُ العَصۡرِ", "Al-'Asr", "The Declining Day", 3, "Meccan", 30, 601),
        SurahMeta(104, "سُورَةُ الهُمَزَةِ", "Al-Humazah", "The Traducer", 9, "Meccan", 30, 601),
        SurahMeta(105, "سُورَةُ الفِيلِ", "Al-Fil", "The Elephant", 5, "Meccan", 30, 601),
        SurahMeta(106, "سُورَةُ قُرَيۡشٍ", "Quraysh", "Quraysh", 4, "Meccan", 30, 602),
        SurahMeta(107, "سُورَةُ المَاعُونِ", "Al-Ma'un", "The Small Kindnesses", 7, "Meccan", 30, 602),
        SurahMeta(108, "سُورَةُ الكَوۡثَرِ", "Al-Kawthar", "The Abundance", 3, "Meccan", 30, 602),
        SurahMeta(109, "سُورَةُ الكَافِرُونَ", "Al-Kafirun", "The Disbelievers", 6, "Meccan", 30, 603),
        SurahMeta(110, "سُورَةُ النَّصۡرِ", "An-Nasr", "The Divine Support", 3, "Medinan", 30, 603),
        SurahMeta(111, "سُورَةُ المَسَدِ", "Al-Masad", "The Palm Fiber", 5, "Meccan", 30, 603),
        SurahMeta(112, "سُورَةُ الإِخۡلَاصِ", "Al-Ikhlas", "The Sincerity", 4, "Meccan", 30, 604),
        SurahMeta(113, "سُورَةُ الفَلَقِ", "Al-Falaq", "The Daybreak", 5, "Meccan", 30, 604),
        SurahMeta(114, "سُورَةُ النَّاسِ", "An-Nas", "Mankind", 6, "Meccan", 30, 604)
    )

    fun surahByNumber(number: Int): SurahMeta =
        allSurahs.firstOrNull { it.number == number } ?: allSurahs.first()

    // Verified authentic reciter directory with verified Wikimedia Commons photos where available
    // and verified MP3Quran server endpoints. Live API merges 200+ additional authentic reciters.
    val curatedReciters: List<Reciter> = listOf(
        Reciter(
            id = "curated_alafasy",
            name = "Mishary Rashid Alafasy",
            country = "Kuwait",
            biography = "Imam of the Grand Mosque in Kuwait and one of the most beloved contemporary Quran reciters, celebrated for his clear, deeply moving voice and mastery of Tajweed.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server8.mp3quran.net/afs/",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/2/24/%D0%9C%D0%B8%D1%88%D0%B0%D1%80%D0%B8_%D0%A0%D0%B0%D1%88%D0%B8%D0%B4.jpg",
            ayahEdition = "ar.alafasy",
            isPopular = true
        ),
        Reciter(
            id = "curated_sudais",
            name = "Abdul Rahman Al-Sudais",
            country = "Saudi Arabia",
            biography = "Chief Imam and Khateeb of Masjid al-Haram in Makkah, renowned worldwide for his commanding, heartfelt Taraweeh recitations.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server11.mp3quran.net/sds/",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/1/18/Abdul-Rahman_Al-Sudais_%28Cropped%2C_2011%29.jpg",
            ayahEdition = "ar.abdurrahmaansudais",
            isPopular = true
        ),
        Reciter(
            id = "curated_shuraim",
            name = "Saud Al-Shuraim",
            country = "Saudi Arabia",
            biography = "Distinguished Imam and Khateeb of Masjid al-Haram in Makkah, admired for his measured, poignant cadence and classical Hijazi tone.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server7.mp3quran.net/shur/",
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Saud_Shuraim.png",
            ayahEdition = "ar.saoodshuraym",
            isPopular = true
        ),
        Reciter(
            id = "curated_maher",
            name = "Maher Al-Muaiqly",
            country = "Saudi Arabia",
            biography = "Imam of Masjid al-Haram in Makkah whose calm, crystalline recitation brings serenity to millions of listeners globally.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server12.mp3quran.net/maher/",
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Professor_Maher_Al-Mu%27aiqly.jpg",
            ayahEdition = "ar.mahermuaiqly",
            isPopular = true
        ),
        Reciter(
            id = "curated_abdulbasit",
            name = "Abdul Basit Abdus Samad",
            country = "Egypt",
            biography = "Legendary Egyptian Qari known as 'The Golden Throat', whose breathtaking breath control and Maqamat inspired generations across the Muslim world.",
            recitationStyle = "Hafs 'An Asim · Murattal & Mujawwad",
            serverUrl = "https://server7.mp3quran.net/basit/",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/b/b9/Abdul_Basit_Abd_us-Samad_in_South_Africa_in_1966_%283%29_%28cropped%29.jpg",
            ayahEdition = "ar.abdulbasitmurattal",
            isPopular = true
        ),
        Reciter(
            id = "curated_minshawi",
            name = "Muhammad Siddiq Al-Minshawi",
            country = "Egypt",
            biography = "Master Egyptian reciter revered for his profoundly spiritual, tear-inspiring recitation and unmatched humility before the Quran.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server10.mp3quran.net/minsh/",
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Al-Minshawi_1954.jpg",
            ayahEdition = "ar.minshawi",
            isPopular = true
        ),
        Reciter(
            id = "curated_husary",
            name = "Mahmoud Khalil Al-Husary",
            country = "Egypt",
            biography = "Renowned Egyptian scholar and Qari who recorded the first complete audio Mushaf, trusted by learners worldwide for precise Tajweed.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server13.mp3quran.net/husr/",
            photoUrl = null,
            ayahEdition = "ar.husary",
            isPopular = true
        ),
        Reciter(
            id = "curated_yasser",
            name = "Yasser Al-Dosari",
            country = "Saudi Arabia",
            biography = "Imam of Masjid al-Haram in Makkah, celebrated for his emotionally expressive recitation and deep resonance during night prayers.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server11.mp3quran.net/yasser/",
            photoUrl = null,
            ayahEdition = "ar.alafasy",
            isPopular = true
        ),
        Reciter(
            id = "curated_baleela",
            name = "Bandar Baleela",
            country = "Saudi Arabia",
            biography = "Imam of Masjid al-Haram in Makkah with a crisp, luminous Hijazi style.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server6.mp3quran.net/balilah/",
            photoUrl = null,
            ayahEdition = null,
            isPopular = true
        ),
        Reciter(
            id = "curated_qatami",
            name = "Nasser Al-Qatami",
            country = "Saudi Arabia",
            biography = "Beloved Riyadh reciter recognized for reflective pauses and deeply moving cadence.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server6.mp3quran.net/qtm/",
            photoUrl = null,
            ayahEdition = null,
            isPopular = true
        ),
        Reciter(
            id = "curated_juhany",
            name = "Abdullah Awad Al-Juhany",
            country = "Saudi Arabia",
            biography = "Imam of Masjid al-Haram in Makkah and former Imam of Masjid al-Nabawi in Madinah.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server13.mp3quran.net/jhn/",
            photoUrl = null,
            ayahEdition = null,
            isPopular = false
        ),
        Reciter(
            id = "curated_ayyub",
            name = "Muhammad Ayyub",
            country = "Saudi Arabia",
            biography = "Late Imam of Masjid al-Nabawi in Madinah, revered for his iconic Madani tone and emotional clarity.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server8.mp3quran.net/ayyub/",
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Muhammad_Ayyub.jpeg",
            ayahEdition = "ar.muhammadayyoub",
            isPopular = true
        ),
        Reciter(
            id = "curated_rifai",
            name = "Hani Ar-Rifai",
            country = "Saudi Arabia",
            biography = "Jeddah-based Qari known for gentle, soothing, deeply contemplative recitations.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server8.mp3quran.net/hani/",
            photoUrl = null,
            ayahEdition = "ar.hanirifai",
            isPopular = false
        ),
        Reciter(
            id = "curated_kurdi",
            name = "Raad Al-Kurdi",
            country = "Iraq",
            biography = "Young Iraqi reciter widely admired for his melodious, tender voice and heartfelt delivery.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server6.mp3quran.net/kurdi/",
            photoUrl = null,
            ayahEdition = null,
            isPopular = true
        ),
        Reciter(
            id = "curated_luhaidan",
            name = "Muhammad Al-Luhaidan",
            country = "Saudi Arabia",
            biography = "Distinguished Riyadh Imam celebrated for dramatic, soul-stirring recitation.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server8.mp3quran.net/lhdan/",
            photoUrl = null,
            ayahEdition = null,
            isPopular = false
        ),
        Reciter(
            id = "curated_ghamdi",
            name = "Saad Al-Ghamdi",
            country = "Saudi Arabia",
            biography = "Renowned Imam of Masjid al-Nabawi whose balanced, serene Murattal is a staple for study and reflection.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server7.mp3quran.net/s_gmd/",
            photoUrl = null,
            ayahEdition = null,
            isPopular = true
        ),
        Reciter(
            id = "curated_ajmi",
            name = "Ahmed Al-Ajmi",
            country = "Saudi Arabia",
            biography = "Celebrated Khobar Qari known for clear enunciation and soulful emotional expression.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server10.mp3quran.net/ajm/",
            photoUrl = null,
            ayahEdition = "ar.ahmedajamy",
            isPopular = false
        ),
        Reciter(
            id = "curated_abbad",
            name = "Fares Abbad",
            country = "Yemen",
            biography = "Yemeni Qari admired across the world for his warm, flowing voice and Ruqyah recitations.",
            recitationStyle = "Hafs 'An Asim · Murattal",
            serverUrl = "https://server8.mp3quran.net/frs_a/",
            photoUrl = null,
            ayahEdition = null,
            isPopular = false
        )
    )

    val audioCollections: List<AudioCollection> = listOf(
        AudioCollection(
            id = "col_prophets",
            title = "Stories of the Prophets",
            subtitle = "Yusuf, Ibrahim, Nuh, Yunus & Musa in luminous Surahs",
            badge = "Prophetic Narratives",
            surahNumbers = listOf(12, 14, 19, 20, 21, 71, 10)
        ),
        AudioCollection(
            id = "col_quran_stories",
            title = "Stories from the Quran",
            subtitle = "People of the Cave, Luqman & Queen of Sheba",
            badge = "Quranic Wisdom",
            surahNumbers = listOf(18, 27, 28, 31, 34)
        ),
        AudioCollection(
            id = "col_duas_ruqiyah",
            title = "Duas and Ruqiyah",
            subtitle = "Protection, healing & opening supplications",
            badge = "Healing & Shield",
            surahNumbers = listOf(1, 2, 112, 113, 114)
        ),
        AudioCollection(
            id = "col_beautiful",
            title = "Beautiful Quran Recitations",
            subtitle = "Beloved Surahs with profound rhythm and mercy",
            badge = "Listener Choice",
            surahNumbers = listOf(55, 36, 78, 87, 93, 94)
        ),
        AudioCollection(
            id = "col_emotional",
            title = "Emotional Recitations",
            subtitle = "Heart-softening reminders of gratitude & return",
            badge = "Deep Reflection",
            surahNumbers = listOf(39, 50, 56, 75, 89)
        ),
        AudioCollection(
            id = "col_sleep",
            title = "Quran for Sleep",
            subtitle = "Tranquil evening Surahs including Al-Mulk & As-Sajdah",
            badge = "Night Peace",
            surahNumbers = listOf(67, 32, 73, 112, 113, 114)
        ),
        AudioCollection(
            id = "col_focus",
            title = "Quran for Focus and Study",
            subtitle = "Steady, luminous chapters for deep concentration",
            badge = "Study Flow",
            surahNumbers = listOf(24, 55, 68, 96, 97, 103)
        )
    )

    data class DefaultPlaylistSeed(
        val id: String,
        val title: String,
        val description: String,
        val categoryTag: String,
        val surahNumbers: List<Int>
    )

    val defaultPlaylists: List<DefaultPlaylistSeed> = listOf(
        DefaultPlaylistSeed(
            id = "pl_favourites",
            title = "Favourites",
            description = "Your personally saved favourite Surahs",
            categoryTag = "Personal",
            surahNumbers = listOf(1, 55, 67, 18)
        ),
        DefaultPlaylistSeed(
            id = "pl_focus",
            title = "Focus & Work",
            description = "Calm, steady recitations for study and mindful work",
            categoryTag = "Focus",
            surahNumbers = listOf(24, 55, 68, 96, 103)
        ),
        DefaultPlaylistSeed(
            id = "pl_beautiful",
            title = "Most Beautiful Recitations",
            description = "Timeless Surahs cherished across generations",
            categoryTag = "Featured",
            surahNumbers = listOf(19, 36, 55, 78, 93, 97)
        ),
        DefaultPlaylistSeed(
            id = "pl_sleep",
            title = "Sleep Mode",
            description = "Peaceful nighttime Surahs before rest",
            categoryTag = "Rest",
            surahNumbers = listOf(67, 32, 73, 112, 113, 114)
        ),
        DefaultPlaylistSeed(
            id = "pl_duaa_ruqiyah",
            title = "Duaa & Ruqiyah",
            description = "Shielding Surahs for spiritual peace and protection",
            categoryTag = "Protection",
            surahNumbers = listOf(1, 2, 112, 113, 114)
        ),
        DefaultPlaylistSeed(
            id = "pl_emotional",
            title = "Emotional Recitations",
            description = "Deeply moving reminders that soften the heart",
            categoryTag = "Reflection",
            surahNumbers = listOf(12, 39, 50, 56, 75, 89)
        ),
        DefaultPlaylistSeed(
            id = "pl_relaxation",
            title = "Quran for Relaxation",
            description = "Gentle chapters bringing serenity and ease",
            categoryTag = "Serenity",
            surahNumbers = listOf(93, 94, 95, 13, 29)
        ),
        DefaultPlaylistSeed(
            id = "pl_morning_adhkar",
            title = "Morning Adhkar",
            description = "Essential dawn Surahs to begin the day with light",
            categoryTag = "Morning",
            surahNumbers = listOf(1, 36, 112, 113, 114)
        ),
        DefaultPlaylistSeed(
            id = "pl_evening_adhkar",
            title = "Evening Adhkar",
            description = "Protective evening Surahs as dusk settles",
            categoryTag = "Evening",
            surahNumbers = listOf(1, 67, 112, 113, 114)
        ),
        DefaultPlaylistSeed(
            id = "pl_ramadan",
            title = "Ramadan Recitations",
            description = "Signature Taraweeh & Qiyam Surahs",
            categoryTag = "Ramadan",
            surahNumbers = listOf(2, 3, 17, 18, 97)
        )
    )
}
