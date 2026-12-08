# KostKu — Sistem Informasi Manajemen Kost

KostKu adalah aplikasi desktop berbasis Java yang dikembangkan untuk membantu proses pengelolaan kost, mulai dari pengelolaan kamar, fasilitas, penyewaan, hingga pembayaran.

Proyek ini dibuat sebagai tugas besar mata kuliah Pemrograman Berorientasi Objek (PBO).

**Status Proyek:** Dalam Pengembangan

## 1. Tujuan Proyek

KostKu bertujuan mempermudah pemilik kost dalam mengelola properti dan transaksi penyewaan, sekaligus membantu penyewa mendapatkan informasi kamar kost dan melakukan proses penyewaan dengan lebih terorganisasi.

## 2. Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java (JDK 27) | Bahasa pemrograman utama |
| Java Swing | Pembuatan antarmuka desktop |
| MySQL | Sistem manajemen basis data |
| JDBC | Menghubungkan aplikasi dengan database |
| Visual Studio Code | IDE untuk pengembangan |
| Git dan GitHub | Version control dan kolaborasi tim |

Proyek dibuat menggunakan Java Project tanpa Maven atau Gradle.

## 3. Pengguna Sistem

KostKu memiliki dua jenis pengguna:

- **Pemilik Kost:** Mengelola kamar, fasilitas, informasi penyewa, transaksi sewa, dan verifikasi pembayaran.
- **Penyewa:** Melihat informasi kamar dan fasilitas, mengajukan penyewaan, serta mengirimkan bukti pembayaran.

## 4. Rencana Fitur

Fitur yang direncanakan dalam aplikasi KostKu meliputi:

1. Registrasi dan login pengguna.
2. Pengelolaan data kamar kost.
3. Pengelolaan fasilitas kamar.
4. Pencarian dan informasi kamar kost.
5. Pengajuan dan pengelolaan penyewaan.
6. Pengelolaan pembayaran dan unggah bukti pembayaran.
7. Verifikasi pembayaran oleh pemilik kost.

Catatan: Fitur-fitur tersebut merupakan ruang lingkup pengembangan dan belum seluruhnya tersedia.

## 5. Rancangan Database

Database KostKu dirancang menggunakan enam tabel utama:

| No. | Nama Tabel | Keterangan |
|---|---|---|
| 1 | USER | Menyimpan data pengguna |
| 2 | KAMAR | Menyimpan informasi kamar |
| 3 | FASILITAS | Menyimpan data fasilitas |
| 4 | KAMAR_FASILITAS | Menghubungkan kamar dengan fasilitas |
| 5 | SEWA | Menyimpan transaksi penyewaan |
| 6 | PEMBAYARAN | Menyimpan informasi pembayaran |

## 6. Struktur Folder

```text
KostKu/
├── .vscode/
│   └── settings.json
├── database/
├── lib/
├── src/
│   └── id/
│       └── ac/
│           └── telkom/
│               └── kostku/
│                   ├── config/
│                   ├── controller/
│                   ├── dao/
│                   ├── interfaces/
│                   ├── model/
│                   ├── service/
│                   ├── util/
│                   ├── view/
│                   └── App.java
├── .gitignore
└── README.md
```

### Penjelasan Package

| Package | Fungsi |
|---|---|
| config | Konfigurasi aplikasi dan koneksi database |
| controller | Mengatur proses dan alur aplikasi |
| dao | Mengelola operasi akses database |
| interfaces | Menyimpan interface yang digunakan dalam aplikasi |
| model | Menyimpan class model dan representasi data |
| service | Menangani logika bisnis aplikasi |
| util | Menyimpan class pendukung dan fungsi utilitas |
| view | Menyimpan tampilan antarmuka Java Swing |

Folder `bin` digunakan untuk menyimpan hasil kompilasi Java dan tidak dimasukkan ke repository Git.

## 7. Persiapan Pengembangan

Sebelum menjalankan proyek, pastikan perangkat telah memiliki:

- JDK 27.
- Visual Studio Code.
- Extension Pack for Java.
- MySQL Server.
- MySQL JDBC Driver.

### Langkah Menjalankan Proyek

1. Clone repository KostKu dari GitHub.
2. Buka folder `KostKu` menggunakan Visual Studio Code.
3. Pastikan konfigurasi Java sudah terbaca oleh VS Code.
4. Letakkan file MySQL JDBC Driver berekstensi `.jar` ke dalam folder `lib`.
5. Sesuaikan konfigurasi koneksi database setelah file konfigurasi tersedia.
6. Jalankan class `App.java` melalui VS Code.

## 8. Kolaborasi Tim

Pengembangan dilakukan secara kolaboratif menggunakan Git dan GitHub.

Setiap anggota mengerjakan tugas pada branch masing-masing. Setelah pekerjaan selesai dan diperiksa, perubahan dapat digabungkan ke branch `main`.

Branch utama:

```text
main
```

Contoh branch pengembangan:

```text
feat/fikrii-sewa-pembayaran
feat/silvi-database-model
feat/radika-auth-dashboard
```

**Aturan kolaborasi:**
- Jangan mengerjakan fitur langsung di branch `main`.
- Gunakan branch masing-masing untuk pengembangan.
- Lakukan commit secara teratur dengan pesan yang jelas.
- Lakukan pengujian sebelum menggabungkan perubahan.
- Jangan memasukkan file hasil kompilasi `.class` atau folder `bin` ke repository.

## 9. Tim Pengembang

Proyek KostKu dikembangkan oleh:

- Silvi Nurfazri
- Fikrii Abdillah Khoiristi
- Radika Putra Sinampe

---

**KostKu — Simplifying Boarding House Management.**
