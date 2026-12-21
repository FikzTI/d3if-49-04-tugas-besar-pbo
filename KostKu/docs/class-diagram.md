# Class Diagram KostKu (diperbarui)

Diagram ditulis dalam Mermaid (tampil otomatis di GitHub atau VS Code dengan ekstensi Mermaid).

Perubahan dari gambar sebelumnya:
- `Pembayaran` menambah atribut `terminKe` dan `jumlahBulanDibayar` (aturan termin 1 bulan = 1 termin, 12 bulan = 2 termin x 6 bulan).
- `Kamar` menambah `daftarFasilitas` (hasil relasi tabel `kamar_fasilitas`) dan implement `Comparable<Kamar>`.
- `Penyewa` dan `PemilikKost` meng-override `tampilkanDashboard()` (polymorphism).
- `SewaTanggalComparator` ditambahkan sebagai Comparator untuk `Sewa`.
- Fitur komplain tidak ada.

```mermaid
classDiagram
    class User {
        <<abstract>>
        -String idUser
        -String nama
        -String email
        -String password
        -String noHp
        -String roleUser
        -String fotoUser
        +login(email, password) boolean
        +logout()
        +ubahProfil(nama, email, noHp, fotoUser)
        +tampilkanDashboard()* void
    }
    class PemilikKost {
        +tampilkanDashboard()
        +kelolaKamar()
        +kelolaFasilitas()
        +kelolaPenyewa()
        +kelolaSewa()
        +verifikasiPembayaran()
        +lihatLaporanKeuangan()
    }
    class Penyewa {
        +tampilkanDashboard()
        +cariKamar()
        +ajukanSewa()
        +lihatStatusSewa()
        +lakukanPembayaran()
    }
    class Kamar {
        -String idKamar
        -String nomorKamar
        -BigDecimal hargaPerBulan
        -String deskripsi
        -String statusKamar
        -String statusSewa
        -String idUserPemilik
        -List~Fasilitas~ daftarFasilitas
        +compareTo(Kamar) int
        +tambahKamar()
        +ubahKamar()
        +hapusKamar()
        +lihatKamar()
    }
    class Fasilitas {
        -String idFasilitas
        -String namaFasilitas
        -String keterangan
        +tambahFasilitas()
        +ubahFasilitas()
        +hapusFasilitas()
        +lihatFasilitas()
    }
    class Sewa {
        -String idSewa
        -String idUserPenyewa
        -String idKamar
        -LocalDate tanggalSewa
        -int durasiSewa
        +ajukanSewa()
        +ubahSewa()
        +batalkanSewa()
    }
    class TransaksiKeuangan {
        <<interface>>
        +hitungNominal(hargaPerBulan, jumlahBulan) BigDecimal
        +validasiNominal(nominalDibayar, nominalTagihan) boolean
    }
    class Pembayaran {
        <<abstract>>
        -String idBayar
        -String idSewa
        -int terminKe
        -int jumlahBulanDibayar
        -BigDecimal nominal
        -LocalDate tanggalJatuhTempo
        -String statusVerifikasi
        -LocalDateTime tanggalBayar
        -String buktiBayar
        -String keterangan
        +uploadBukti()
        +verifikasiPembayaran()
        +hitungNominal()
    }
    class PembayaranBulanan {
        +hitungNominal()
    }
    class PembayaranTahunan {
        +hitungNominal()
    }
    class SewaTanggalComparator {
        <<Comparator~Sewa~>>
        +compare(Sewa, Sewa) int
    }

    User <|-- PemilikKost
    User <|-- Penyewa
    TransaksiKeuangan <|.. Pembayaran
    Pembayaran <|-- PembayaranBulanan
    Pembayaran <|-- PembayaranTahunan
    PemilikKost "1" --> "0..*" Kamar : mengelola
    PemilikKost "1" --> "0..*" Fasilitas : mengelola
    PemilikKost "1" --> "0..*" Penyewa : mengelola
    PemilikKost "1" --> "0..*" Sewa : mengelola
    PemilikKost "1" --> "0..*" Pembayaran : memverifikasi
    Penyewa "1" --> "0..*" Sewa : mengajukan
    Kamar "0..*" -- "0..*" Fasilitas : memiliki
    Kamar "1" --> "0..*" Sewa : disewa
    Sewa "1" --> "1..2" Pembayaran : memiliki
    SewaTanggalComparator ..> Sewa : membandingkan
```
