package com.example.data

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerSchedule(
    val cityLabel: String,
    val timezoneId: String,
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry?,
    val nextCountdown: String,
    val isValid: Boolean,
    val source: String // "AlAdhan API" or "Local Astronomical"
)

object PrayerTimeCalculator {

    data class CityPreset(
        val name: String,
        val country: String,
        val lat: Double,
        val lng: Double,
        val timezoneId: String
    ) {
        val displayLabel: String get() = "$name, $country"
    }

    val defaultCity = CityPreset("Mukalla", "Yemen", 14.5425, 49.1242, "Asia/Aden")

    val cities: List<CityPreset> = listOf(
        defaultCity,
        CityPreset("Sana'a", "Yemen", 15.3694, 44.1910, "Asia/Aden"),
        CityPreset("Aden", "Yemen", 12.7855, 45.0187, "Asia/Aden"),
        CityPreset("Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityPreset("Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        CityPreset("Riyadh", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CityPreset("Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CityPreset("Amman", "Jordan", 31.9454, 35.9284, "Asia/Amman"),
        CityPreset("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CityPreset("Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        CityPreset("London", "UK", 51.5072, -0.1276, "Europe/London"),
        CityPreset("New York", "USA", 40.7128, -74.0060, "America/New_York"),
        CityPreset("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur")
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    fun findCity(name: String): CityPreset =
        cities.find { it.name.equals(name, ignoreCase = true) || it.displayLabel.equals(name, ignoreCase = true) }
            ?: defaultCity

    /**
     * Fetches accurate prayer times from the AlAdhan Prayer Times API (method=4: Umm Al-Qura),
     * falling back to city-timezone-corrected astronomical calculation only if it passes strict
     * AM/PM sanity checks. Returns isValid=false if neither source yields valid times so UI hides
     * the Next Prayer card instead of showing erroneous times.
     */
    suspend fun fetchValidatedSchedule(city: CityPreset): PrayerSchedule = withContext(Dispatchers.IO) {
        val tz = TimeZone.getTimeZone(city.timezoneId)
        val nowInCity = Calendar.getInstance(tz)

        // 1. Primary: AlAdhan API by city + country
        val apiEntries = try {
            val encodedCity = URLEncoder.encode(city.name, "UTF-8")
            val encodedCountry = URLEncoder.encode(city.country, "UTF-8")
            val url = "https://api.aladhan.com/v1/timingsByCity?city=$encodedCity&country=$encodedCountry&method=4"
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) null
                else parseAlAdhanResponse(resp.body?.string())
            }
        } catch (_: Exception) {
            null
        }

        if (apiEntries != null && isValidPrayerSchedule(apiEntries)) {
            val (next, countdown) = resolveNextPrayer(apiEntries, nowInCity)
            return@withContext PrayerSchedule(
                cityLabel = city.displayLabel,
                timezoneId = city.timezoneId,
                entries = apiEntries,
                nextPrayer = next,
                nextCountdown = countdown,
                isValid = true,
                source = "AlAdhan API"
            )
        }

        // 2. Fallback: local astronomical formula using the CITY's real timezone (never device default!)
        val localEntries = calculateToday(city.lat, city.lng, city.timezoneId, nowInCity)
        if (isValidPrayerSchedule(localEntries)) {
            val (next, countdown) = resolveNextPrayer(localEntries, nowInCity)
            return@withContext PrayerSchedule(
                cityLabel = city.displayLabel,
                timezoneId = city.timezoneId,
                entries = localEntries,
                nextPrayer = next,
                nextCountdown = countdown,
                isValid = true,
                source = "Astronomical"
            )
        }

        // 3. Could not validate — return invalid schedule so UI hides Next Prayer card
        PrayerSchedule(
            cityLabel = city.displayLabel,
            timezoneId = city.timezoneId,
            entries = emptyList(),
            nextPrayer = null,
            nextCountdown = "",
            isValid = false,
            source = "Unavailable"
        )
    }

    private fun parseAlAdhanResponse(jsonStr: String?): List<PrayerTimeEntry>? {
        if (jsonStr.isNullOrBlank()) return null
        val root = JSONObject(jsonStr)
        if (root.optInt("code") != 200) return null
        val timings = root.optJSONObject("data")?.optJSONObject("timings") ?: return null
        val specs = listOf(
            "Fajr" to "الفجر",
            "Sunrise" to "الشروق",
            "Dhuhr" to "الظهر",
            "Asr" to "العصر",
            "Maghrib" to "المغرب",
            "Isha" to "العشاء"
        )
        val result = mutableListOf<PrayerTimeEntry>()
        for ((eng, ar) in specs) {
            val raw = timings.optString(eng, "").substringBefore(" ").trim()
            val parts = raw.split(":")
            if (parts.size != 2) return null
            val hr = parts[0].toIntOrNull() ?: return null
            val mn = parts[1].toIntOrNull() ?: return null
            if (hr !in 0..23 || mn !in 0..59) return null
            result.add(fromHourMinute(eng, ar, hr, mn))
        }
        return result
    }

    fun calculateToday(
        lat: Double,
        lng: Double,
        timezoneId: String,
        calendar: Calendar = Calendar.getInstance(TimeZone.getTimeZone(timezoneId))
    ): List<PrayerTimeEntry> {
        val tz = TimeZone.getTimeZone(timezoneId)
        val tzOffsetHours = tz.getOffset(calendar.timeInMillis) / 3_600_000.0
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - lng / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqTime = q / 15.0 - fixHour(ra)

        val noon = fixHour(12.0 + tzOffsetHours - lng / 15.0 - eqTime)
        val fajr = noon - sunAngleOffset(lat, decl, 18.5) // Umm Al-Qura 18.5°
        val sunrise = noon - sunAngleOffset(lat, decl, 0.833)
        val asr = noon + asrOffset(lat, decl, 1.0)
        val maghrib = noon + sunAngleOffset(lat, decl, 0.833)
        val isha = maghrib + 1.5 // Umm Al-Qura 90 min after Maghrib

        return listOf(
            toEntry("Fajr", "الفجر", fajr),
            toEntry("Sunrise", "الشروق", sunrise),
            toEntry("Dhuhr", "الظهر", noon),
            toEntry("Asr", "العصر", asr),
            toEntry("Maghrib", "المغرب", maghrib),
            toEntry("Isha", "العشاء", isha)
        )
    }

    /**
     * Strict sanity guard: Fajr MUST be AM (02:00..07:30), Maghrib/Isha MUST be PM,
     * and all 6 prayers must be strictly chronological.
     */
    fun isValidPrayerSchedule(entries: List<PrayerTimeEntry>): Boolean {
        val map = entries.associateBy { it.name }
        val fajr = map["Fajr"] ?: return false
        val sunrise = map["Sunrise"] ?: return false
        val dhuhr = map["Dhuhr"] ?: return false
        val asr = map["Asr"] ?: return false
        val maghrib = map["Maghrib"] ?: return false
        val isha = map["Isha"] ?: return false

        val fajrOk = fajr.minutesOfDay in (2 * 60)..(7 * 60 + 30) && fajr.time12.endsWith("AM")
        val sunriseOk = sunrise.minutesOfDay in (4 * 60)..(9 * 60 + 30) && sunrise.time12.endsWith("AM")
        val dhuhrOk = dhuhr.minutesOfDay in (11 * 60)..(14 * 60 + 30)
        val asrOk = asr.minutesOfDay in (14 * 60)..(18 * 60 + 30) && asr.time12.endsWith("PM")
        val maghribOk = maghrib.minutesOfDay in (16 * 60 + 30)..(21 * 60) && maghrib.time12.endsWith("PM")
        val ishaOk = isha.minutesOfDay in (18 * 60)..(23 * 60 + 30) && isha.time12.endsWith("PM")
        val ordered = fajr.minutesOfDay < sunrise.minutesOfDay &&
            sunrise.minutesOfDay < dhuhr.minutesOfDay &&
            dhuhr.minutesOfDay < asr.minutesOfDay &&
            asr.minutesOfDay < maghrib.minutesOfDay &&
            maghrib.minutesOfDay < isha.minutesOfDay

        return fajrOk && sunriseOk && dhuhrOk && asrOk && maghribOk && ishaOk && ordered
    }

    private fun resolveNextPrayer(entries: List<PrayerTimeEntry>, nowInCity: Calendar): Pair<PrayerTimeEntry, String> {
        val nowMinutes = nowInCity.get(Calendar.HOUR_OF_DAY) * 60 + nowInCity.get(Calendar.MINUTE)
        val prayersOnly = entries.filter { it.name != "Sunrise" }
        val next = prayersOnly.firstOrNull { it.minutesOfDay > nowMinutes } ?: prayersOnly.first()
        var diff = next.minutesOfDay - nowMinutes
        if (diff <= 0) diff += 24 * 60
        val h = diff / 60
        val m = diff % 60
        val countdown = if (h > 0) "in ${h}h ${m}m" else "in ${m}m"
        return next to countdown
    }

    fun getGregorianDateString(): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(Date())

    fun getHijriDateString(): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val hDate = HijrahDate.from(LocalDate.now())
                val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy 'AH'", Locale.ENGLISH)
                hDate.format(formatter)
            } else {
                kuwaitiHijriApprox(Calendar.getInstance())
            }
        } catch (_: Exception) {
            kuwaitiHijriApprox(Calendar.getInstance())
        }
    }

