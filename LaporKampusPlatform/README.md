# LaporKampus (P8: Fitur Khusus Platform)

Lanjutan LaporKampus dari P6. Form laporan sekarang punya tiga fitur platform: **kamera** (foto bukti), **lokasi** (gedung terdekat), dan **notifikasi** (kabar setelah laporan terkirim). Semua kebutuhan ditulis di `commonMain`, caranya ditulis per platform. Setiap fitur tetap berfungsi saat izin ditolak.

Target: **Android** (diuji di HP) dan **Desktop JVM** (berjalan). iOS hanya kerangka, belum diuji karena tidak ada Mac.

## Pola yang sama untuk ketiganya

| | Kamera | Lokasi | Notifikasi |
|---|---|---|---|
| Kebutuhan di commonMain | `expect fun rememberAmbilFoto` | `expect fun rememberAmbilLokasi` + `gedungTerdekat()` | `interface Pemberitahu` |
| Android | `TakePicturePreview` | `LocationManager` | `NotificationManagerCompat` + channel `status` |
| Desktop | Pilih berkas foto (`FileDialog`) | `TidakTersedia`, pilih gedung dari daftar | Cetak ke log |
| Izin di manifest | `CAMERA` | `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | `POST_NOTIFICATIONS` |
| Diminta saat | Ketuk Ambil foto bukti | Ketuk Gedung terdekat | Laporan terkirim |
| Kalau ditolak | Kirim tanpa foto + pesan + Buka Pengaturan | Pilih gedung dari daftar + Buka Pengaturan | Status tetap terlihat di layar detail |
| Versi palsu untuk tes | `PemberitahuPalsu` menyimpan pesan ke list | `gedungTerdekat` murni commonMain, diuji tanpa GPS | `PemberitahuPalsu` |

Hasil kamera bertipe `ByteArray` (ada di semua platform), bukan `Bitmap` (hanya Android).

## Struktur

```
shared/src/
├── commonMain/.../platform/   Pemberitahu, AmbilFoto, Lokasi, Izin, Getar (expect / interface)
├── commonMain/.../domain/     GedungTerdekat.kt (murni, ada tesnya)
├── androidMain/.../platform/  actual Android + PemberitahuAndroid
├── jvmMain/.../platform/      actual desktop + PemberitahuDesktop
└── iosMain/.../platform/      kerangka iOS (belum diuji)
androidApp/   MainActivity memberikan PemberitahuAndroid(applicationContext) ke App
desktopApp/   main.kt memberikan PemberitahuDesktop() ke App
```

Hanya tiga titik masuk (`MainActivity`, `main.kt`, `MainViewController`) yang tahu platform.

## Tangkapan layar

| Dialog izin kamera | Izin ditolak | Form: foto + lokasi | Detail dengan foto |
|---|---|---|---|
| <img src="docs/screenshots/1-dialog-izin-kamera.png" width="200"> | <img src="docs/screenshots/2-izin-ditolak.png" width="200"> | <img src="docs/screenshots/3-form-foto-lokasi.png" width="200"> | <img src="docs/screenshots/4-detail-foto.png" width="200"> |

## Menjalankan

```
./gradlew :androidApp:installDebug      # Android
./gradlew :desktopApp:run               # Desktop
./gradlew :shared:jvmTest               # tes gedungTerdekat
```

## Catatan

- Koordinat gedung di `domain/GedungTerdekat.kt` adalah contoh sekitar ITERA. Ganti dengan koordinat dari peta.
- Server latihan (JSONPlaceholder) tidak menyimpan foto, jadi foto diingat di memori aplikasi selama aplikasi hidup.
