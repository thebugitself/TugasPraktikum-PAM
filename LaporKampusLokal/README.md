# LaporKampus (P7: Penyimpanan Lokal dan Offline-first)

Lanjutan LaporKampus dari P6. Data sekarang disimpan di perangkat dengan **SQLDelight**, dan aplikasi tetap berguna tanpa internet: daftar terakhir tetap tampil, dan draf form tersimpan otomatis.

## Alur offline-first

```
        ┌── segarkan() ──┐
Server ─┤ ambil dulu,    ├─> Database (SQLite) ──Flow──> ViewModel ──> Layar
        │ baru tulis     │        ^
        └────────────────┘        └── kirim() menulis hasil POST ke sini juga
```

- Layar **tidak** membaca hasil jaringan. Layar mengamati query database lewat `asFlow()` + `mapToList`.
- `segarkan()` mengambil dari server **dulu**; baru kalau berhasil, `hapusDariServer` + `simpan` dijalankan dalam satu `transaction`. Kalau server gagal, exception keluar sebelum database disentuh, jadi data lama aman.
- Kegagalan jaringan bukan lagi keadaan layar, tetapi pesan kecil "Offline. Menampilkan data terakhir." dengan tombol Coba lagi.
- Draf form (`Draf.sq`) disimpan otomatis setelah pengguna berhenti mengetik 500 ms (`debounce`), dibaca lagi saat form dibuka, dan dihapus setelah laporan terkirim. Kirim yang gagal tidak menghapus draf.

## Skema (`shared/src/commonMain/sqldelight/.../db/`)

| Berkas | Isi |
|---|---|
| `Laporan.sq` | `LaporanEntity` + query `semua`, `byId`, `simpan`, `hapusSemua`, `hapusDariServer` |
| `Draf.sq` | `Draf` (satu baris, id 1) + `simpanDraf`, `ambilDraf`, `hapusDraf` |
| `Preferensi.sq` | Nilai kecil berkunci (jumlah aplikasi dibuka, mode jaringan) |
| `Catatan.sq` | Hands-on 2 dan 3 (catatan dengan `AUTOINCREMENT`) |

Driver per platform lewat `expect class DriverFactory`: Android (`AndroidSqliteDriver`, butuh Context dari `MainActivity`) dan iOS (`NativeSqliteDriver`, belum diuji, tidak ada Mac).

## Struktur

```
shared/src/commonMain/kotlin/com/akhdan/laporkampus/
├── App.kt                     database dibuat sekali, sumber diganti per mode jaringan
├── data/
│   ├── DriverFactory.kt       expect class (actual di androidMain dan iosMain)
│   ├── SumberLaporanOffline.kt  pantauSemua, segarkan, kirim
│   ├── Preferensi.kt, LaporanDto.kt, LaporanApi.kt, Pesan.kt, Jaringan.kt
├── ui/                        DaftarViewModel, DetailViewModel, FormLaporanViewModel (+ draf)
└── latihan/Handson.kt         CatatanRepository + CatatanScreen (Hands-on 2 dan 3)
```

## Tangkapan layar

| Daftar saat offline | Draf kembali setelah aplikasi ditutup | Catatan offline (Hands-on) |
|---|---|---|
| <img src="docs/screenshots/1-daftar-offline.png" width="220"> | <img src="docs/screenshots/2-draf-kembali.png" width="220"> | <img src="docs/screenshots/3-catatan-offline.png" width="220"> |

"Offline" disimulasikan dengan alamat server yang salah (pilihan di tab Profil, tersimpan di database), karena mode pesawat memutus koneksi adb. Jenis kegagalannya sama.

## Catatan

- Server latihan (JSONPlaceholder) tidak menyimpan laporan baru. Laporan yang dikirim aplikasi diberi id mulai 1000, dan `segarkan` hanya menimpa baris dengan id < 1000 supaya laporan lokal tidak hilang.
- Jalankan: `./gradlew :androidApp:installDebug`
