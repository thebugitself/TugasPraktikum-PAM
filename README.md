# TugasPraktikum-PAM

Kumpulan tugas praktikum mata kuliah **Pengembangan Aplikasi Mobile (PAM)**, semua proyek berbasis **Kotlin Multiplatform** + Compose Multiplatform, dikumpulkan dalam satu repositori.

## Daftar Proyek

| Folder | Proyek | Target |
|---|---|---|
| [`KMP1HelloWorld/`](./KMP1HelloWorld) | Hello World KMP | Android, iOS |
| [`LaporKampusKtor/`](./LaporKampusKtor) | LaporKampus, Networking REST API dengan Ktor (P6) | Android, iOS |
| [`LaporKampusLokal/`](./LaporKampusLokal) | LaporKampus, Penyimpanan Lokal dan Offline-first dengan SQLDelight (P7) | Android, iOS |
| [`LaporKampusAI/`](./LaporKampusAI) | LaporKampus, Integrasi AI dengan Gemini (P9) | Android, Desktop (JVM) |
| [`LaporKampusTest/`](./LaporKampusTest) | LaporKampus, Testing, Dependency Injection (Koin), dan Debugging (P10) | Android, Desktop (JVM) |
| [`LaporKampusPlatform/`](./LaporKampusPlatform) | LaporKampus, Fitur Khusus Platform: kamera, lokasi, notifikasi (P8) | Android, Desktop (JVM) |
| [`MyProfileApp/`](./MyProfileApp) | Aplikasi Profil (Compose Multiplatform) | Android, Desktop (JVM) |
| [`LaporKampus/`](./LaporKampus) | LaporKampus, Navigasi Antar Layar (P5) | Android, iOS |
| [`NewsFeedSimulator/`](./NewsFeedSimulator) | Simulasi News Feed (Flow / StateFlow / Coroutines) | Android, iOS |

## Struktur

```
TugasPraktikum-PAM/
├── KMP1HelloWorld/
│   ├── androidApp/
│   ├── iosApp/
│   └── shared/
├── LaporKampus/
│   ├── androidApp/
│   ├── iosApp/
│   └── shared/
├── LaporKampusKtor/
│   ├── androidApp/
│   ├── iosApp/
│   └── shared/
├── LaporKampusLokal/
│   ├── androidApp/
│   ├── iosApp/
│   └── shared/
├── LaporKampusAI/
│   ├── androidApp/
│   ├── desktopApp/
│   └── shared/
├── LaporKampusTest/
│   ├── androidApp/
│   ├── desktopApp/
│   └── shared/
├── LaporKampusPlatform/
│   ├── androidApp/
│   ├── desktopApp/
│   └── shared/
├── MyProfileApp/
│   ├── androidApp/
│   ├── desktopApp/
│   └── shared/
└── NewsFeedSimulator/
    ├── androidApp/
    ├── iosApp/
    └── shared/
```

Setiap folder adalah proyek Gradle yang berdiri sendiri (masing-masing punya `settings.gradle.kts` dan `gradlew` sendiri), jadi dibuka satu per satu di Android Studio — bukan sebagai single root project.

## Menjalankan

```bash
cd <nama-proyek>
./gradlew :androidApp:assembleDebug     # build APK Android
./gradlew :desktopApp:run               # MyProfileApp saja (target Desktop)
```

Untuk target iOS, buka folder `iosApp/` di Xcode.
