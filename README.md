# MiMood — Aplikasi _Mood Tracker_ dan Jurnal Harian

<p align="center">
  <strong>A Little Space for Every Feeling ♡</strong>
</p>

## Tentang MiMood

**MiMood** merupakan aplikasi berbasis Android yang dikembangkan untuk membantu pengguna mencatat, mengelola, dan memahami suasana hati dalam kehidupan sehari-hari.

Melalui aplikasi ini, pengguna dapat memilih suasana hati yang sedang dirasakan, menuliskan catatan pribadi, serta mencatat aktivitas yang berkaitan dengan perasaan tersebut. Seluruh catatan mood disimpan secara lokal sehingga pengguna dapat melihat kembali riwayat pencatatan kapan saja.

MiMood menghadirkan pengalaman pencatatan yang sederhana melalui konsep **Mood Jar**, kalender riwayat, koleksi ekspresi, dan halaman statistik. Fitur-fitur tersebut membantu pengguna melakukan refleksi diri serta mengenali perubahan suasana hati dari waktu ke waktu.

Nama **MiMood** berasal dari gabungan kata *My* dan *Mood*, yang menggambarkan ruang pribadi bagi pengguna untuk mengekspresikan dan mendokumentasikan perasaannya.

## Fitur Aplikasi

### 1. Pencatatan Suasana Hati dan Jurnal
- Mencatat suasana hati melalui lima kategori mood:
  - Kesal
  - Murung
  - Biasa
  - Tenang
  - Ceria
- Menambahkan catatan atau jurnal harian.
- Memilih atau menambahkan aktivitas yang berkaitan dengan suasana hati.
- Menyimpan catatan mood secara lokal.

### 2. Beranda dan Mood Jar
- Menampilkan ringkasan catatan suasana hati.
- Menampilkan visualisasi catatan melalui konsep Mood Jar.
- Menyediakan akses langsung untuk membuat jurnal baru.

### 3. Koleksi Ekspresi
- Melihat kumpulan catatan suasana hati yang telah dibuat.
- Melihat kembali catatan berdasarkan kategori ekspresi.

### 4. Kalender Riwayat
- Menampilkan riwayat pencatatan mood dalam kalender bulanan.
- Berpindah dari satu bulan ke bulan lainnya.
- Memilih tanggal tertentu untuk melihat catatan yang tersimpan.

### 5. Detail Catatan dan CRUD
- Melihat informasi lengkap dari catatan mood.
- Menambahkan catatan baru.
- Mengubah catatan yang telah tersimpan.
- Menghapus catatan melalui dialog konfirmasi.

### 6. Statistik Suasana Hati
- Menampilkan tren suasana hati dalam periode tertentu.
- Menampilkan ringkasan dan rata-rata skor mood.
- Melihat distribusi kategori suasana hati.
- Memantau streak pencatatan mood.

### 7. Profil dan Preferensi Pengguna
- Melihat informasi profil pengguna.
- Menampilkan jumlah catatan suasana hati.
- Melihat streak pencatatan.
- Mengubah tampilan aplikasi ke mode gelap.
- Mengelola daftar waktu pengingat melalui antarmuka.
- Mengakses fitur keluar dari aplikasi.

## Tampilan Aplikasi

Screenshot aplikasi akan ditambahkan pada bagian ini.

| Halaman Masuk | Beranda |
|---|---|
| <img width="1080" height="2400" alt="1  Login Screen" src="https://github.com/user-attachments/assets/91ea0635-b55a-48d1-a531-5641cc7d6541" /> | <img width="1080" height="2400" alt="2  Home Jar Screen" src="https://github.com/user-attachments/assets/cd0680ec-b81b-4d7b-8de3-7b456de3f76a" /> |

| Tulis Jurnal | Koleksi Ekspresi |
|---|---|
| <img width="1080" height="2400" alt="3  Write Journal Screen" src="https://github.com/user-attachments/assets/bbcb66fa-5d70-40e3-a773-6398cf4dca33" /> | <img width="1080" height="2400" alt="5  Expression Collection Screen" src="https://github.com/user-attachments/assets/bb47e4f7-1edd-4eb5-9ecf-db9fb607b719" /> |

