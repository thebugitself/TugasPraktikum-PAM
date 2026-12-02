# LaporKampus

Aplikasi lapor fasilitas kampus (Kotlin Multiplatform + Compose Multiplatform). Tugas Praktikum P5: Navigasi Antar Layar.

## Tangkapan layar

| Beranda | Detail | Form |
|---|---|---|
| <img src="docs/screenshots/1-beranda.png" width="220"> | <img src="docs/screenshots/2-detail.png" width="220"> | <img src="docs/screenshots/3-form.png" width="220"> |

| Asisten | Profil |
|---|---|
| <img src="docs/screenshots/4-asisten.png" width="220"> | <img src="docs/screenshots/5-profil.png" width="220"> |

## Struktur

```
shared/src/commonMain/kotlin/com/akhdan/laporkampus/
├── App.kt          NavHost + NavigationBar
├── nav/            Rute.kt, Tab.kt, PindahTab.kt
├── data/           Laporan, PenyimpananLaporan (data palsu di memori)
├── ui/             LayarDaftar, LayarDetail, DetailViewModel, FormLaporan*, LayarTab
└── latihan/        Handson1-3 (hands-on P5)
```

Navigation: `org.jetbrains.androidx.navigation:navigation-compose` 2.10.0 + plugin `kotlinx-serialization`.
Jalankan: `./gradlew :androidApp:installDebug`.
