package com.example.data

import android.os.Build
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    data class CityPreset(val name: String, val lat: Double, val lng: Double)

    val cities: List<CityPreset> = listOf(
        CityPreset("Makkah", 21.4225, 39.8262),
        CityPreset("Madinah", 24.4672, 39.6111),
        CityPreset("Cairo", 30.0444, 31.2357),
        CityPreset("Istanbul", 41.0082, 28.9784),
        CityPreset("Riyadh", 24.7136, 46.6753),
        CityPreset("Amman", 31.9454, 35.9284),
        CityPreset("Dubai", 25.2048, 55.2708),
        CityPreset("London", 51.5072, -0.1276),
        CityPreset("New York", 40.7128, -74.0060),
        CityPreset("Kuala Lumpur", 3.1390, 101.6869)
    )

    fun calculateToday(lat: Double, lng: Double, calendar: Calendar = Calendar.getInstance()): List<PrayerTimeEntry> {
        val tzOffsetHours = TimeZone.getDefault().getOffset(calendar.timeInMillis) / 3_600_000.0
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
        val fajr = noon - sunAngleOffset(lat, decl, 18.0)
        val sunrise = noon - sunAngleOffset(lat, decl, 0.833)
        val asr = noon + asrOffset(lat, decl, 1.0)
        val maghrib = noon + sunAngleOffset(lat, decl, 0.833)
        val isha = noon + sunAngleOffset(lat, decl, 17.5)

        return listOf(
            toEntry("Fajr", "الفجر", fajr),
            toEntry("Sunrise", "الشروق", sunrise),
            toEntry("Dhuhr", "الظهر", noon),
            toEntry("Asr", "العصر", asr),
            toEntry("Maghrib", "المغرب", maghrib),
            toEntry("Isha", "العشاء", isha)
        )
    }

    fun getNextPrayer(lat: Double, lng: Double): Pair<PrayerTimeEntry, String> {
        val nowCal = Calendar.getInstance()
        val nowMinutes = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
        val list = calculateToday(lat, lng, nowCal).filter { it.name != "Sunrise" }
        val next = list.firstOrNull { it.minutesOfDay > nowMinutes } ?: list.first()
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
        val l = jd - 1948440 + 10632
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

    private fun toEntry(name: String, arabic: String, hoursFloat: Double): PrayerTimeEntry {
        val h = fixHour(hoursFloat)
        val totalMin = (h * 60.0).toInt().coerceIn(0, 1439)
        val hr24 = totalMin / 60
        val mn = totalMin % 60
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
