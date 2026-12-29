package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.noorDataStore by preferencesDataStore(name = "noor_al_quran_prefs")

data class UserPrefsSnapshot(
    val memorizedAyahs: Set<String> = emptySet(),
    val memorizedHistory: Map<String, Int> = emptyMap(),
    val reviewHistory: Map<String, Int> = emptyMap(),
    val bookmarks: List<BookmarkEntry> = emptyList(),
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val lastReadPage: Int = 1,
    val nightReadingSessions: Int = 0,
    val totalReadingSeconds: Long = 0L,
    val dailyGoal: Int = 20,
    val userName: String = UserPreferencesRepository.DEFAULT_BRAND_NAME,
    val defaultReciterId: String = "ar.alafasy",
    val audioQualityKbps: Int = 128,
    val wifiOnlyDownload: Boolean = true,
    val appearanceMode: String = "LIGHT", // LIGHT, DARK
    val homeStyle: String = "DAILY", // DAILY (Home 2) or CLASSIC (Home 1)
    val arabicFontName: String = "AMIRI", // AMIRI or NASKH
    val arabicFontSizeSp: Float = 26f,
    val biometricLockEnabled: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihDhikrIndex: Int = 0,
    val prayerCity: String = "Mukalla",
    val prayerCountry: String = "Yemen",
    val prayerTimezone: String = "Asia/Aden",
    val prayerLat: Double = 14.5425,
    val prayerLng: Double = 49.1242
) {
    // STRICTLY CALCULATED IN REAL TIME — ZERO FAKE NUMBERS
    val overallProgressPercent: Float
        get() = (memorizedAyahs.size.toFloat() / QuranMetadata.TOTAL_AYAHS_IN_QURAN.toFloat()) * 100f

    val memorizedTodayCount: Int
        get() = memorizedHistory[UserPreferencesRepository.todayKey()] ?: 0

    val reviewedTodayCount: Int
        get() = reviewHistory[UserPreferencesRepository.todayKey()] ?: 0

    val todayProgressPercent: Float
        get() = if (dailyGoal <= 0) 0f else ((memorizedTodayCount.toFloat() / dailyGoal.toFloat()) * 100f).coerceAtMost(100f)

    val memorizedThisMonthCount: Int
        get() {
            val monthPrefix = UserPreferencesRepository.todayKey().take(7)
            return memorizedHistory.filterKeys { it.startsWith(monthPrefix) }.values.sum()
        }

    val currentStreakDays: Int
        get() = calculateCurrentStreak(activeDates())

    val personalBestStreakDays: Int
        get() = calculateLongestStreak(activeDates())

    val activeDaysThisWeek: Int
        get() {
            val active = activeDates()
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            var count = 0
            repeat(7) {
                if (active.contains(sdf.format(cal.time))) count++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            return count
        }

    val activeDaysThisMonth: Int
        get() {
            val monthPrefix = UserPreferencesRepository.todayKey().take(7)
            return activeDates().count { it.startsWith(monthPrefix) }
        }

    val totalActiveDays: Int get() = activeDates().size

    val completedSurahNumbers: Set<Int>
        get() {
            if (memorizedAyahs.isEmpty()) return emptySet()
            val grouped = memorizedAyahs.groupBy { it.substringBefore(":").toIntOrNull() ?: 0 }
            return QuranMetadata.allSurahs.filter { surah ->
                (grouped[surah.number]?.size ?: 0) >= surah.ayahCount
            }.map { it.number }.toSet()
        }

    val completedJuzCount: Int
        get() {
            if (memorizedAyahs.isEmpty()) return 0
            var completed = 0
            for (juz in 1..30) {
                val start = QuranMetadata.juzStarts[juz - 1]
                val next = QuranMetadata.juzStarts.getOrNull(juz)
                var totalInJuz = 0
                var memInJuz = 0
                for (surah in QuranMetadata.allSurahs) {
                    val sNum = surah.number
                    if (sNum < start.surah) continue
                    if (next != null && sNum > next.surah) break
                    val fromAyah = if (sNum == start.surah) start.ayah else 1
                    val toAyah = if (next != null && sNum == next.surah) next.ayah - 1 else surah.ayahCount
                    if (toAyah < fromAyah) continue
                    totalInJuz += (toAyah - fromAyah + 1)
                    for (a in fromAyah..toAyah) {
                        if (memorizedAyahs.contains("$sNum:$a")) memInJuz++
                    }
                }
                if (totalInJuz > 0 && memInJuz >= totalInJuz) completed++
            }
            return completed
        }

    val xp: Int get() = memorizedAyahs.size * 10 + completedSurahNumbers.size * 100
    val level: Int get() = (xp / 300) + 1
    val xpIntoLevel: Int get() = xp % 300
    val levelTitle: String
        get() = when (level) {
            1 -> "First Spark"
            2 -> "Light Seeker"
            3 -> "Verse Keeper"
            4 -> "Noor Seeker"
            5 -> "Quran Companion"
            else -> "Bearer of Noor"
        }

    val achievements: List<AchievementItem>
        get() = listOf(
            AchievementItem(
                id = "first_light",
                title = "First Light",
                description = "Complete your first surah",
                category = "Badges",
                current = completedSurahNumbers.size.coerceAtMost(1),
                target = 1,
                unlocked = completedSurahNumbers.isNotEmpty(),
                iconKey = "first_light"
            ),
            AchievementItem(
                id = "streak_7",
                title = "7-Day Streak",
                description = "Read or memorize 7 days in a row",
                category = "Streaks",
                current = currentStreakDays.coerceAtMost(7),
                target = 7,
                unlocked = personalBestStreakDays >= 7,
                iconKey = "streak"
            ),
            AchievementItem(
                id = "surah_explorer",
                title = "Surah Explorer",
                description = "Complete 10 surahs",
                category = "Milestones",
                current = completedSurahNumbers.size.coerceAtMost(10),
                target = 10,
                unlocked = completedSurahNumbers.size >= 10,
                iconKey = "explorer"
            ),
            AchievementItem(
                id = "night_reader",
                title = "Night Reader",
                description = "Read after 10 PM 5 times",
                category = "Badges",
                current = nightReadingSessions.coerceAtMost(5),
                target = 5,
                unlocked = nightReadingSessions >= 5,
                iconKey = "night"
            ),
            AchievementItem(
                id = "halfway_noor",
                title = "Halfway to Noor",
                description = "Reach 50% of the Quran",
                category = "Milestones",
                current = memorizedAyahs.size.coerceAtMost(3118),
                target = 3118,
                unlocked = memorizedAyahs.size >= 3118,
                iconKey = "halfway"
            ),
            AchievementItem(
                id = "perfect_juz",
                title = "Perfect Juz",
                description = "Finish a full Juz",
                category = "Milestones",
                current = completedJuzCount.coerceAtMost(1),
                target = 1,
                unlocked = completedJuzCount >= 1,
                iconKey = "juz"
            )
        )

    private fun activeDates(): Set<String> =
        (memorizedHistory.filterValues { it > 0 }.keys + reviewHistory.filterValues { it > 0 }.keys)

    private fun calculateCurrentStreak(dates: Set<String>): Int {
        if (dates.isEmpty()) return 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        var streak = 0
        val today = sdf.format(cal.time)
        if (!dates.contains(today)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (!dates.contains(sdf.format(cal.time))) return 0
        }
        while (dates.contains(sdf.format(cal.time))) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    private fun calculateLongestStreak(dates: Set<String>): Int {
        if (dates.isEmpty()) return 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sortedDays = dates.mapNotNull {
            try {
                sdf.parse(it)?.time?.div(86_400_000L)
            } catch (_: Exception) {
                null
            }
        }.sorted()
        var best = 0
        var run = 0
        var prev = Long.MIN_VALUE
        for (d in sortedDays) {
            if (d == prev + 1) run++ else run = 1
            if (run > best) best = run
            prev = d
        }
        return best
    }

    fun getMemorizedCountForSurah(surahNumber: Int): Int {
        val prefix = "$surahNumber:"
        return memorizedAyahs.count { it.startsWith(prefix) }
    }
}

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private val KEY_MEMORIZED = stringSetPreferencesKey("memorized_ayahs")
        private val KEY_MEM_HISTORY = stringPreferencesKey("memorized_history_json")
        private val KEY_REV_HISTORY = stringPreferencesKey("review_history_json")
        private val KEY_BOOKMARKS = stringPreferencesKey("bookmarks_json")
        private val KEY_LAST_SURAH = intPreferencesKey("last_read_surah")
        private val KEY_LAST_AYAH = intPreferencesKey("last_read_ayah")
        private val KEY_LAST_PAGE = intPreferencesKey("last_read_page")
        private val KEY_NIGHT_SESSIONS = intPreferencesKey("night_reading_sessions")
        private val KEY_READING_SECONDS = longPreferencesKey("total_reading_seconds")
        private val KEY_DAILY_GOAL = intPreferencesKey("daily_goal")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_DEFAULT_RECITER = stringPreferencesKey("default_reciter_id")
        private val KEY_AUDIO_QUALITY = intPreferencesKey("audio_quality_kbps")
        private val KEY_WIFI_ONLY = booleanPreferencesKey("wifi_only_download")
        private val KEY_APPEARANCE = stringPreferencesKey("appearance_mode")
        private val KEY_HOME_STYLE = stringPreferencesKey("home_style")
        private val KEY_ARABIC_FONT = stringPreferencesKey("arabic_font_name")
        private val KEY_FONT_SIZE = floatPreferencesKey("arabic_font_size_sp")
        private val KEY_BIOMETRIC = booleanPreferencesKey("biometric_lock_enabled")
        private val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        private val KEY_TASBIH_COUNT = intPreferencesKey("tasbih_count")
        private val KEY_TASBIH_TARGET = intPreferencesKey("tasbih_target")
        private val KEY_TASBIH_DHIKR = intPreferencesKey("tasbih_dhikr_index")
        private val KEY_PRAYER_CITY = stringPreferencesKey("prayer_city")
        private val KEY_PRAYER_COUNTRY = stringPreferencesKey("prayer_country")
        private val KEY_PRAYER_TZ = stringPreferencesKey("prayer_timezone")
        private val KEY_PRAYER_LAT = doublePreferencesKey("prayer_lat")
        private val KEY_PRAYER_LNG = doublePreferencesKey("prayer_lng")
        private val KEY_TIMER_V2 = booleanPreferencesKey("reading_timer_v2_active_only")

        const val DEFAULT_BRAND_NAME = "طريق النور - Tariq AlNoor"

        fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val mapAdapter = moshi.adapter(DateCountMapWrapper::class.java)
    private val bookmarksAdapter = moshi.adapter(SavedBookmarksWrapper::class.java)

    val userPrefs: Flow<UserPrefsSnapshot> = context.noorDataStore.data.map { prefs ->
        UserPrefsSnapshot(
            memorizedAyahs = prefs[KEY_MEMORIZED] ?: emptySet(),
            memorizedHistory = decodeMap(prefs[KEY_MEM_HISTORY]),
            reviewHistory = decodeMap(prefs[KEY_REV_HISTORY]),
            bookmarks = decodeBookmarks(prefs[KEY_BOOKMARKS]),
            lastReadSurah = prefs[KEY_LAST_SURAH] ?: 1,
            lastReadAyah = prefs[KEY_LAST_AYAH] ?: 1,
            lastReadPage = prefs[KEY_LAST_PAGE] ?: 1,
            nightReadingSessions = prefs[KEY_NIGHT_SESSIONS] ?: 0,
            totalReadingSeconds = prefs[KEY_READING_SECONDS] ?: 0L,
            dailyGoal = prefs[KEY_DAILY_GOAL] ?: 20,
            userName = prefs[KEY_USER_NAME].let { raw ->
                if (raw.isNullOrBlank() || raw == "Reader") DEFAULT_BRAND_NAME else raw
            },
            defaultReciterId = prefs[KEY_DEFAULT_RECITER] ?: "ar.alafasy",
            audioQualityKbps = prefs[KEY_AUDIO_QUALITY] ?: 128,
            wifiOnlyDownload = prefs[KEY_WIFI_ONLY] ?: true,
            appearanceMode = prefs[KEY_APPEARANCE] ?: "LIGHT",
            homeStyle = prefs[KEY_HOME_STYLE] ?: "DAILY",
            arabicFontName = prefs[KEY_ARABIC_FONT] ?: "AMIRI",
            arabicFontSizeSp = prefs[KEY_FONT_SIZE] ?: 26f,
            biometricLockEnabled = prefs[KEY_BIOMETRIC] ?: false,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS] ?: false,
            tasbihCount = prefs[KEY_TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[KEY_TASBIH_TARGET] ?: 33,
            tasbihDhikrIndex = prefs[KEY_TASBIH_DHIKR] ?: 0,
            prayerCity = if (prefs[KEY_PRAYER_TZ] == null) "Mukalla" else (prefs[KEY_PRAYER_CITY] ?: "Mukalla"),
            prayerCountry = if (prefs[KEY_PRAYER_TZ] == null) "Yemen" else (prefs[KEY_PRAYER_COUNTRY] ?: "Yemen"),
            prayerTimezone = prefs[KEY_PRAYER_TZ] ?: "Asia/Aden",
            prayerLat = if (prefs[KEY_PRAYER_TZ] == null) 14.5425 else (prefs[KEY_PRAYER_LAT] ?: 14.5425),
            prayerLng = if (prefs[KEY_PRAYER_TZ] == null) 49.1242 else (prefs[KEY_PRAYER_LNG] ?: 49.1242)
        )
    }

    suspend fun toggleAyahMemorized(surah: Int, ayah: Int) {
        val key = "$surah:$ayah"
        val today = todayKey()
        context.noorDataStore.edit { prefs ->
            val current = (prefs[KEY_MEMORIZED] ?: emptySet()).toMutableSet()
            val hist = decodeMap(prefs[KEY_MEM_HISTORY]).toMutableMap()
            val rev = decodeMap(prefs[KEY_REV_HISTORY]).toMutableMap()
            if (current.contains(key)) {
                current.remove(key)
                rev[today] = (rev[today] ?: 0) + 1
            } else {
                current.add(key)
                hist[today] = (hist[today] ?: 0) + 1
            }
            prefs[KEY_MEMORIZED] = current
            prefs[KEY_MEM_HISTORY] = encodeMap(hist)
            prefs[KEY_REV_HISTORY] = encodeMap(rev)
        }
    }

    suspend fun markAyahsReviewedToday(count: Int) {
        val today = todayKey()
        context.noorDataStore.edit { prefs ->
            val rev = decodeMap(prefs[KEY_REV_HISTORY]).toMutableMap()
            rev[today] = (rev[today] ?: 0) + count
            prefs[KEY_REV_HISTORY] = encodeMap(rev)
        }
    }

    suspend fun markSurahMemorized(surahNumber: Int, memorized: Boolean) {
        val meta = QuranMetadata.getSurahMeta(surahNumber)
        val today = todayKey()
        context.noorDataStore.edit { prefs ->
            val current = (prefs[KEY_MEMORIZED] ?: emptySet()).toMutableSet()
            val hist = decodeMap(prefs[KEY_MEM_HISTORY]).toMutableMap()
            var added = 0
            for (a in 1..meta.ayahCount) {
                val k = "$surahNumber:$a"
                if (memorized) {
                    if (current.add(k)) added++
                } else {
                    current.remove(k)
                }
            }
            if (added > 0) hist[today] = (hist[today] ?: 0) + added
            prefs[KEY_MEMORIZED] = current
            prefs[KEY_MEM_HISTORY] = encodeMap(hist)
        }
    }

    suspend fun updateLastRead(surah: Int, ayah: Int, page: Int) {
        context.noorDataStore.edit { prefs ->
            prefs[KEY_LAST_SURAH] = surah
            prefs[KEY_LAST_AYAH] = ayah
            prefs[KEY_LAST_PAGE] = page
        }
    }

    suspend fun toggleBookmark(surah: Int, ayah: Int, page: Int, label: String) {
        context.noorDataStore.edit { prefs ->
            val current = decodeBookmarks(prefs[KEY_BOOKMARKS]).toMutableList()
            val idx = current.indexOfFirst { it.surahNumber == surah && it.ayahNumber == ayah }
            if (idx >= 0) {
                current.removeAt(idx)
            } else {
                current.add(0, BookmarkEntry(surah, ayah, page, label, System.currentTimeMillis()))
            }
            prefs[KEY_BOOKMARKS] = encodeBookmarks(current)
        }
    }

    suspend fun migrateActiveReadingTimerIfNeeded() {
        context.noorDataStore.edit { prefs ->
            if (prefs[KEY_TIMER_V2] != true) {
                prefs[KEY_READING_SECONDS] = 0L
                prefs[KEY_TIMER_V2] = true
            }
        }
    }

    suspend fun recordReadingSeconds(seconds: Long) {
        if (seconds <= 0) return
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        context.noorDataStore.edit { prefs ->
            prefs[KEY_READING_SECONDS] = (prefs[KEY_READING_SECONDS] ?: 0L) + seconds
            if (hour >= 22 || hour < 4) {
                // Only increment night session once per meaningful chunk (e.g. >= 10s)
                if (seconds >= 10L) {
                    prefs[KEY_NIGHT_SESSIONS] = (prefs[KEY_NIGHT_SESSIONS] ?: 0) + 1
                }
            }
        }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.noorDataStore.edit { it[KEY_DAILY_GOAL] = goal.coerceIn(1, 200) }
    }

    suspend fun setUserName(name: String) {
        context.noorDataStore.edit { it[KEY_USER_NAME] = name.trim().ifBlank { DEFAULT_BRAND_NAME } }
    }

    suspend fun setDefaultReciter(reciterId: String) {
        context.noorDataStore.edit { it[KEY_DEFAULT_RECITER] = reciterId }
    }

    suspend fun setAudioQuality(kbps: Int) {
        context.noorDataStore.edit { it[KEY_AUDIO_QUALITY] = if (kbps == 64) 64 else 128 }
    }

    suspend fun setWifiOnly(enabled: Boolean) {
        context.noorDataStore.edit { it[KEY_WIFI_ONLY] = enabled }
    }

    suspend fun setAppearanceMode(mode: String) {
        context.noorDataStore.edit { it[KEY_APPEARANCE] = mode }
    }

    suspend fun setHomeStyle(style: String) {
        context.noorDataStore.edit { it[KEY_HOME_STYLE] = style }
    }

    suspend fun setArabicFont(font: String) {
        context.noorDataStore.edit { it[KEY_ARABIC_FONT] = font }
    }

    suspend fun setArabicFontSize(sp: Float) {
        context.noorDataStore.edit { it[KEY_FONT_SIZE] = sp.coerceIn(18f, 40f) }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.noorDataStore.edit { it[KEY_BIOMETRIC] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.noorDataStore.edit { it[KEY_NOTIFICATIONS] = enabled }
    }

    suspend fun updateTasbih(count: Int, target: Int, dhikrIndex: Int) {
        context.noorDataStore.edit {
            it[KEY_TASBIH_COUNT] = count
            it[KEY_TASBIH_TARGET] = target
            it[KEY_TASBIH_DHIKR] = dhikrIndex
        }
    }

    suspend fun setPrayerLocation(city: PrayerTimeCalculator.CityPreset) {
        context.noorDataStore.edit {
            it[KEY_PRAYER_CITY] = city.name
            it[KEY_PRAYER_COUNTRY] = city.country
            it[KEY_PRAYER_TZ] = city.timezoneId
            it[KEY_PRAYER_LAT] = city.lat
            it[KEY_PRAYER_LNG] = city.lng
        }
    }

    suspend fun resetProgress() {
        context.noorDataStore.edit { prefs ->
            prefs.remove(KEY_MEMORIZED)
            prefs.remove(KEY_MEM_HISTORY)
            prefs.remove(KEY_REV_HISTORY)
            prefs.remove(KEY_NIGHT_SESSIONS)
            prefs.remove(KEY_READING_SECONDS)
        }
    }

    private fun decodeMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            mapAdapter.fromJson(raw)?.entries ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeMap(map: Map<String, Int>): String =
        mapAdapter.toJson(DateCountMapWrapper(map))

    private fun decodeBookmarks(raw: String?): List<BookmarkEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            bookmarksAdapter.fromJson(raw)?.items?.map {
                BookmarkEntry(it.surahNumber, it.ayahNumber, it.pageNumber, it.label, it.timestampMs)
            } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeBookmarks(list: List<BookmarkEntry>): String =
        bookmarksAdapter.toJson(
            SavedBookmarksWrapper(
                list.map { SavedBookmarkDto(it.surahNumber, it.ayahNumber, it.pageNumber, it.label, it.timestampMs) }
            )
        )
}