    private fun kuwaitiHijriApprox(cal: Calendar): String {
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val m = cal.get(Calendar.MONTH) + 1
        val y = cal.get(Calendar.YEAR)
        val jd = floor(julianDate(y, m, d))
        val l = jd - 1948440.0 + 10632.0
        val n = floor((l - 1.0) / 10631.0)
        val l2 = l - 10631.0 * n + 354.0
        val j = (floor((10985.0 - l2) / 5316.0)) * (floor((50.0 * l2) / 17719.0)) +
            (floor(l2 / 5670.0)) * (floor((43.0 * l2) / 15238.0))
        val l3 = l2 - (floor((30.0 - j) / 15.0)) * (floor((17719.0 * j) / 50.0)) -
            (floor(j / 16.0)) * (floor((15238.0 * j) / 43.0)) + 29.0
        val hMonth = floor((24.0 * l3) / 709.0).toInt().coerceIn(1, 12)
        val hDay = (l3 - floor((709.0 * hMonth) / 24.0)).toInt()
        val hYear = (30.0 * n + j - 30.0).toInt()
        val names = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qa'dah", "Dhu al-Hijjah"
        )
        return "$hDay ${names[hMonth - 1]} $hYear AH"
    }

    private fun fromHourMinute(name: String, arabic: String, hr24: Int, mn: Int): PrayerTimeEntry {
        val totalMin = hr24 * 60 + mn
        val amPm = if (hr24 < 12) "AM" else "PM"
        val hr12 = when {
            hr24 == 0 -> 12
            hr24 > 12 -> hr24 - 12
            else -> hr24
        }
        return PrayerTimeEntry(
            name = name,
            arabicName = arabic,
            time24 = String.format(Locale.US, "%02d:%02d", hr24, mn),
            time12 = String.format(Locale.US, "%d:%02d %s", hr12, mn, amPm),
            minutesOfDay = totalMin
        )
    }

    private fun toEntry(name: String, arabic: String, hoursFloat: Double): PrayerTimeEntry {
        val h = fixHour(hoursFloat)
        val totalMin = (h * 60.0).toInt().coerceIn(0, 1439)
        return fromHourMinute(name, arabic, totalMin / 60, totalMin % 60)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunAngleOffset(lat: Double, decl: Double, angle: Double): Double {
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        return acosDeg((num / den).coerceIn(-1.0, 1.0)) / 15.0
    }

    private fun asrOffset(lat: Double, decl: Double, factor: Double): Double {
        val angle = -acotDeg(factor + tanDeg(kotlin.math.abs(lat - decl)))
        return sunAngleOffset(lat, decl, angle)
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = kotlin.math.asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun acosDeg(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun acotDeg(x: Double) = atan(1.0 / x) * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        var v = a - 360.0 * floor(a / 360.0)
        if (v < 0) v += 360.0
        return v
    }
    private fun fixHour(a: Double): Double {
        var v = a - 24.0 * floor(a / 24.0)
        if (v < 0) v += 24.0
        return v
    }
}
