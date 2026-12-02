# LaporKampus

Aplikasi lapor fasilitas kampus (Kotlin Multiplatform + Compose Multiplatform). Tugas Praktikum P5: Navigasi Antar Layar.

## Peta navigasi

```mermaid
flowchart LR
    subgraph Tab["Menu bawah (pindahTab)"]
        B[RuteBeranda<br/>Daftar laporan]
        A[RuteAsisten<br/>Fitur AI, Modul 9]
        P[RuteProfil<br/>Profil + percobaan]
    end
    D[RuteDetail id<br/>Detail laporan]
    F[RuteForm<br/>Buat laporan]
    L[RuteLatihan nomor<br/>Hands-on P5]

    B -- "ketuk kartu: id" --> D
    B -- "tombol +" --> F
    D -- "Ubah laporan" --> F
    F -- "terkirim: id baru<br/>popUpTo Beranda" --> D
    P -- "id 99 (uji tidak ada)" --> D
    P -- "nomor latihan" --> L
```

| Rute | Layar | Dibuka dari | Data dibawa |
|---|---|---|---|
| `RuteBeranda` | Daftar laporan | Tab Beranda, layar awal | - |
| `RuteAsisten` | Fitur AI (isi di Modul 9) | Tab Asisten | - |
| `RuteProfil` | Profil dan percobaan | Tab Profil | - |
| `RuteDetail(id)` | Detail satu laporan (memuat sendiri lewat `DetailViewModel`) | Kartu di daftar | `id: Int` |
| `RuteForm` | Buat laporan | Tombol + di daftar, "Ubah laporan" di detail | - |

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
