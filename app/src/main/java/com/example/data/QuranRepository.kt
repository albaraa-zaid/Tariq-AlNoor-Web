package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

class QuranRepository(private val context: Context) {

    companion object {
        const val QURAN_GITHUB_URL =
            "https://raw.githubusercontent.com/albaraa-zaid/TariqAlNoor/main/app/src/main/assets/quran_uthmani.json"
        const val QURAN_API_FALLBACK_URL =
            "https://api.alquran.cloud/v1/quran/quran-uthmani"
        const val ENGLISH_TRANSLATION_URL =
            "https://api.alquran.cloud/v1/quran/en.sahih"
        private const val QURAN_CACHE_FILE = "quran_uthmani.json"
        private const val TRANSLATION_CACHE_FILE = "quran_en_sahih.json"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val quranAdapter = moshi.adapter(QuranApiResponse::class.java)

    private val _loadState = MutableStateFlow(QuranLoadState())
    val loadState: StateFlow<QuranLoadState> = _loadState.asStateFlow()

    // In-memory map: surahNumber -> List<AyahData>
    private val _surahAyahs = MutableStateFlow<Map<Int, List<AyahData>>>(
        mapOf(1 to QuranMetadata.alFatihahPreview)
    )
    val surahAyahs: StateFlow<Map<Int, List<AyahData>>> = _surahAyahs.asStateFlow()

    private val quranCacheFile: File get() = File(context.filesDir, QURAN_CACHE_FILE)
    private val translationCacheFile: File get() = File(context.filesDir, TRANSLATION_CACHE_FILE)

    suspend fun initializeQuranData() = withContext(Dispatchers.IO) {
        if (_loadState.value.isFullQuranLoaded) return@withContext

        _loadState.value = QuranLoadState(
            isLoading = true,
            progress = 0.08f,
            statusMessage = "جاري تحميل القرآن..."
        )

        // 1. Try loading from local offline cache first
        var loaded = false
        if (quranCacheFile.exists() && quranCacheFile.length() > 100_000L) {
            try {
                val parsed = parseAndIndex(quranCacheFile.readText(Charsets.UTF_8), null)
                if (parsed.size >= 114) {
                    val trMap = loadCachedTranslationMap()
                    _surahAyahs.value = if (trMap.isNotEmpty()) mergeTranslations(parsed, trMap) else parsed
                    _loadState.value = QuranLoadState(
                        isLoading = false,
                        progress = 1f,
                        isFullQuranLoaded = true,
                        isTranslationLoaded = trMap.isNotEmpty(),
                        statusMessage = "Offline Quran Ready"
                    )
                    loaded = true
                }
            } catch (_: Exception) {
                loaded = false
            }
        }

        // 2. Fetch full Quran from user's GitHub URL first, fallback to Al-Quran Cloud API
        if (!loaded) {
            val urls = listOf(QURAN_GITHUB_URL, QURAN_API_FALLBACK_URL)
            var downloadedJson: String? = null
            var lastError: String? = null

            for (url in urls) {
                try {
                    _loadState.value = _loadState.value.copy(
                        isLoading = true,
                        progress = 0.2f,
                        statusMessage = "جاري تحميل القرآن..."
                    )
                    downloadedJson = downloadStringWithProgress(url) { p ->
                        _loadState.value = _loadState.value.copy(progress = 0.2f + p * 0.6f)
                    }
                    if (!downloadedJson.isNullOrBlank() && downloadedJson.contains("\"surahs\"")) {
                        val parsed = parseAndIndex(downloadedJson, null)
                        if (parsed.size >= 114) {
                            quranCacheFile.writeText(downloadedJson, Charsets.UTF_8)
                            _surahAyahs.value = parsed
                            loaded = true
                            break
                        }
                    }
                } catch (e: Exception) {
                    lastError = e.localizedMessage ?: "Network unavailable"
                }
            }

            if (!loaded) {
                _loadState.value = QuranLoadState(
                    isLoading = false,
                    progress = 0f,
                    isFullQuranLoaded = false,
                    statusMessage = "Preview mode (Al-Fatihah)",
                    errorMessage = lastError ?: "Unable to fetch full Quran. Check connection and retry."
                )
                return@withContext
            }
        }

        // 3. Ensure English translation is cached in background
        if (!translationCacheFile.exists() || translationCacheFile.length() < 50_000L) {
            try {
                val enJson = downloadStringWithProgress(ENGLISH_TRANSLATION_URL) { p ->
                    _loadState.value = _loadState.value.copy(progress = 0.8f + p * 0.2f)
                }
                if (!enJson.isNullOrBlank() && enJson.contains("\"surahs\"")) {
                    translationCacheFile.writeText(enJson, Charsets.UTF_8)
                    val trMap = parseTranslationMap(enJson)
                    if (trMap.isNotEmpty()) {
                        _surahAyahs.value = mergeTranslations(_surahAyahs.value, trMap)
                        _loadState.value = _loadState.value.copy(
                            isTranslationLoaded = true
                        )
                    }
                }
            } catch (_: Exception) {
                // Uthmani Quran works offline even if translation download fails
            }
        }

        _loadState.value = _loadState.value.copy(
            isLoading = false,
            progress = 1f,
            isFullQuranLoaded = true,
            statusMessage = "Offline Quran Ready",
            errorMessage = null
        )
    }

    suspend fun retryDownload() {
        _loadState.value = QuranLoadState()
        initializeQuranData()
    }

    private fun downloadStringWithProgress(url: String, onProgress: (Float) -> Unit): String? {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            val body = response.body ?: return null
            val contentLength = body.contentLength()
            val input = body.byteStream()
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var readTotal = 0L
            var read: Int
            while (input.read(buffer).also { read = it } != -1) {
                out.write(buffer, 0, read)
                readTotal += read
                if (contentLength > 0) {
                    onProgress((readTotal.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f))
                }
            }
            return out.toString("UTF-8")
        }
    }