| Kalender | Statistik |
|---|---|
| <img width="1080" height="2400" alt="6  Calendar History Screen" src="https://github.com/user-attachments/assets/477406ee-bd6c-43f3-bb89-6c51dc4c442f" /> | <img width="1080" height="2400" alt="8  Statistics Screen" src="https://github.com/user-attachments/assets/6eb8d015-42ff-4d79-818b-b7aaab3fa3cf" /> |

| Detail Catatan | Profil |
|---|---|
| <img width="1080" height="2400" alt="7  Detail Note Screen" src="https://github.com/user-attachments/assets/6078b924-0e0e-4eb9-a831-9b3f9151ce0e" /> | <img width="1080" height="2400" alt="9  Profile Screen" src="https://github.com/user-attachments/assets/e93bde8b-1f0b-4988-a18f-b832147e5714" /> |

## Teknologi yang Digunakan

MiMood dikembangkan menggunakan beberapa teknologi berikut:

| Teknologi | Kegunaan |
|---|---|
| Kotlin | Bahasa pemrograman utama aplikasi. |
| Android Studio | Lingkungan pengembangan aplikasi Android. |
| Jetpack Compose | Membangun antarmuka aplikasi. |
| Material 3 | Menyediakan komponen dan sistem desain antarmuka. |
| Navigation Compose | Mengatur navigasi antarhalaman. |
| ViewModel | Mengelola state dan data aplikasi. |
| Room Database | Menyimpan dan mengelola data jurnal secara lokal. |
| Kotlin Coroutines | Menjalankan proses asynchronous. |
| Kotlin Flow | Mengamati perubahan data dari database. |
| Gradle | Mengelola proses build dan dependensi project. |

## Arsitektur Aplikasi

MiMood menggunakan pemisahan komponen untuk membedakan bagian antarmuka dengan proses pengelolaan data.

Alur pengelolaan data aplikasi:

```text
User Interface (Jetpack Compose)
              |
              v
       MimoodViewModel
              |
              v
        MoodRepository
              |
              v
           MoodDao
              |
              v
       MimoodDatabase
              |
              v
          MoodEntry
```

### Komponen Utama

| Komponen | Fungsi |
|---|---|
| MainActivity | Titik awal aplikasi yang menyiapkan database, repository, ViewModel, dan antarmuka utama. |
| MimoodApp | Mengatur tampilan utama serta navigasi antarhalaman. |
| MimoodViewModel | Mengelola state aplikasi dan operasi pencatatan mood. |
| MoodRepository | Menjadi perantara antara ViewModel dan DAO. |
| MoodDao | Menyediakan query untuk mengakses data mood. |
| MoodEntry | Merepresentasikan satu catatan jurnal suasana hati. |
| MimoodDatabase | Mengelola database lokal menggunakan Room. |

## Struktur Project

Source code utama MiMood disusun ke dalam beberapa file dengan tanggung jawab yang berbeda.

