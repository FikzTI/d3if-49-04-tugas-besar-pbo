# KostKu — Sistem Manajemen Kost (Console/CLI)

KostKu adalah aplikasi berbasis terminal (**Java Console/CLI**) dengan penyimpanan basis data relasional **MySQL** melalui **JDBC** untuk mendukung pengelolaan satu properti rumah kost. Proyek ini disusun sesuai dokumen **SRS KostKu v1.2** untuk mata kuliah **Pemrograman Berorientasi Objek (PBO)**.

## 1. Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java (JDK 21+) | Bahasa pemrograman utama (OOP dasar yang rapi dan mudah dipahami) |
| Java Console / CLI | Antarmuka menu teks dan tabel terminal |
| MySQL (8.x) | Sistem manajemen basis data relasional (6 tabel utama) |
| JDBC (`mysql-connector-j`) | Menghubungkan aplikasi Java dengan MySQL |

Proyek dibuat menggunakan Java Project tanpa Maven atau Gradle.

## 2. Penerapan Konsep PBO (SRS 8.4)

1. **Encapsulation**: Seluruh atribut model dibuat `private` dengan validasi di getter/setter.
2. **Abstract Class**: `User` dan `Pembayaran` adalah kelas abstrak yang tidak diinstansiasi langsung.
3. **Inheritance**: `Penyewa` dan `PemilikKost` mewarisi `User`; `PembayaranBulanan` dan `PembayaranTahunan` mewarisi `Pembayaran`.
4. **Polymorphism**: Method `tampilkanDashboard()` dioverride oleh `Penyewa` dan `PemilikKost`.
5. **Interface**: `TransaksiKeuangan` diimplementasikan oleh `Pembayaran`.
6. **Comparable**: `Kamar implements Comparable<Kamar>` untuk mengurutkan kamar berdasarkan harga (`Collections.sort`).
7. **Comparator**: `SewaTanggalComparator implements Comparator<Sewa>` untuk mengurutkan riwayat sewa berdasarkan tanggal.

## 3. Aturan Bisnis Utama (SRS v1.2)

- **6 Tabel Utama**: `USER`, `KAMAR`, `FASILITAS`, `KAMAR_FASILITAS`, `SEWA`, `PEMBAYARAN` (fitur komplain dihapus).
- **Pembayaran per Termin**:
  - Kontrak **1 bulan**: 1 termin lunas (1 bulan).
  - Kontrak **12 bulan**: 2 termin masing-masing 6 bulan (`terminKe` 1 dan 2, dilindungi constraint `UNIQUE (idSewa, terminKe)`).
  - Nominal wajib sama persis dengan tagihan termin (`hargaPerBulan * jumlahBulanDibayar`).
- **Verifikasi & Status**:
  - Status termin: `BELUM_DIBAYAR` -> `PENDING` -> `VALID` atau `DITOLAK` (bisa unggah ulang bukti jika ditolak).
  - Saat termin 1 `VALID`, `KAMAR.statusKamar` menjadi `TERISI` dan `KAMAR.statusSewa` menjadi `AKTIF`.
- **Laporan Keuangan**: Hanya menjumlahkan pembayaran berstatus `VALID`.

## 4. Cara Menjalankan Aplikasi

1. Jalankan MySQL Server (misalnya melalui Laragon atau XAMPP).
2. Import schema dan data contoh:
   - `database/schema.sql`
   - `database/seed.sql`
3. Pastikan file `mysql-connector-j-*.jar` ada di folder `lib/`.
4. Jalankan `run.bat` atau jalankan lewat terminal:
   ```cmd
   javac -encoding UTF-8 -cp "lib/*" -d bin <daftar file .java>
   java -cp "bin;lib/*" id.ac.telkom.kostku.App
   ```
5. Akun demo dari `seed.sql`:
   - **Pemilik Kost**: `silvi@kostku.id` / `pemilik123`
   - **Penyewa 1**: `fikrii@kostku.id` / `penyewa123`
   - **Penyewa 2**: `radika@kostku.id` / `penyewa123`

---

**KostKu — Kelompok KostKu (Silvi Nurfazri, Fikrii Abdillah Khoiristi, Radika Putra Sinampe)**
