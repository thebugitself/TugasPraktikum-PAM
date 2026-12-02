# LaporKampus (P10: Testing, Dependency Injection, dan Debugging)

Lanjutan LaporKampus dari P9. Tiga hal ditambahkan: **unit test dan UI test** dengan fake (tanpa internet, tanpa kunci API), **dependency injection dengan Koin**, dan latihan **membaca stack trace**.

## Menjalankan test

```
./gradlew :shared:jvmTest              # semua test, di JVM desktop, tanpa emulator (detik)
./gradlew :shared:koverLogJvm          # persen coverage
./gradlew :shared:koverHtmlReportJvm   # laporan HTML: shared/build/reports/kover/htmlJvm/index.html
```

Hasil terakhir (`docs/hasil-test.txt`): **63 test, semuanya lulus**, **line coverage 64,6%** (target RPS minimal 60%).

| Kelas test | Jumlah | Yang diperiksa |
|---|---|---|
| `FormUiStateTest` | 6 | Aturan `bisaKirim` (form kosong, judul/lokasi hanya spasi, sedang mengirim) |
| `FormLaporanViewModelTest` | 5 | Kirim berhasil/gagal, form kosong, kategori+urgensi ikut terkirim, saran AI tidak terkirim otomatis |
| `FormFotoLokasiTest` | 7 | Foto/lokasi diterima, ditolak, dibatalkan; izin ditolak tidak mengunci form |
| `AsistenViewModelTest` | 7 | Kosong, Saran, Gagal, deskripsi kosong, Abaikan, evaluasi 10 kasus (benar dan salah) |
| `DaftarDetailViewModelTest` | 5 | Memuat lalu Berhasil, Gagal lalu Coba lagi, segarkan gagal menjaga daftar lama, detail ada/tidak ada |
| `JaringanTest` | 8 | `MockEngine` Ktor: DTO ke Laporan, 404, 500, kirim, `AsistenGemini` (sukses, 429, kosong, JSON rusak) |
| `JudulDanPesanTest` | 5 | Judul dipotong 40 karakter, terjemahan exception ke pesan ramah |
| `ModulAplikasiTest` | 4 | Modul Koin lengkap, `single` berbagi satu sumber, asisten dipilih dari kunci |
| `LayarUiTest` | 7 | `runComposeUiTest`: form, daftar, daftar gagal, layar AI gagal, detail, Kartu Saran |
| `AiTest`, `GedungTerdekatTest`, `SharedCommonTest` | 9 | Prompt, bentuk JSON permintaan, sensor kunci, 10 kasus uji, gedung terdekat |

### Fake (di `commonTest/.../data/Fake.kt`)

| Fake | Sifat |
|---|---|
| `SumberUji` | Cepat (tanpa jaringan), bisa diatur (`gagal = true`), bisa diperiksa (`terkirim`) |
| `AsistenGagal` | Selalu `Result.failure`, membuktikan layar menampilkan Gagal dan tidak crash |
| `AsistenKunci` | Menjawab sesuai kunci jawaban (atau sengaja salah), untuk menguji hitungan akurasi |
| `MockEngine` | Server palsu untuk `LaporanApi` dan `AsistenGemini` |

### Yang belum tercakup (jujur)

Coverage 64,6% tidak merata. Belum ada test untuk `App.kt` (perakitan navigasi), layar hands-on lama (`latihan/Handson.kt`), `LayarTab` (Profil), dan kode khusus platform (kamera, lokasi, notifikasi). Itu kode "lem" yang lebih cocok diuji lewat UI test di perangkat. Kover juga menghitung kelas buatan compiler, jadi angkanya kasar.

## Dependency injection dengan Koin

`App.kt` tidak lagi merakit `HttpClient`, `LaporanApi`, sumber, atau ViewModel dengan tangan. Semuanya ada di `di/ModulAplikasi.kt`:

```kotlin
val dataModule = module {
    single { buatClient() }
    single(KLIEN_AI) { buatClient(15_000) }
    single { LaporanApi(get()) }
    single<Sumber<Laporan>> { SumberLaporanJaringan(get()) }
    single<AsistenLaporan> {                          // ganti asisten cukup di satu blok ini
        val kunci = get<KunciGemini>().nilai
        if (kunci.isBlank()) AsistenPalsu() else AsistenGemini(get(KLIEN_AI), kunci)
    }
}
val uiModule = module {
    viewModel { DaftarViewModel(get()) }
    viewModel { AsistenViewModel(get()) }
    viewModel { (id: Int) -> DetailViewModel(id, get()) }
    viewModel { params -> FormLaporanViewModel(get(), params.getOrNull<IsianAwal>()) }
}
```

- `single` untuk sumber: form dan detail berbagi satu sumber, jadi laporan yang baru dikirim ditemukan oleh detail.
- Objek khusus platform (`Pemberitahu`, `KunciGemini`) masuk lewat modul tambahan dari titik masuk: `App(modulPlatform = module { ... })` di `MainActivity`, `main.kt` desktop, dan `MainViewController` iOS.
- Layar memperoleh ViewModel lewat `koinViewModel<...>()`. Isi layar tidak berubah.
- Test memakai `uiModule` yang sama persis, dan hanya mengganti modul data dengan modul uji.

## Debugging: membaca stack trace

Kode dari modul dijalankan di JVM (nomor baris di bawah menyesuaikan satu baris `package` tambahan):

```
Siap: Laporan(id=1, prioritas=2)
java.lang.IllegalStateException: Gagal memuat 7
	at debugdemo.FileKt.muat(File.kt:10)            <- pembungkus, baris throw
Caused by: java.lang.NumberFormatException: For input string: "tinggi"
	at java.base/java.lang.Integer.parseInt(Integer.java:662)   <- kode pustaka, dilewati
	at debugdemo.FileKt.keLaporan(File.kt:5)        <- BARIS PERTAMA KODE KITA: perbaiki di sini
```

Urutan baca: baris paling atas (jenis error), turun ke `Caused by` (penyebab asli), lewati baris `java`, ambil baris pertama dari paket sendiri. Perbaikannya di `keLaporan`: `prioritas.toIntOrNull() ?: 3`, bukan di baris `throw`.

Log di Logcat memakai awalan `LaporKampus` (`println("LaporKampus ...")`). Filter: `package:mine message:LaporKampus`, atau `package:mine is:crash`. Pesan error yang memuat `?key=` disensor sebelum dicetak.
