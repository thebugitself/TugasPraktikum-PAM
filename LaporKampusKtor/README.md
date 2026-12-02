# LaporKampus (P6: Networking REST API dengan Ktor)

Lanjutan LaporKampus dari P5. Daftar dan detail laporan sekarang diambil dari server lewat **Ktor**, dengan tiga keadaan layar: **memuat, berhasil, gagal** (tombol Coba lagi).

## API yang dipakai

- Server: **JSONPlaceholder** (`https://jsonplaceholder.typicode.com`), API latihan gratis tanpa kunci.
- Endpoint: `GET /todos?_limit=20`, `GET /todos/{id}`, `POST /todos`.
- `/todos` dipetakan menjadi laporan: `title` menjadi judul, `completed` menjadi status Selesai, `userId` menjadi lokasi ("Gedung A" dan seterusnya).
- JSONPlaceholder menjawab POST dengan 201 tetapi **tidak menyimpan** datanya. Karena itu `SumberLaporanJaringan` mengingat laporan yang baru dikirim dan menampilkannya di daftar (id mulai 1000).
- Alamat disimpan di satu konstanta: `BASE_URL` di `data/LaporanApi.kt`.

## Arsitektur

```
shared/src/commonMain/kotlin/com/akhdan/laporkampus/
├── App.kt                  NavHost + menu bawah, satu baris untuk memilih sumber data
├── data/
│   ├── Jaringan.kt         buatClient(): ContentNegotiation, HttpTimeout 10 dtk, expectSuccess
│   ├── LaporanApi.kt       GET semua, GET satu, POST kirim
│   ├── LaporanDto.kt       DTO @Serializable + keLaporan()
│   ├── Pesan.kt            exception -> kalimat untuk pengguna
│   ├── Sumber.kt           interface Sumber<T>
│   ├── SumberLaporanJaringan.kt / SumberLaporanPalsu.kt
│   └── Laporan.kt          Laporan + sealed class StatusLaporan
├── ui/                     DaftarUiState (sealed interface), ViewModel + layar
├── nav/                    Rute (bertipe), Tab, pindahTab, ModeSumber
└── latihan/Handson.kt      Hands-on P6 (jsonplaceholder /users)
```

Engine Ktor: OkHttp (Android), Darwin (iOS). Izin `INTERNET` ada di `androidApp/src/main/AndroidManifest.xml`.

## Tangkapan layar

| Berhasil | Detail | Memuat |
|---|---|---|
| <img src="docs/screenshots/1-berhasil.png" width="220"> | <img src="docs/screenshots/2-detail.png" width="220"> | <img src="docs/screenshots/3-memuat.png" width="220"> |

| Gagal: tidak ada internet | Gagal: server 500 | Detail 404 | Kirim gagal |
|---|---|---|---|
| <img src="docs/screenshots/4-gagal-offline.png" width="200"> | <img src="docs/screenshots/5-gagal-500.png" width="200"> | <img src="docs/screenshots/6-detail-404.png" width="200"> | <img src="docs/screenshots/7-form-gagal.png" width="200"> |

## Menguji keadaan layar

Tab **Profil** punya pilihan sumber data: server sungguhan, sumber palsu, alamat salah (simulasi internet mati), server 500, server lambat 5 detik, dan server 10 detik (memicu timeout). Ada juga tombol detail id 99999 (404) dan tombol buka form.

## Menjalankan

```
./gradlew :androidApp:installDebug
```
