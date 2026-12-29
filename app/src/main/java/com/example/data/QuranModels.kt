package com.example.data

import com.squareup.moshi.JsonClass

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val revelationType: String, // "Meccan" or "Medinan"
    val ayahCount: Int,
    val startPage: Int,
    val startJuz: Int
)

data class AyahData(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val translation: String = "",
    val page: Int = 1,
    val juz: Int = 1
)

data class SurahContent(
    val meta: SurahMeta,
    val ayahs: List<AyahData>
)

data class ReciterInfo(
    val id: String,
    val name: String,
    val arabicName: String,
    val style: String,
    val country: String,
    val initials: String
)

data class BookmarkEntry(
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val label: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String, // "Badges", "Streaks", "Milestones"
    val current: Int,
    val target: Int,
    val unlocked: Boolean,
    val iconKey: String
)

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val source: String
)

data class PrayerTimeEntry(
    val name: String,
    val arabicName: String,
    val time24: String,
    val time12: String,
    val minutesOfDay: Int
)

data class QuranLoadState(
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val isFullQuranLoaded: Boolean = false,
    val isTranslationLoaded: Boolean = false,
    val statusMessage: String = "",
    val errorMessage: String? = null
)

// Moshi JSON DTOs for Al-Quran Cloud / GitHub quran_uthmani.json format
@JsonClass(generateAdapter = true)
data class QuranApiResponse(
    val data: QuranApiData? = null
)

@JsonClass(generateAdapter = true)
data class QuranApiData(
    val surahs: List<QuranApiSurah> = emptyList()
)

@JsonClass(generateAdapter = true)
data class QuranApiSurah(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = "",
    val englishNameTranslation: String = "",
    val revelationType: String = "",
    val ayahs: List<QuranApiAyah> = emptyList()
)

@JsonClass(generateAdapter = true)
data class QuranApiAyah(
    val number: Int = 0,
    val numberInSurah: Int = 0,
    val text: String = "",
    val juz: Int = 0,
    val page: Int = 0
)

@JsonClass(generateAdapter = true)
data class SavedBookmarksWrapper(
    val items: List<SavedBookmarkDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SavedBookmarkDto(
    val surahNumber: Int = 1,
    val ayahNumber: Int = 1,
    val pageNumber: Int = 1,
    val label: String = "",
    val timestampMs: Long = 0L
)

@JsonClass(generateAdapter = true)
data class DateCountMapWrapper(
    val entries: Map<String, Int> = emptyMap()
)
