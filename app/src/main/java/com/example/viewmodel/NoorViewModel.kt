package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioManager
import com.example.data.AyahData
import com.example.data.PrayerTimeCalculator
import com.example.data.QuranLoadState
import com.example.data.QuranMetadata
import com.example.data.QuranRepository
import com.example.data.UserPrefsSnapshot
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NoorUiState(
    val prefs: UserPrefsSnapshot = UserPrefsSnapshot(),
    val quranLoad: QuranLoadState = QuranLoadState(),
    val surahAyahs: Map<Int, List<AyahData>> = mapOf(1 to QuranMetadata.alFatihahPreview),
    val audio: AudioPlaybackState = AudioPlaybackState(),
    val selectedSurahNumber: Int = 1,
    val selectedPageNumber: Int = 1,
    val selectedJuzFilter: Int? = null,
    val textCacheBytes: Long = 0L,
    val showGoToPageSheet: Boolean = false
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val quranRepo = QuranRepository(application)
    private val prefsRepo = UserPreferencesRepository(application)
    val audioManager = QuranAudioManager(application)

    private val _selectedSurahNumber = MutableStateFlow(1)
    private val _selectedPageNumber = MutableStateFlow(1)
    private val _selectedJuzFilter = MutableStateFlow<Int?>(null)
    private val _showGoToPageSheet = MutableStateFlow(false)
    private val _cacheBytes = MutableStateFlow(0L)

    val uiState: StateFlow<NoorUiState> = combine(
        prefsRepo.userPrefs,
        quranRepo.loadState,
        quranRepo.surahAyahs,
        audioManager.state,
        combine(
            _selectedSurahNumber,
            _selectedPageNumber,
            _selectedJuzFilter,
            _showGoToPageSheet,
            _cacheBytes
        ) { s, p, j, sheet, bytes -> listOf(s, p, j, sheet, bytes) }
    ) { prefs, load, map, audio, extra ->
        NoorUiState(
            prefs = prefs,
            quranLoad = load,
            surahAyahs = map,
            audio = audio,
            selectedSurahNumber = extra[0] as Int,
            selectedPageNumber = extra[1] as Int,
            selectedJuzFilter = extra[2] as Int?,
            showGoToPageSheet = extra[3] as Boolean,
            textCacheBytes = extra[4] as Long
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NoorUiState()
    )

    init {
        viewModelScope.launch {
            quranRepo.initializeQuranData()
            _cacheBytes.value = quranRepo.getCacheSizeBytes()
        }
        // Real reading time tracker: records 15s chunks while user stays in app
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                prefsRepo.recordReadingSeconds(15L)
            }
        }
    }

    fun openSurah(surahNumber: Int, ayahNumber: Int = 1) {
        val meta = QuranMetadata.getSurahMeta(surahNumber)
        _selectedSurahNumber.value = surahNumber
        _selectedPageNumber.value = meta.startPage
        viewModelScope.launch {
            prefsRepo.updateLastRead(surahNumber, ayahNumber, meta.startPage)
        }
    }

    fun openPage(page: Int) {
        val clamped = page.coerceIn(1, QuranMetadata.TOTAL_PAGES)
        _selectedPageNumber.value = clamped
        val surah = QuranMetadata.getSurahForPage(clamped)
        _selectedSurahNumber.value = surah.number
        viewModelScope.launch {
            prefsRepo.updateLastRead(surah.number, 1, clamped)
        }
    }

    fun setJuzFilter(juz: Int?) {
        _selectedJuzFilter.value = juz
    }

    fun setGoToPageSheetVisible(visible: Boolean) {
        _showGoToPageSheet.value = visible
    }

    fun getAyahsForSurah(surahNumber: Int): List<AyahData> = quranRepo.getAyahsForSurah(surahNumber)

    fun getAyahsForPage(page: Int): List<AyahData> = quranRepo.getAyahsForPage(page)

    fun searchAyahs(query: String): List<AyahData> = quranRepo.searchAyahs(query)

    fun retryQuranDownload() {
        viewModelScope.launch {
            quranRepo.retryDownload()
            _cacheBytes.value = quranRepo.getCacheSizeBytes()
        }
    }

    fun toggleAyahMemorized(surah: Int, ayah: Int) {
        viewModelScope.launch { prefsRepo.toggleAyahMemorized(surah, ayah) }
    }

    fun markSurahMemorized(surahNumber: Int, memorized: Boolean) {
        viewModelScope.launch { prefsRepo.markSurahMemorized(surahNumber, memorized) }
    }

    fun toggleBookmark(surah: Int, ayah: Int, page: Int, label: String) {
        viewModelScope.launch { prefsRepo.toggleBookmark(surah, ayah, page, label) }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch { prefsRepo.setDailyGoal(goal) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { prefsRepo.setUserName(name) }
    }

    fun setDefaultReciter(reciterId: String) {
        viewModelScope.launch { prefsRepo.setDefaultReciter(reciterId) }
        audioManager.selectReciter(reciterId, autoplayIfActive = true)
    }

    fun setAudioQuality(kbps: Int) {
        viewModelScope.launch { prefsRepo.setAudioQuality(kbps) }
        audioManager.setBitrate(kbps)
    }

    fun setWifiOnly(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setWifiOnly(enabled) }
    }

    fun setAppearanceMode(mode: String) {
        viewModelScope.launch { prefsRepo.setAppearanceMode(mode) }
    }

    fun toggleDarkMode() {
        val current = uiState.value.prefs.appearanceMode
        setAppearanceMode(if (current == "DARK") "LIGHT" else "DARK")
    }

    fun setHomeStyle(style: String) {
        viewModelScope.launch { prefsRepo.setHomeStyle(style) }
    }

    fun setArabicFont(font: String) {
        viewModelScope.launch { prefsRepo.setArabicFont(font) }
    }

    fun setArabicFontSize(sp: Float) {
        viewModelScope.launch { prefsRepo.setArabicFontSize(sp) }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBiometricLock(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setNotificationsEnabled(enabled) }
    }

    fun updateTasbih(count: Int, target: Int, dhikrIndex: Int) {
        viewModelScope.launch { prefsRepo.updateTasbih(count, target, dhikrIndex) }
    }

    fun setPrayerCity(city: PrayerTimeCalculator.CityPreset) {
        viewModelScope.launch { prefsRepo.setPrayerLocation(city.name, city.lat, city.lng) }
    }

    fun playVerse(surahNumber: Int, ayahNumber: Int) {
        val prefs = uiState.value.prefs
        audioManager.playAyah(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            reciterId = prefs.defaultReciterId,
            bitrateKbps = prefs.audioQualityKbps
        )
    }

    fun downloadSurah(reciterId: String, surahNumber: Int) {
        val prefs = uiState.value.prefs
        audioManager.downloadSurahOffline(
            reciterId = reciterId,
            surahNumber = surahNumber,
            bitrateKbps = prefs.audioQualityKbps,
            wifiOnly = prefs.wifiOnlyDownload
        )
    }

    fun clearAllCaches() {
        viewModelScope.launch {
            quranRepo.clearTextCache()
            audioManager.deleteAllOfflineAudio()
            _cacheBytes.value = 0L
        }
    }

    fun resetProgress() {
        viewModelScope.launch { prefsRepo.resetProgress() }
    }

    fun shareText(context: Context, title: String, content: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