    private fun parseAndIndex(
        json: String,
        translations: Map<Pair<Int, Int>, String>?
    ): Map<Int, List<AyahData>> {
        val parsed = quranAdapter.fromJson(json) ?: return emptyMap()
        val result = linkedMapOf<Int, List<AyahData>>()
        for (surah in parsed.data?.surahs.orEmpty()) {
            val meta = QuranMetadata.getSurahMeta(surah.number)
            val ayahs = surah.ayahs.map { a ->
                val globalNum = if (a.number > 0) a.number else QuranMetadata.getGlobalAyahNumber(surah.number, a.numberInSurah)
                val pageNum = if (a.page > 0) a.page else estimatePage(meta, a.numberInSurah)
                val juzNum = if (a.juz > 0) a.juz else QuranMetadata.getJuzForSurahAyah(surah.number, a.numberInSurah)
                val trText = translations?.get(surah.number to a.numberInSurah)
                    ?: if (surah.number == 1) {
                        QuranMetadata.alFatihahPreview.find { it.numberInSurah == a.numberInSurah }?.translation.orEmpty()
                    } else if (surah.number == 2 && a.numberInSurah == 255) {
                        QuranMetadata.ayatAlKursiFallback.translation
                    } else ""
                AyahData(
                    surahNumber = surah.number,
                    numberInSurah = a.numberInSurah,
                    globalNumber = globalNum,
                    text = a.text.trim(),
                    translation = trText,
                    page = pageNum,
                    juz = juzNum
                )
            }
            result[surah.number] = ayahs
        }
        return result
    }

    private fun loadCachedTranslationMap(): Map<Pair<Int, Int>, String> {
        return try {
            if (!translationCacheFile.exists()) return emptyMap()
            parseTranslationMap(translationCacheFile.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun parseTranslationMap(json: String): Map<Pair<Int, Int>, String> {
        val parsed = quranAdapter.fromJson(json) ?: return emptyMap()
        val map = HashMap<Pair<Int, Int>, String>(6300)
        for (surah in parsed.data?.surahs.orEmpty()) {
            for (ayah in surah.ayahs) {
                map[surah.number to ayah.numberInSurah] = ayah.text.trim()
            }
        }
        return map
    }

    private fun mergeTranslations(
        base: Map<Int, List<AyahData>>,
        trMap: Map<Pair<Int, Int>, String>
    ): Map<Int, List<AyahData>> {
        return base.mapValues { (surahNum, ayahs) ->
            ayahs.map { a ->
                val tr = trMap[surahNum to a.numberInSurah]
                if (!tr.isNullOrBlank()) a.copy(translation = tr) else a
            }
        }
    }

    private fun estimatePage(meta: SurahMeta, ayahInSurah: Int): Int {
        val nextStart = QuranMetadata.allSurahs.find { it.number == meta.number + 1 }?.startPage
            ?: QuranMetadata.TOTAL_PAGES
        val span = (nextStart - meta.startPage).coerceAtLeast(1)
        val fraction = (ayahInSurah - 1).toFloat() / meta.ayahCount.coerceAtLeast(1).toFloat()
        return (meta.startPage + (fraction * span).toInt()).coerceIn(1, QuranMetadata.TOTAL_PAGES)
    }

    fun getAyahsForSurah(surahNumber: Int): List<AyahData> {
        val loaded = _surahAyahs.value[surahNumber]
        if (!loaded.isNullOrEmpty()) return loaded
        if (surahNumber == 1) return QuranMetadata.alFatihahPreview
        if (surahNumber == 2) return listOf(QuranMetadata.ayatAlKursiFallback)
        return emptyList()
    }

    fun getAyahsForPage(page: Int): List<AyahData> {
        val target = page.coerceIn(1, QuranMetadata.TOTAL_PAGES)
        val found = _surahAyahs.value.values.flatten().filter { it.page == target }
        if (found.isNotEmpty()) {
            return found.sortedWith(compareBy({ it.surahNumber }, { it.numberInSurah }))
        }
        val fallbackSurah = QuranMetadata.getSurahForPage(target)
        return getAyahsForSurah(fallbackSurah.number).take(12)
    }

    fun searchAyahs(query: String): List<AyahData> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        return _surahAyahs.value.values.flatten()
            .filter {
                it.text.contains(trimmed, ignoreCase = true) ||
                    it.translation.contains(trimmed, ignoreCase = true)
            }
            .take(40)
    }

    fun getCacheSizeBytes(): Long {
        var total = 0L
        if (quranCacheFile.exists()) total += quranCacheFile.length()
        if (translationCacheFile.exists()) total += translationCacheFile.length()
        return total
    }

    fun clearTextCache() {
        if (quranCacheFile.exists()) quranCacheFile.delete()
        if (translationCacheFile.exists()) translationCacheFile.delete()
        _surahAyahs.value = mapOf(1 to QuranMetadata.alFatihahPreview)
        _loadState.value = QuranLoadState(isFullQuranLoaded = false)
    }
}
