package com.example.data

object QuranMetadata {

    const val TOTAL_AYAHS_IN_QURAN = 6236
    const val TOTAL_SURAHS = 114
    const val TOTAL_PAGES = 604
    const val TOTAL_JUZ = 30

    val allSurahs: List<SurahMeta> = listOf(
        SurahMeta(1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", "The Opener", "Meccan", 7, 1, 1),
        SurahMeta(2, "سُورَةُ البَقَرَةِ", "Al-Baqarah", "The Cow", "Medinan", 286, 2, 1),
        SurahMeta(3, "سُورَةُ آلِ عِمْرَانَ", "Aal-e-Imran", "Family of Imran", "Medinan", 200, 50, 3),
        SurahMeta(4, "سُورَةُ النِّسَاءِ", "An-Nisa", "The Women", "Medinan", 176, 77, 4),
        SurahMeta(5, "سُورَةُ المَائِدَةِ", "Al-Ma'idah", "The Table Spread", "Medinan", 120, 106, 6),
        SurahMeta(6, "سُورَةُ الأَنْعَامِ", "Al-An'am", "The Cattle", "Meccan", 165, 128, 7),
        SurahMeta(7, "سُورَةُ الأَعْرَافِ", "Al-A'raf", "The Heights", "Meccan", 206, 151, 8),
        SurahMeta(8, "سُورَةُ الأَنْفَالِ", "Al-Anfal", "The Spoils of War", "Medinan", 75, 177, 9),
        SurahMeta(9, "سُورَةُ التَّوْبَةِ", "At-Tawbah", "The Repentance", "Medinan", 129, 187, 10),
        SurahMeta(10, "سُورَةُ يُونُسَ", "Yunus", "Jonah", "Meccan", 109, 208, 11),
        SurahMeta(11, "سُورَةُ هُودٍ", "Hud", "Hud", "Meccan", 123, 221, 11),
        SurahMeta(12, "سُورَةُ يُوسُفَ", "Yusuf", "Joseph", "Meccan", 111, 235, 12),
        SurahMeta(13, "سُورَةُ الرَّعْدِ", "Ar-Ra'd", "The Thunder", "Medinan", 43, 249, 13),
        SurahMeta(14, "سُورَةُ إِبْرَاهِيمَ", "Ibrahim", "Abraham", "Meccan", 52, 255, 13),
        SurahMeta(15, "سُورَةُ الحِجْرِ", "Al-Hijr", "The Rocky Tract", "Meccan", 99, 262, 14),
        SurahMeta(16, "سُورَةُ النَّحْلِ", "An-Nahl", "The Bee", "Meccan", 128, 267, 14),
        SurahMeta(17, "سُورَةُ الإِسْرَاءِ", "Al-Isra", "The Night Journey", "Meccan", 111, 282, 15),
        SurahMeta(18, "سُورَةُ الكَهْفِ", "Al-Kahf", "The Cave", "Meccan", 110, 293, 15),
        SurahMeta(19, "سُورَةُ مَرْيَمَ", "Maryam", "Mary", "Meccan", 98, 305, 16),
        SurahMeta(20, "سُورَةُ طه", "Taha", "Ta-Ha", "Meccan", 135, 312, 16),
        SurahMeta(21, "سُورَةُ الأَنْبِيَاءِ", "Al-Anbiya", "The Prophets", "Meccan", 112, 322, 17),
        SurahMeta(22, "سُورَةُ الحَجِّ", "Al-Hajj", "The Pilgrimage", "Medinan", 78, 332, 17),
        SurahMeta(23, "سُورَةُ المُؤْمِنُونَ", "Al-Mu'minun", "The Believers", "Meccan", 118, 342, 18),
        SurahMeta(24, "سُورَةُ النُّورِ", "An-Nur", "The Light", "Medinan", 64, 350, 18),
        SurahMeta(25, "سُورَةُ الفُرْقَانِ", "Al-Furqan", "The Criterion", "Meccan", 77, 359, 18),
        SurahMeta(26, "سُورَةُ الشُّعَرَاءِ", "Ash-Shu'ara", "The Poets", "Meccan", 227, 367, 19),
        SurahMeta(27, "سُورَةُ النَّمْلِ", "An-Naml", "The Ant", "Meccan", 93, 377, 19),
        SurahMeta(28, "سُورَةُ القَصَصِ", "Al-Qasas", "The Stories", "Meccan", 88, 385, 20),
        SurahMeta(29, "سُورَةُ العَنْكَبُوتِ", "Al-Ankabut", "The Spider", "Meccan", 69, 396, 20),
        SurahMeta(30, "سُورَةُ الرُّومِ", "Ar-Rum", "The Romans", "Meccan", 60, 404, 21),
        SurahMeta(31, "سُورَةُ لُقْمَانَ", "Luqman", "Luqman", "Meccan", 34, 411, 21),
        SurahMeta(32, "سُورَةُ السَّجْدَةِ", "As-Sajdah", "The Prostration", "Meccan", 30, 415, 21),
        SurahMeta(33, "سُورَةُ الأَحْزَابِ", "Al-Ahzab", "The Combined Forces", "Medinan", 73, 418, 21),
        SurahMeta(34, "سُورَةُ سَبَإٍ", "Saba", "Sheba", "Meccan", 54, 428, 22),
        SurahMeta(35, "سُورَةُ فَاطِرٍ", "Fatir", "Originator", "Meccan", 45, 434, 22),
        SurahMeta(36, "سُورَةُ يسٓ", "Ya-Sin", "Ya-Sin", "Meccan", 83, 440, 22),
        SurahMeta(37, "سُورَةُ الصَّافَّاتِ", "As-Saffat", "Those in Ranks", "Meccan", 182, 446, 23),
        SurahMeta(38, "سُورَةُ ص", "Sad", "The Letter Sad", "Meccan", 88, 453, 23),
        SurahMeta(39, "سُورَةُ الزُّمَرِ", "Az-Zumar", "The Troops", "Meccan", 75, 458, 23),
        SurahMeta(40, "سُورَةُ غَافِرٍ", "Ghafir", "The Forgiver", "Meccan", 85, 467, 24),
        SurahMeta(41, "سُورَةُ فُصِّلَتْ", "Fussilat", "Explained in Detail", "Meccan", 54, 477, 24),
        SurahMeta(42, "سُورَةُ الشُّورَىٰ", "Ash-Shura", "The Consultation", "Meccan", 53, 483, 25),
        SurahMeta(43, "سُورَةُ الزُّخْرُفِ", "Az-Zukhruf", "Ornaments of Gold", "Meccan", 89, 489, 25),
        SurahMeta(44, "سُورَةُ الدُّخَانِ", "Ad-Dukhan", "The Smoke", "Meccan", 59, 496, 25),
        SurahMeta(45, "سُورَةُ الجَاثِيَةِ", "Al-Jathiyah", "The Crouching", "Meccan", 37, 499, 25),
        SurahMeta(46, "سُورَةُ الأَحْقَافِ", "Al-Ahqaf", "Wind-Curved Sandhills", "Meccan", 35, 502, 26),
        SurahMeta(47, "سُورَةُ مُحَمَّدٍ", "Muhammad", "Muhammad", "Medinan", 38, 507, 26),
        SurahMeta(48, "سُورَةُ الفَتْحِ", "Al-Fath", "The Victory", "Medinan", 29, 511, 26),
        SurahMeta(49, "سُورَةُ الحُجُرَاتِ", "Al-Hujurat", "The Rooms", "Medinan", 18, 515, 26),
        SurahMeta(50, "سُورَةُ ق", "Qaf", "The Letter Qaf", "Meccan", 45, 518, 26),
        SurahMeta(51, "سُورَةُ الذَّارِيَاتِ", "Adh-Dhariyat", "Winnowing Winds", "Meccan", 60, 520, 26),
        SurahMeta(52, "سُورَةُ الطُّورِ", "At-Tur", "The Mount", "Meccan", 49, 523, 27),
        SurahMeta(53, "سُورَةُ النَّجْمِ", "An-Najm", "The Star", "Meccan", 62, 526, 27),
        SurahMeta(54, "سُورَةُ القَمَرِ", "Al-Qamar", "The Moon", "Meccan", 55, 528, 27),
        SurahMeta(55, "سُورَةُ الرَّحْمَٰن", "Ar-Rahman", "The Beneficent", "Medinan", 78, 531, 27),
        SurahMeta(56, "سُورَةُ الوَاقِعَةِ", "Al-Waqi'ah", "The Inevitable", "Meccan", 96, 534, 27),
        SurahMeta(57, "سُورَةُ الحَدِيدِ", "Al-Hadid", "The Iron", "Medinan", 29, 537, 27),
        SurahMeta(58, "سُورَةُ المُجَادَلَةِ", "Al-Mujadilah", "The Pleading Woman", "Medinan", 22, 542, 28),
        SurahMeta(59, "سُورَةُ الحَشْرِ", "Al-Hashr", "The Exile", "Medinan", 24, 545, 28),
        SurahMeta(60, "سُورَةُ المُمْتَحَنَةِ", "Al-Mumtahanah", "She to be Examined", "Medinan", 13, 549, 28),
        SurahMeta(61, "سُورَةُ الصَّفِّ", "As-Saff", "The Ranks", "Medinan", 14, 551, 28),
        SurahMeta(62, "سُورَةُ الجُمُعَةِ", "Al-Jumu'ah", "Friday", "Medinan", 11, 553, 28),
        SurahMeta(63, "سُورَةُ المُنَافِقُونَ", "Al-Munafiqun", "The Hypocrites", "Medinan", 11, 554, 28),
        SurahMeta(64, "سُورَةُ التَّغَابُنِ", "At-Taghabun", "Mutual Disillusion", "Medinan", 18, 556, 28),
        SurahMeta(65, "سُورَةُ الطَّلَاقِ", "At-Talaq", "The Divorce", "Medinan", 12, 558, 28),
        SurahMeta(66, "سُورَةُ التَّحْرِيمِ", "At-Tahrim", "The Prohibition", "Medinan", 12, 560, 28),
        SurahMeta(67, "سُورَةُ المُلْكِ", "Al-Mulk", "The Sovereignty", "Meccan", 30, 562, 29),
        SurahMeta(68, "سُورَةُ القَلَمِ", "Al-Qalam", "The Pen", "Meccan", 52, 564, 29),
        SurahMeta(69, "سُورَةُ الحَاقَّةِ", "Al-Haqqah", "The Reality", "Meccan", 52, 566, 29),
        SurahMeta(70, "سُورَةُ المَعَارِجِ", "Al-Ma'arij", "Ascending Stairways", "Meccan", 44, 568, 29),
        SurahMeta(71, "سُورَةُ نُوحٍ", "Nuh", "Noah", "Meccan", 28, 570, 29),
        SurahMeta(72, "سُورَةُ الجِنِّ", "Al-Jinn", "The Jinn", "Meccan", 28, 572, 29),
        SurahMeta(73, "سُورَةُ المُزَّمِّلِ", "Al-Muzzammil", "Enshrouded One", "Meccan", 20, 574, 29),
        SurahMeta(74, "سُورَةُ المُدَّثِّرِ", "Al-Muddaththir", "The Cloaked One", "Meccan", 56, 575, 29),
        SurahMeta(75, "سُورَةُ القِيَامَةِ", "Al-Qiyamah", "The Resurrection", "Meccan", 40, 577, 29),
        SurahMeta(76, "سُورَةُ الإِنْسَانِ", "Al-Insan", "Man", "Medinan", 31, 578, 29),
        SurahMeta(77, "سُورَةُ المُرْسَلَاتِ", "Al-Mursalat", "The Emissaries", "Meccan", 50, 580, 29),
        SurahMeta(78, "سُورَةُ النَّبَإِ", "An-Naba", "The Tidings", "Meccan", 40, 582, 30),
        SurahMeta(79, "سُورَةُ النَّازِعَاتِ", "An-Nazi'at", "Those Who Drag Forth", "Meccan", 46, 583, 30),
        SurahMeta(80, "سُورَةُ عَبَسَ", "Abasa", "He Frowned", "Meccan", 42, 585, 30),
        SurahMeta(81, "سُورَةُ التَّكْوِيرِ", "At-Takwir", "The Overthrowing", "Meccan", 29, 586, 30),
        SurahMeta(82, "سُورَةُ الانْفِطَارِ", "Al-Infitar", "The Cleaving", "Meccan", 19, 587, 30),
        SurahMeta(83, "سُورَةُ المُطَفِّفِينَ", "Al-Mutaffifin", "Defrauding", "Meccan", 36, 587, 30),
        SurahMeta(84, "سُورَةُ الانْشِقَاقِ", "Al-Inshiqaq", "The Splitting Open", "Meccan", 25, 589, 30),
        SurahMeta(85, "سُورَةُ البُرُوجِ", "Al-Buruj", "Mansions of the Stars", "Meccan", 22, 590, 30),
        SurahMeta(86, "سُورَةُ الطَّارِقِ", "At-Tariq", "The Morning Star", "Meccan", 17, 591, 30),
        SurahMeta(87, "سُورَةُ الأَعْلَىٰ", "Al-A'la", "The Most High", "Meccan", 19, 591, 30),
        SurahMeta(88, "سُورَةُ الغَاشِيَةِ", "Al-Ghashiyah", "The Overwhelming", "Meccan", 26, 592, 30),
        SurahMeta(89, "سُورَةُ الفَجْرِ", "Al-Fajr", "The Dawn", "Meccan", 30, 593, 30),
        SurahMeta(90, "سُورَةُ البَلَدِ", "Al-Balad", "The City", "Meccan", 20, 594, 30),
        SurahMeta(91, "سُورَةُ الشَّمْسِ", "Ash-Shams", "The Sun", "Meccan", 15, 595, 30),
        SurahMeta(92, "سُورَةُ اللَّيْلِ", "Al-Layl", "The Night", "Meccan", 21, 595, 30),
        SurahMeta(93, "سُورَةُ الضُّحَىٰ", "Ad-Duha", "Morning Hours", "Meccan", 11, 596, 30),
        SurahMeta(94, "سُورَةُ الشَّرْحِ", "Ash-Sharh", "The Relief", "Meccan", 8, 596, 30),
        SurahMeta(95, "سُورَةُ التِّينِ", "At-Tin", "The Fig", "Meccan", 8, 597, 30),
        SurahMeta(96, "سُورَةُ العَلَقِ", "Al-Alaq", "The Clot", "Meccan", 19, 597, 30),
        SurahMeta(97, "سُورَةُ القَدْرِ", "Al-Qadr", "The Power", "Meccan", 5, 598, 30),
        SurahMeta(98, "سُورَةُ البَيِّنَةِ", "Al-Bayyinah", "The Clear Proof", "Medinan", 8, 598, 30),
        SurahMeta(99, "سُورَةُ الزَّلْزَلَةِ", "Az-Zalzalah", "The Earthquake", "Medinan", 8, 599, 30),
        SurahMeta(100, "سُورَةُ العَادِيَاتِ", "Al-Adiyat", "The Coursers", "Meccan", 11, 599, 30),
        SurahMeta(101, "سُورَةُ القَارِعَةِ", "Al-Qari'ah", "The Calamity", "Meccan", 11, 600, 30),
        SurahMeta(102, "سُورَةُ التَّكَاثُرِ", "At-Takathur", "Rivalry in Worldly Gain", "Meccan", 8, 600, 30),
        SurahMeta(103, "سُورَةُ العَصْرِ", "Al-Asr", "The Declining Day", "Meccan", 3, 601, 30),
        SurahMeta(104, "سُورَةُ الهُمَزَةِ", "Al-Humazah", "The Traducer", "Meccan", 9, 601, 30),
        SurahMeta(105, "سُورَةُ الفِيلِ", "Al-Fil", "The Elephant", "Meccan", 5, 601, 30),
        SurahMeta(106, "سُورَةُ قُرَيْشٍ", "Quraysh", "Quraysh", "Meccan", 4, 602, 30),
        SurahMeta(107, "سُورَةُ المَاعُونِ", "Al-Ma'un", "Small Kindnesses", "Meccan", 7, 602, 30),
        SurahMeta(108, "سُورَةُ الكَوْثَرِ", "Al-Kawthar", "Abundance", "Meccan", 3, 602, 30),
        SurahMeta(109, "سُورَةُ الكَافِرُونَ", "Al-Kafirun", "The Disbelievers", "Meccan", 6, 603, 30),
        SurahMeta(110, "سُورَةُ النَّصْرِ", "An-Nasr", "Divine Support", "Medinan", 3, 603, 30),
        SurahMeta(111, "سُورَةُ المَسَدِ", "Al-Masad", "The Palm Fiber", "Meccan", 5, 603, 30),
        SurahMeta(112, "سُورَةُ الإِخْلَاصِ", "Al-Ikhlas", "The Sincerity", "Meccan", 4, 604, 30),
        SurahMeta(113, "سُورَةُ الفَلَقِ", "Al-Falaq", "The Daybreak", "Meccan", 5, 604, 30),
        SurahMeta(114, "سُورَةُ النَّاسِ", "An-Nas", "Mankind", "Meccan", 6, 604, 30)
    )

    val surahStartGlobalAyah: Map<Int, Int> by lazy {
        var running = 1
        allSurahs.associate { surah ->
            val start = running
            running += surah.ayahCount
            surah.number to start
        }
    }

    fun getGlobalAyahNumber(surahNumber: Int, ayahInSurah: Int): Int {
        val start = surahStartGlobalAyah[surahNumber] ?: 1
        return start + (ayahInSurah - 1).coerceAtLeast(0)
    }

    fun getSurahMeta(surahNumber: Int): SurahMeta =
        allSurahs.find { it.number == surahNumber } ?: allSurahs.first()

    // Starting (surah, ayah, page) for Juz 1..30 in the standard Madani Mushaf
    data class JuzStart(val juz: Int, val surah: Int, val ayah: Int, val page: Int)

    val juzStarts: List<JuzStart> = listOf(
        JuzStart(1, 1, 1, 1),
        JuzStart(2, 2, 142, 22),
        JuzStart(3, 2, 253, 42),
        JuzStart(4, 3, 93, 62),
        JuzStart(5, 4, 24, 82),
        JuzStart(6, 4, 148, 102),
        JuzStart(7, 5, 82, 121),
        JuzStart(8, 6, 111, 142),
        JuzStart(9, 7, 88, 162),
        JuzStart(10, 8, 41, 182),
        JuzStart(11, 9, 93, 201),
        JuzStart(12, 11, 6, 222),
        JuzStart(13, 12, 53, 242),
        JuzStart(14, 15, 1, 262),
        JuzStart(15, 17, 1, 282),
        JuzStart(16, 18, 75, 302),
        JuzStart(17, 21, 1, 322),
        JuzStart(18, 23, 1, 342),
        JuzStart(19, 25, 21, 362),
        JuzStart(20, 27, 56, 382),
        JuzStart(21, 29, 46, 402),
        JuzStart(22, 33, 31, 422),
        JuzStart(23, 36, 28, 442),
        JuzStart(24, 39, 32, 462),
        JuzStart(25, 41, 47, 482),
        JuzStart(26, 46, 1, 502),
        JuzStart(27, 51, 31, 522),
        JuzStart(28, 58, 1, 542),
        JuzStart(29, 67, 1, 562),
        JuzStart(30, 78, 1, 582)
    )

    fun getJuzForSurahAyah(surah: Int, ayah: Int): Int {
        var result = 1
        for (js in juzStarts) {
            if (surah > js.surah || (surah == js.surah && ayah >= js.ayah)) {
                result = js.juz
            } else break
        }
        return result
    }

    fun getPageForJuz(juz: Int): Int =
        juzStarts.find { it.juz == juz }?.page ?: 1

    fun getSurahForPage(page: Int): SurahMeta {
        var result = allSurahs.first()
        for (s in allSurahs) {
            if (s.startPage <= page) result = s else break
        }
        return result
    }

    // Real 18 reciters using Islamic Network CDN (https://cdn.islamic.network/quran/audio/{bitrate}/{id}/{globalAyah}.mp3)
    val reciters: List<ReciterInfo> = listOf(
        ReciterInfo("ar.alafasy", "Mishary Rashid Alafasy", "مشاري راشد العفاسي", "Murattal", "Kuwait", "MA"),
        ReciterInfo("ar.abdulbasitmurattal", "Abdul Basit Abdul Samad", "عبد الباسط عبد الصمد", "Murattal", "Egypt", "AB"),
        ReciterInfo("ar.mahermuaiqly", "Maher Al Muaiqly", "ماهر المعيقلي", "Tarteel", "Saudi Arabia", "MM"),
        ReciterInfo("ar.saoodshuraym", "Saad Al Ghamdi", "سعد الغامدي", "Murattal", "Saudi Arabia", "SG"),
        ReciterInfo("ar.nasserqatami", "Nasser Al Qatami", "ناصر القطامي", "Murattal", "Saudi Arabia", "NQ"),
        ReciterInfo("ar.yasseraldosari", "Yasser Al Dosari", "ياسر الدوسري", "Murattal", "Saudi Arabia", "YD"),
        ReciterInfo("ar.abdurrahmaansudais", "Abdul Rahman Al-Sudais", "عبد الرحمن السديس", "Murattal", "Saudi Arabia", "AS"),
        ReciterInfo("ar.minshawi", "Muhammad Al-Minshawi", "محمد صديق المنشاوي", "Murattal", "Egypt", "SM"),
        ReciterInfo("ar.husary", "Mahmoud Khalil Al-Husary", "محمود خليل الحصري", "Murattal", "Egypt", "MH"),
        ReciterInfo("ar.khalidjalil", "Khalid Al-Jalil", "خالد الجليل", "Murattal", "Saudi Arabia", "KJ"),
        ReciterInfo("ar.ahmedajamy", "Ahmed ibn Ali al-Ajamy", "أحمد بن علي العجمي", "Murattal", "Saudi Arabia", "AA"),
        ReciterInfo("ar.faresabbad", "Fares Abbad", "فارس عباد", "Murattal", "Yemen", "FA"),
        ReciterInfo("ar.saoodshuraym", "Saud Al-Shuraim", "سعود الشريم", "Tarteel", "Saudi Arabia", "SS"),
        ReciterInfo("ar.ibrahimjibrin", "Ibrahim Al-Jibrin", "إبراهيم الجبرين", "Murattal", "Saudi Arabia", "IJ"),
        ReciterInfo("ar.muhammadayyoub", "Muhammad Ayyub", "محمد أيوب", "Murattal", "Saudi Arabia", "MY"),
        ReciterInfo("ar.shaatree", "Abu Bakr al-Shatri", "أبو بكر الشاطري", "Murattal", "Saudi Arabia", "BS"),
        ReciterInfo("ar.hudhaify", "Ali Al-Hudhaify", "علي الحذيفي", "Murattal", "Saudi Arabia", "AH"),
        ReciterInfo("ar.abdullahawadaljuhany", "Abdullah Al-Juhany", "عبد الله الجهني", "Murattal", "Saudi Arabia", "AJ")
    )

    // Small built-in preview sample (Al-Fatihah ONLY as requested, plus Verse of Day & Ayat al-Kursi metadata)
    val alFatihahPreview: List<AyahData> = listOf(
        AyahData(1, 1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 1, 1),
        AyahData(1, 2, 2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "[All] praise is [due] to Allah, Lord of the worlds —", 1, 1),
        AyahData(1, 3, 3, "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", 1, 1),
        AyahData(1, 4, 4, "مَٰلِكِ يَوْمِ ٱلدِّينِ", "Sovereign of the Day of Recompense.", 1, 1),
        AyahData(1, 5, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", 1, 1),
        AyahData(1, 6, 6, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", "Guide us to the straight path —", 1, 1),
        AyahData(1, 7, 7, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", 1, 1)
    )

    // Verse of the day rotating pool (real Quran verses)
    data class DailyVerse(
        val surahNumber: Int,
        val ayahNumber: Int,
        val arabic: String,
        val transliteration: String,
        val translation: String,
        val reference: String
    )

    val dailyVerses: List<DailyVerse> = listOf(
        DailyVerse(
            17, 9,
            "إِنَّ هَٰذَا الْقُرْآنَ يَهْدِي لِلَّتِي هِيَ أَقْوَمُ وَيُبَشِّرُ الْمُؤْمِنِينَ",
            "Inna hazal-Qur'ana yahdi lillati hiya aqwam, wa yubashshirul-mu'minin.",
            "Indeed, this Qur'an guides to that which is most upright and gives glad tidings to the believers.",
            "Surah Al-Isra' • 17:9"
        ),
        DailyVerse(
            2, 255,
            "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌۭ وَلَا نَوْمٌۭ",
            "Allahu la ilaha illa Huwal-Hayyul-Qayyum, la ta'khudhuhu sinatun wa la nawm.",
            "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep.",
            "Surah Al-Baqarah • 2:255"
        ),
        DailyVerse(
            94, 5,
            "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ ٱلْعُسْرِ يُسْرًا",
            "Fa inna ma'al-'usri yusra. Inna ma'al-'usri yusra.",
            "For indeed, with hardship [will be] ease. Indeed, with hardship [will be] ease.",
            "Surah Ash-Sharh • 94:5–6"
        ),
        DailyVerse(
            13, 28,
            "أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            "Ala bidhikrillahi tatma'innul-qulub.",
            "Unquestionably, by the remembrance of Allah hearts are assured.",
            "Surah Ar-Ra'd • 13:28"
        ),
        DailyVerse(
            2, 152,
            "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
            "Fadhkuruni adhkurkum washkuru li wa la takfurun.",
            "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            "Surah Al-Baqarah • 2:152"
        )
    )

    val ayatAlKursiFallback = AyahData(
        surahNumber = 2,
        numberInSurah = 255,
        globalNumber = 262,
        text = "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌۭ وَلَا نَوْمٌۭ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍۢ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ",
        translation = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth...",
        page = 42,
        juz = 3
    )

    val popularSurahNumbers = listOf(1, 2, 18, 36, 55, 56, 67, 112, 113, 114)

    val authenticDuas: List<DuaItem> = listOf(
        DuaItem(
            "d1", "Quran", "Before Reading Quran",
            "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ",
            "A'udhu billahi minash-shaytanir-rajim",
            "I seek refuge in Allah from the accursed Satan.",
            "Surah An-Nahl • 16:98"
        ),
        DuaItem(
            "d2", "Knowledge", "Increase in Knowledge",
            "رَّبِّ زِدْنِي عِلْمًا",
            "Rabbi zidni 'ilma",
            "My Lord, increase me in knowledge.",
            "Surah Taha • 20:114"
        ),
        DuaItem(
            "d3", "Guidance", "Steadfast Heart",
            "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً",
            "Rabbana la tuzigh qulubana ba'da idh hadaytana wa hab lana min ladunka rahmah",
            "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy.",
            "Surah Aal-e-Imran • 3:8"
        ),
        DuaItem(
            "d4", "Forgiveness", "Seeking Forgiveness",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar",
            "Our Lord, give us in this world that which is good and in the Hereafter that which is good, and protect us from the punishment of the Fire.",
            "Surah Al-Baqarah • 2:201"
        ),
        DuaItem(
            "d5", "Morning", "Ease & Guidance",
            "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            "Rabbish-rah li sadri wa yassir li amri",
            "My Lord, expand for me my breast and ease for me my task.",
            "Surah Taha • 20:25–26"
        ),
        DuaItem(
            "d6", "Evening", "Gratitude & Peace",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",
            "Allahumma inni as'alukal-'afwa wal-'afiyah fid-dunya wal-akhirah",
            "O Allah, I ask You for pardon and well-being in this world and in the Hereafter.",
            "Sunan Ibn Majah"
        )
    )

    val tasbihPhrases: List<Triple<String, String, String>> = listOf(
        Triple("سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah"),
        Triple("الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is due to Allah"),
        Triple("اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest"),
        Triple("لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illallah", "There is no god but Allah"),
        Triple("أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah")
    )

    fun toArabicDigits(value: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return value.toString().map { ch ->
            if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }
}
