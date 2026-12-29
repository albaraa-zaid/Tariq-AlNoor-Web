# Noor Al-Qur'an — Tariq AlNoor

A luxury, privacy-first, offline-capable Android Quran app built with **Kotlin** and **Jetpack Compose (Material 3)**.

## Features
- **Home (Dual Layout)**: Glowing dark emerald Verse of the Day & Light Cream Daily Home with astronomically calculated prayer times (Fajr, Dhuhr, Asr, Maghrib, Isha) and Hijri date.
- **Browse Quran**: Live search across 114 Surahs, Last Read bookmark banner, Surahs / Juz' / Bookmarks tabs, and complete 30-Juz grid.
- **Quran Reader & Full Mushaf Reading Mode**: Amiri Uthmani calligraphy, ornate gold ayah markers, Sahih International translations, font size slider, Night mode, tap-to-memorize tracking, and distraction-free 604-page Mushaf view.
- **Go to Page Sheet**: Quick jump by Page (1–604), Juz (1–30), or Surah, plus live reading settings and page bookmarking.
- **Audio Player & 18 Real Reciters**: Midnight blue audio studio with live Islamic Network CDN streaming (`cdn.islamic.network`), waveform scrubber, loop/repeat/speed/sleep timer, reciter preview, and real byte-by-byte offline Surah downloads.
- **Journey Map & Achievements**: Winding golden path through all 114 Surahs and 6 real-data-driven badges (First Light, 7-Day Streak, Surah Explorer, Night Reader, Halfway to Noor, Perfect Juz).
- **Progress Analytics**: Real-time overall percentage (`memorized / 6236 * 100`), streak calendar heatmap, 7-day activity bar chart, and empty-state prompt (`ابدأ أول حفظ لك`). Zero hardcoded progress numbers.
- **Digital Tasbih & Authentic Duas**: Persistent haptic tasbih counter and curated Quranic & Prophetic supplications.
- **Privacy & Offline First**: All user data stays locally on device via Jetpack DataStore. No accounts, no tracking, no API keys required.

## Data Sources
- Uthmani Quran JSON cached offline on first launch from: `https://raw.githubusercontent.com/albaraa-zaid/TariqAlNoor/main/app/src/main/assets/quran_uthmani.json`
- Audio streams: `https://cdn.islamic.network/quran/audio/{bitrate}/{reciterId}/{globalAyahNumber}.mp3`

## Build
Open in Android Studio (or run `./gradlew assembleDebug`) with JDK 11+ and Android SDK 37.
