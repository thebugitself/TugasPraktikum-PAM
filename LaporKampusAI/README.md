# LaporKampus (P9: Integrasi AI dengan Gemini)

Lanjutan LaporKampus dari P8. Tab **Asisten** sekarang memanggil **Gemini**: dari deskripsi bebas, AI menyarankan **kategori, gedung, dan urgensi**. Hasilnya tampil sebagai *Saran AI* yang bisa dipakai, diubah, atau diabaikan. Laporan hanya terkirim saat pelapor sendiri menekan Kirim.

- Model: `gemini-3.5-flash-lite` (Stable, pengganti resmi `gemini-2.5-flash` menurut ai.google.dev/gemini-api/docs/models)
- Endpoint: `POST https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent`
- Keluaran JSON terstruktur lewat `responseMimeType` + `responseSchema` (enum untuk kategori, gedung, urgensi)

## Kunci API (tidak masuk repository)

```
# local.properties  (sudah ada di .gitignore)
GEMINI_API_KEY=isi-kunci-dari-aistudio.google.com/apikey
```

| Di mana | Cara membaca |
|---|---|
| Android | `BuildConfig.GEMINI_API_KEY` (dibuat dari `local.properties` saat build) |
| Desktop | `System.getenv("GEMINI_API_KEY")` |

Kalau kunci kosong, aplikasi otomatis memakai `AsistenPalsu` (mode demo, berlabel jelas "bukan Gemini"). Pesan error yang memuat `?key=...` disensor (`key=***`) sebelum masuk log. Catatan: kunci di `BuildConfig` masih bisa dibongkar dari APK, jadi untuk rilis sungguhan pakai server perantara.

## Prompt (versi 3)

Empat bagian: peran, konteks, format, contoh. Deskripsi pelapor selalu di akhir.

```kotlin
fun susunPrompt(deskripsi: String) = buildString {
    // peran
    appendLine("Kamu membantu admin fasilitas kampus ITERA.")
    // konteks
    appendLine("Gedung: " + GEDUNG.joinToString())
    appendLine("Kategori: " + KATEGORI.joinToString())
    appendLine("Urgensi Tinggi bila membahayakan orang (licin, korsleting, gosong, runtuh).")
    appendLine("Urgensi Sedang bila fasilitas yang dipakai belajar tidak bisa dipakai (proyektor mati, kursi patah, kran bocor).")
    appendLine("Urgensi Rendah bila hanya mengganggu kenyamanan (lampu berkedip, AC kurang dingin, meja goyang).")
    appendLine("Air yang masuk dari atap atau plafon termasuk Bangunan.")
    appendLine("Proyektor, layar, dan perangkat kelas lain termasuk Elektronik kelas.")
    appendLine("Bila gedung tidak disebut, isi gedung dengan Tidak disebut.")
    // format
    appendLine("Jawab hanya dengan JSON sesuai skema.")
    // contoh
    appendLine("Contoh: lampu R305 GKU 2 kedip berarti")
    appendLine("kategori Listrik, gedung GKU 2, urgensi Rendah.")
    append("Deskripsi pelapor: $deskripsi")
}
```

Daftar `KATEGORI`, `GEDUNG`, `URGENSI` ditulis satu kali di `ai/Pilihan.kt` dan dipakai di form, prompt, dan skema.

## Skema keluaran

```kotlin
val SKEMA_SARAN = Skema("OBJECT",
    properties = mapOf(
        "kategori" to Skema("STRING", enum = KATEGORI),
        "gedung"   to Skema("STRING", enum = GEDUNG),
        "urgensi"  to Skema("STRING", enum = URGENSI),
        "alasan"   to Skema("STRING")),
    required = listOf("kategori", "gedung", "urgensi"))
```

Jawaban dibaca dua kali: badan HTTP menjadi `GeminiResponse`, lalu teks di dalamnya menjadi `SaranLaporan(kategori, gedung, urgensi, alasan)`.

## Arsitektur

```
ui/AsistenViewModel  --(interface)-->  AsistenLaporan  <-- AsistenPalsu   (demo / cadangan / tes)
                                                       <-- AsistenGemini  (Ktor + kunci dari constructor)
```

`AsistenGemini` memakai `try/catch` dan melempar ulang `CancellationException` (bukan `runCatching`). Semua error menjadi `Result.failure`; layar menampilkan pesan umum, detail ke log. HTTP 429 punya pesan khusus ("Kuota AI sedang habis"). Keadaan layar: `Kosong`, `Memuat`, `Saran`, `Gagal`. Saat AI gagal, form tetap bisa diisi.

## Tangkapan layar

