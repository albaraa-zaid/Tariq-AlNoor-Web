package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.QuranMetadata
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
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class AudioPlaybackState(
    val surahNumber: Int = 2,
    val ayahNumber: Int = 255,
    val reciterId: String = "ar.alafasy",
    val bitrateKbps: Int = 128,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val loopAyah: Boolean = false,
    val repeatTarget: Int = 1, // 1, 3, 5
    val repeatDone: Int = 0,
    val sleepTimerMinutes: Int? = null,
    val errorMessage: String? = null,
    val activeDownloadKey: String? = null, // "reciterId:surahNumber"
    val downloadProgress: Float = 0f,
    val downloadStatus: String = "",
    val downloadedSurahKeys: Set<String> = emptySet(),
    val totalOfflineBytes: Long = 0L
)

class QuranAudioManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var downloadJob: Job? = null

    private val audioRootDir: File get() = File(context.filesDir, "audio").apply { mkdirs() }

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    init {
        refreshOfflineIndex()
    }

    fun buildStreamUrl(reciterId: String, surahNumber: Int, ayahNumber: Int, bitrate: Int = 128): String {
        val global = QuranMetadata.getGlobalAyahNumber(surahNumber, ayahNumber)
        return "https://cdn.islamic.network/quran/audio/$bitrate/$reciterId/$global.mp3"
    }

    private fun getLocalAyahFile(reciterId: String, surahNumber: Int, ayahNumber: Int): File {
        val dir = File(audioRootDir, "${reciterId}_s${surahNumber}")
        return File(dir, "a${ayahNumber}.mp3")
    }

    fun isSurahDownloaded(reciterId: String, surahNumber: Int): Boolean {
        val meta = QuranMetadata.getSurahMeta(surahNumber)
        val dir = File(audioRootDir, "${reciterId}_s${surahNumber}")
        if (!dir.exists()) return false
        val count = dir.listFiles()?.count { it.extension == "mp3" && it.length() > 1024 } ?: 0
        return count >= meta.ayahCount
    }

    fun getDownloadedSurahCountForReciter(reciterId: String): Int {
        return _state.value.downloadedSurahKeys.count { it.startsWith("$reciterId:") }
    }

    fun getDownloadedBytesForReciter(reciterId: String): Long {
        val dirs = audioRootDir.listFiles()?.filter { it.isDirectory && it.name.startsWith("${reciterId}_s") }.orEmpty()
        return dirs.sumOf { dir -> dir.walkTopDown().filter { it.isFile }.sumOf { it.length() } }
    }

    fun refreshOfflineIndex() {
        scope.launch(Dispatchers.IO) {
            val keys = mutableSetOf<String>()
            var totalBytes = 0L
            audioRootDir.listFiles()?.filter { it.isDirectory }?.forEach { dir ->
                val parts = dir.name.split("_s")
                if (parts.size == 2) {
                    val recId = parts[0]
                    val sNum = parts[1].toIntOrNull()
                    val files = dir.listFiles()?.filter { it.extension == "mp3" && it.length() > 1024 }.orEmpty()
                    totalBytes += files.sumOf { it.length() }
                    if (sNum != null) {
                        val expected = QuranMetadata.getSurahMeta(sNum).ayahCount
                        if (files.size >= expected) {
                            keys.add("$recId:$sNum")
                        }
                    }
                }
            }
            _state.update { it.copy(downloadedSurahKeys = keys, totalOfflineBytes = totalBytes) }
        }
    }

    fun playAyah(
        surahNumber: Int,
        ayahNumber: Int,
        reciterId: String = _state.value.reciterId,
        bitrateKbps: Int = _state.value.bitrateKbps,
        autoAdvance: Boolean = true
    ) {
        releasePlayer()
        _state.update {
            it.copy(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                reciterId = reciterId,
                bitrateKbps = bitrateKbps,
                isBuffering = true,
                isPlaying = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        val localFile = getLocalAyahFile(reciterId, surahNumber, ayahNumber)
        val sourcePath = if (localFile.exists() && localFile.length() > 1024) {
            localFile.absolutePath
        } else {
            buildStreamUrl(reciterId, surahNumber, ayahNumber, bitrateKbps)
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(sourcePath)
                setOnPreparedListener { player ->
                    try {
                        val speed = _state.value.playbackSpeed
                        player.playbackParams = player.playbackParams.setSpeed(speed)
                    } catch (_: Exception) {
                        // Some emulators ignore speed params
                    }
                    player.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = player.duration.coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    startProgressPolling()
                }
                setOnCompletionListener {
                    handleTrackComplete(autoAdvance)
                }
                setOnErrorListener { _, what, extra ->
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "Audio stream unavailable ($what/$extra). Try another reciter or download when online."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = e.localizedMessage ?: "Failed to load audio."
                )
            }
        }
    }

    private fun handleTrackComplete(autoAdvance: Boolean) {
        val current = _state.value
        if (current.loopAyah) {
            playAyah(current.surahNumber, current.ayahNumber, current.reciterId, current.bitrateKbps, autoAdvance)
            return
        }
        val nextDone = current.repeatDone + 1
        if (nextDone < current.repeatTarget) {
            _state.update { it.copy(repeatDone = nextDone) }
            playAyah(current.surahNumber, current.ayahNumber, current.reciterId, current.bitrateKbps, autoAdvance)
            return
        }
        _state.update { it.copy(repeatDone = 0) }
        if (autoAdvance) {
            val meta = QuranMetadata.getSurahMeta(current.surahNumber)
            if (current.ayahNumber < meta.ayahCount) {
                playAyah(current.surahNumber, current.ayahNumber + 1, current.reciterId, current.bitrateKbps, true)
            } else {
                _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                stopProgressPolling()
            }
        } else {
            _state.update { it.copy(isPlaying = false, positionMs = 0) }
            stopProgressPolling()
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null) {
            try {
                if (mp.isPlaying) {
                    mp.pause()
                    _state.update { it.copy(isPlaying = false) }
                    stopProgressPolling()
                } else {
                    mp.start()
                    _state.update { it.copy(isPlaying = true) }
                    startProgressPolling()
                }
                return
            } catch (_: Exception) {
                // Re-prepare below
            }
        }
        val s = _state.value
        playAyah(s.surahNumber, s.ayahNumber, s.reciterId, s.bitrateKbps, true)
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.pause()
            }
        } catch (_: Exception) {}
        _state.update { it.copy(isPlaying = false) }
        stopProgressPolling()
    }

    fun seekTo(positionMs: Int) {
        try {
            mediaPlayer?.seekTo(positionMs.coerceAtLeast(0))
            _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0)) }
        } catch (_: Exception) {}
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.playbackParams = mp.playbackParams.setSpeed(speed)
                }
            }
        } catch (_: Exception) {}
    }

    fun toggleLoopAyah() {
        _state.update { it.copy(loopAyah = !it.loopAyah) }
    }

    fun cycleRepeatTarget() {
        _state.update {
            val next = when (it.repeatTarget) {
                1 -> 3
                3 -> 5
                else -> 1
            }
            it.copy(repeatTarget = next, repeatDone = 0)
        }
    }

    fun nextAyah() {
        val s = _state.value
        val meta = QuranMetadata.getSurahMeta(s.surahNumber)
        if (s.ayahNumber < meta.ayahCount) {
            playAyah(s.surahNumber, s.ayahNumber + 1, s.reciterId, s.bitrateKbps)
        } else if (s.surahNumber < 114) {
            playAyah(s.surahNumber + 1, 1, s.reciterId, s.bitrateKbps)
        }
    }

    fun previousAyah() {
        val s = _state.value
        if (s.ayahNumber > 1) {
            playAyah(s.surahNumber, s.ayahNumber - 1, s.reciterId, s.bitrateKbps)
        } else if (s.surahNumber > 1) {
            val prevMeta = QuranMetadata.getSurahMeta(s.surahNumber - 1)
            playAyah(prevMeta.number, prevMeta.ayahCount, s.reciterId, s.bitrateKbps)
        }
    }

    fun selectReciter(reciterId: String, autoplayIfActive: Boolean = true) {
        val wasPlaying = _state.value.isPlaying
        _state.update { it.copy(reciterId = reciterId, errorMessage = null) }
        if (autoplayIfActive && wasPlaying) {
            playAyah(_state.value.surahNumber, _state.value.ayahNumber, reciterId, _state.value.bitrateKbps)
        }
    }

    fun setBitrate(kbps: Int) {
        _state.update { it.copy(bitrateKbps = if (kbps == 64) 64 else 128) }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        _state.update { it.copy(sleepTimerMinutes = minutes) }
        if (minutes != null && minutes > 0) {
            sleepTimerJob = scope.launch {
                delay(minutes * 60_000L)
                pause()
                _state.update { it.copy(sleepTimerMinutes = null) }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun downloadSurahOffline(
        reciterId: String,
        surahNumber: Int,
        bitrateKbps: Int = _state.value.bitrateKbps,
        wifiOnly: Boolean = true
    ) {
        if (wifiOnly && !isOnWifi()) {
            _state.update {
                it.copy(errorMessage = "Wi-Fi only downloads enabled in Settings. Connect to Wi-Fi or turn off Wi-Fi Only.")
            }
            return
        }
        downloadJob?.cancel()
        val key = "$reciterId:$surahNumber"
        val meta = QuranMetadata.getSurahMeta(surahNumber)
        downloadJob = scope.launch(Dispatchers.IO) {
            _state.update {
                it.copy(
                    activeDownloadKey = key,
                    downloadProgress = 0f,
                    downloadStatus = "Downloading ${meta.englishName} (0/${meta.ayahCount})",
                    errorMessage = null
                )
            }
            val dir = File(audioRootDir, "${reciterId}_s${surahNumber}").apply { mkdirs() }
            var completed = 0
            try {
                for (a in 1..meta.ayahCount) {
                    val outFile = File(dir, "a${a}.mp3")
                    if (!outFile.exists() || outFile.length() < 1024) {
                        val url = buildStreamUrl(reciterId, surahNumber, a, bitrateKbps)
                        val req = Request.Builder().url(url).build()
                        client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) {
                                throw Exception("Failed HTTP ${resp.code} on ayah $a")
                            }
                            val bytes = resp.body?.bytes() ?: throw Exception("Empty audio body")
                            outFile.writeBytes(bytes)
                        }
                    }
                    completed++
                    val prog = completed.toFloat() / meta.ayahCount.toFloat()
                    _state.update {
                        it.copy(
                            downloadProgress = prog,
                            downloadStatus = "Downloading ${meta.englishName} ($completed/${meta.ayahCount})"
                        )
                    }
                }
                _state.update {
                    it.copy(
                        activeDownloadKey = null,
                        downloadProgress = 1f,
                        downloadStatus = "${meta.englishName} saved offline"
                    )
                }
                refreshOfflineIndex()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        activeDownloadKey = null,
                        downloadProgress = 0f,
                        downloadStatus = "",
                        errorMessage = "Download failed: ${e.localizedMessage ?: "Network error"}"
                    )
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        _state.update { it.copy(activeDownloadKey = null, downloadProgress = 0f, downloadStatus = "") }
    }

    fun deleteDownloadedSurah(reciterId: String, surahNumber: Int) {
        scope.launch(Dispatchers.IO) {
            val dir = File(audioRootDir, "${reciterId}_s${surahNumber}")
            if (dir.exists()) dir.deleteRecursively()
            refreshOfflineIndex()
        }
    }

    fun deleteAllOfflineAudio() {
        scope.launch(Dispatchers.IO) {
            audioRootDir.deleteRecursively()
            audioRootDir.mkdirs()
            refreshOfflineIndex()
        }
    }

    private fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    try {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(it.durationMs)
                            )
                        }
                    } catch (_: Exception) {}
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
    }

    private fun releasePlayer() {
        stopProgressPolling()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }

    fun release() {
        sleepTimerJob?.cancel()
        downloadJob?.cancel()
        releasePlayer()
    }
}
