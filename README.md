# Sanzz Client - GTA SA:MP Launcher

Proyek ini adalah launcher untuk GTA SA:MP Android sesuai dengan spesifikasi yang diminta.

## Fitur yang diimplementasikan:
1. **Splash Screen:** Lottie Animation & Logo Sanzz Client dengan loading 3 detik.
2. **Home Screen:** Menggunakan MVVM + Coroutines untuk mock API Status Server, Player Online, Ping, dan Client Version.
3. **Play Button:**
   - Cek internet (melalui Retrofit).
   - Cek storage permission.
   - Cek instalasi direktori GTA SA (com.rockstargames.gtasa).
   - Menjalankan GTA SA otomatis jika tersedia.
4. **Download Client:** Progress Bar simulasi coroutine jika tidak ada file instalasi.
5. **Update Checker:** Jika versi mock API bukan 1.0.0 maka tombol update muncul.
6. **Settings:** Toggle Dark Mode, Auto Update, dan Clear Cache.
7. **Desain Modern:** Material Design 3, Dark Gaming theme, Rounded Corners, Ripple Effect.

## Cara Menjalankan:
1. Ekstrak file zip ini.
2. Buka **Android Studio**.
3. Pilih **File > Open**, dan pilih folder `SanzzClient` ini.
4. Tunggu Gradle Sync selesai.
5. Klik **Run (Shift + F10)**.

*Catatan: API di mock dalam `MainRepository.kt` karena tidak ada URL backend yang diberikan.*