| Memuat | Saran dari Gemini | Form setelah Pakai | Evaluasi 10 kasus |
|---|---|---|---|
| <img src="docs/screenshots/1-memuat.png" width="190"> | <img src="docs/screenshots/2-saran-gemini.png" width="190"> | <img src="docs/screenshots/3-form-dari-saran.png" width="190"> | <img src="docs/screenshots/4-evaluasi-10-kasus.png" width="190"> |

## Sepuluh kasus uji

Kolom "benar" ditulis **sebelum** melihat jawaban AI. Ada kasus mudah, ambigu (4, 5), dan yang tidak menyebut gedung (4, 7, 10). Tombol **Jalankan 10 kasus uji** di tab Asisten menjalankannya lewat asisten yang aktif (di `ai/KasusUji.kt`).

| No | Deskripsi | Kategori | Gedung | Urgensi |
|---|---|---|---|---|
| 1 | AC di GKU 1 R201 netes ke meja, lantai licin | AC | GKU 1 | Tinggi |
| 2 | Lampu koridor Labtek 3 berkedip | Listrik | Labtek 3 | Rendah |
| 3 | Stopkontak R305 GKU 2 gosong | Listrik | GKU 2 | Tinggi |
| 4 | Air hujan masuk lewat plafon | Bangunan | Tidak disebut | Sedang |
| 5 | Proyektor tidak menyala di Labtek 1 | Elektronik kelas | Labtek 1 | Sedang |
| 6 | Kursi patah di lantai 2 Perpustakaan | Perabot | Perpustakaan | Sedang |
| 7 | Keran wastafel bocor | Air | Tidak disebut | Sedang |
| 8 | Pintu R305 GKU 2 macet | Bangunan | GKU 2 | Rendah |
| 9 | AC tidak dingin di Labtek 3 | AC | Labtek 3 | Rendah |
| 10 | Meja dosen goyang | Perabot | Tidak disebut | Rendah |

### Akurasi per versi prompt (Gemini sungguhan, di HP)

| Prompt | Run | Kategori | Gedung | Urgensi | Kasus yang salah |
|---|---|---|---|---|---|
| v1 (persis modul) | 1 | 10/10 | 10/10 | 7/10 | 5, 6, 7 (AI: Rendah, benar Sedang) |
| v2 (+aturan atap, proyektor, "Tidak disebut") | 1 | 10/10 | 10/10 | 6/10 | 1, 5, 6, 7 |
| v3 (+definisi tiga tingkat urgensi) | 1 | 10/10 | 10/10 | 8/10 | 4 (AI Tinggi), 8 (AI Sedang) |
| v3 | 2 | 9/10 | 9/10 | 8/10 | 8; kasus 3 panggilan gagal |
| v3 | 3 | 10/10 | 10/10 | 9/10 | 8 (AI Sedang, benar Rendah) |

Pelajaran:
- **Kategori dan gedung stabil 100%** karena `enum` di skema membatasi pilihan. Yang sulit adalah **urgensi**, karena batasnya subjektif.
- **Jawaban tidak deterministik**: kasus 1 benar di v1 tetapi salah di v2 dengan prompt yang hampir sama. Satu kali jalan tidak cukup, jalankan beberapa kali.
- v2 tidak memperbaiki apa pun (tambahan aturan atap/proyektor tidak menyentuh masalah sebenarnya). v3, yang mendefinisikan Rendah/Sedang/Tinggi dengan contoh, menaikkan urgensi dari 60-70% ke 80-90%.
- Kasus 8 (pintu macet) konsisten dianggap Sedang oleh AI. Mungkin kunci jawaban kita yang terlalu santai, bukan AI-nya.
- **Batasan:** prompt v3 disetel dengan melihat kesepuluh kasus ini, jadi angka v3 cenderung terlalu optimis. Untuk klaim yang jujur, pakai kasus baru yang tidak pernah dipakai untuk menyetel prompt.
- Satu panggilan gagal di v3 run 2; penyebabnya belum tercatat saat itu (log kegagalan evaluasi baru ditambahkan sesudahnya).

## Batasan dan privasi

Teks deskripsi dikirim ke layanan Gemini. Layar Asisten memberi peringatan agar tidak menulis NIM, nomor HP, atau nama orang. Kuota gratis terbatas, jadi siapkan `AsistenPalsu` untuk demo.

## Menjalankan

```
./gradlew :androidApp:installDebug     # Android (butuh GEMINI_API_KEY di local.properties untuk Gemini)
./gradlew :desktopApp:run              # Desktop (GEMINI_API_KEY lewat variabel lingkungan)
./gradlew :shared:jvmTest              # tes prompt, bentuk permintaan JSON, sensor kunci, 10 kasus
```