```text
MiMoodMoodJournal/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/mimood_moodjournal
│   │       │       ├── MainActivity.kt
│   │       │       │
│   │       │       ├── data/
│   │       │       │   ├── MoodEntry.kt
│   │       │       │   ├── MoodDao.kt
│   │       │       │   ├── MoodRepository.kt
│   │       │       │   ├── MimoodViewModel.kt
│   │       │       │   └── MimoodDatabase.kt
│   │       │       │
│   │       │       └── ui/
│   │       │           ├── MimoodApp.kt
│   │       │           └── theme/
│   │       │               ├── Color.kt
│   │       │               ├── Theme.kt
│   │       │               └── Type.kt
│   │       ├── res/
│   │       ├── keepRules/
│   │       └── AndroidManifest.xml
│   │
│   └── build/
│   └── .gitignore
│   └── build.gradle.kts
│
├── .gradle/
├── .idea/
├── .kotlin/
├── gradle/
├── .gitignore
├── build.gradle.kts
├── gradle
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## Database

MiMood menggunakan **Room Database** untuk menyimpan catatan suasana hati secara lokal pada perangkat.

### MoodEntry

MoodEntry merupakan entitas utama yang merepresentasikan satu catatan jurnal suasana hati.

| Atribut | Keterangan |
|---|---|
| id | Identitas unik setiap catatan. |
| mood | Kategori suasana hati yang dipilih. |
| note | Catatan atau jurnal pribadi pengguna. |
| activity | Aktivitas yang berkaitan dengan suasana hati. |
| dateMillis | Tanggal dan waktu pencatatan dalam format milidetik. |
| createdAt | Waktu ketika catatan dibuat. |

### Operasi CRUD

Pengelolaan data pada aplikasi menerapkan empat operasi utama:

| Operasi | Keterangan |
|---|---|
| Create | Menambahkan catatan suasana hati baru. |
| Read | Mengambil dan menampilkan catatan yang tersimpan. |
| Update | Mengubah informasi catatan yang sudah dibuat. |
| Delete | Menghapus catatan suasana hati yang dipilih. |

Seluruh operasi tersebut dikelola melalui ViewModel, Repository, dan DAO sebelum data disimpan atau diambil dari Room Database.

## Cara Menjalankan Aplikasi

### Persyaratan

Sebelum menjalankan project, pastikan perangkat telah memiliki:

- Android Studio.
- Android SDK yang sesuai dengan konfigurasi project.
- JDK sesuai kebutuhan Gradle project.
- Git (opsional, untuk mengunduh repository).

### Instalasi

**1. Clone Repository**

```bash
git clone https://github.com/dearaputtri/MiMood-MoodJournal
```

**2. Buka Project**

- Jalankan Android Studio.
- Pilih menu **Open**.
- Pilih folder project MiMood.
- Tunggu hingga proses Gradle Sync selesai.

**3. Jalankan Aplikasi**

- Jalankan Android Emulator melalui Device Manager atau hubungkan perangkat Android dengan USB Debugging aktif.
- Pilih konfigurasi `app`.
- Klik tombol **Run**.

Android Studio akan membangun dan memasang aplikasi pada emulator atau perangkat yang dipilih.

## Membuat File APK

Untuk menghasilkan file APK aplikasi MiMood:

1. Buka project melalui Android Studio.
2. Pilih menu **Build**.
3. Pilih **Build Bundle(s) / APK(s)**.
4. Klik **Build APK(s)**.
5. Tunggu hingga proses build selesai.

File APK hasil build debug dapat ditemukan pada direktori:

```text
app/build/outputs/apk/debug/app-debug.apk
```

File APK tersebut dapat digunakan untuk memasang aplikasi pada perangkat Android atau emulator yang kompatibel.

## Catatan Implementasi

- Data jurnal suasana hati disimpan secara lokal menggunakan Room Database.
- Halaman masuk saat ini menggunakan pengelolaan state lokal dan belum terhubung dengan layanan autentikasi server.
- Informasi profil digunakan untuk kebutuhan tampilan aplikasi.
- Pengaturan tema dan waktu pengingat masih dikelola melalui antarmuka aplikasi.
- Pengaturan waktu pengingat belum terhubung dengan penjadwalan notifikasi Android.
- Operasi database jurnal lokal tidak memerlukan koneksi internet.

## Dokumentasi Project

Dokumentasi tambahan pengembangan MiMood meliputi:

- Laporan akhir project dalam format PDF.
- Use Case Diagram.
- Activity Diagram.
- Class Diagram.
- Entity Relationship Diagram (ERD).
- Screenshot aplikasi.
- Video demonstrasi aplikasi.

Dokumentasi tersebut disusun sebagai bagian dari pengumpulan tugas akhir Mata Kuliah Pemrograman Perangkat Bergerak.

## Kontributor

| Nama | Peran |
|---|---|
| Nabila Ainiya Rahman | Developer |
| Deara Briliana Putri | Developer |

## Informasi Mata Kuliah

**Mata Kuliah:** Pemrograman Perangkat Bergerak (M)  
**Nama Project:** MiMood — Mood Tracker & Journal  
**Institusi:** Institut Teknologi Sepuluh Nopember (ITS)

---

<p align="center">
  <strong>MiMood — A Little Space for Every Feeling.</strong>
</p>
