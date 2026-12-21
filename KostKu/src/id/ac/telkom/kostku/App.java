package id.ac.telkom.kostku;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import id.ac.telkom.kostku.config.DatabaseConnection;
import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.dao.FasilitasDAO;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.service.KamarService;
import id.ac.telkom.kostku.service.FasilitasService;

public class App {

    private static final Scanner input = new Scanner(System.in);

    private static KamarService kamarService;
    private static FasilitasService fasilitasService;

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            kamarService = new KamarService(
                    new KamarDAO(connection));

            fasilitasService = new FasilitasService(
                    new FasilitasDAO(connection));

            System.out.println("================================");
            System.out.println("       SISTEM KOSTKU");
            System.out.println("================================");
            System.out.println("Koneksi database berhasil!");

            boolean berjalan = true;

            while (berjalan) {

                tampilkanMenuUtama();

                System.out.print("Pilih menu: ");
                String pilihan = input.nextLine();

                try {
                    switch (pilihan) {

                        case "1":
                            menuKamar();
                            break;

                        case "2":
                            menuFasilitas();
                            break;

                        case "0":
                            berjalan = false;
                            System.out.println("Terima kasih!");
                            break;

                        default:
                            System.out.println("Pilihan tidak tersedia.");
                    }

                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());

                } catch (IllegalArgumentException e) {
                    System.out.println("Input tidak valid: " + e.getMessage());
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal terhubung ke database!");
            System.out.println(e.getMessage());
        }
    }

    private static void tampilkanMenuUtama() {

        System.out.println("\n================================");
        System.out.println("          MENU UTAMA");
        System.out.println("================================");
        System.out.println("1. Manajemen Kamar");
        System.out.println("2. Manajemen Fasilitas");
        System.out.println("0. Keluar");
        System.out.println("================================");
    }

    // =====================================
    // MENU KAMAR
    // =====================================

    private static void menuKamar() throws SQLException {

        boolean kembali = false;

        while (!kembali) {

            System.out.println("\n================================");
            System.out.println("       MANAJEMEN KAMAR");
            System.out.println("================================");
            System.out.println("1. Tambah Kamar");
            System.out.println("2. Tampilkan Kamar");
            System.out.println("3. Ubah Kamar");
            System.out.println("4. Hapus Kamar");
            System.out.println("0. Kembali");
            System.out.println("================================");

            System.out.print("Pilih menu: ");
            String pilihan = input.nextLine();

            switch (pilihan) {

                case "1":
                    tambahKamar();
                    break;

                case "2":
                    tampilkanKamar();
                    break;

                case "3":
                    ubahKamar();
                    break;

                case "4":
                    hapusKamar();
                    break;

                case "0":
                    kembali = true;
                    break;

                default:
                    System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private static void tambahKamar() throws SQLException {

        System.out.println("\n--- TAMBAH KAMAR ---");

        System.out.print("Nomor kamar: ");
        String nomor = input.nextLine();

        System.out.print("Harga per bulan: ");
        BigDecimal harga = new BigDecimal(input.nextLine());

        System.out.print("Deskripsi: ");
        String deskripsi = input.nextLine();

        System.out.print("Status kamar: ");
        String statusKamar = input.nextLine();

        System.out.print("Status sewa: ");
        String statusSewa = input.nextLine();

        System.out.print("ID pemilik: ");
        String idPemilik = input.nextLine();

        Kamar kamar = new Kamar(
                null,
                nomor,
                harga,
                deskripsi,
                statusKamar,
                statusSewa,
                idPemilik
        );

        if (kamarService.tambahKamar(kamar)) {
            System.out.println("Kamar berhasil ditambahkan!");
            System.out.println("ID kamar: " + kamar.getIdKamar());
        } else {
            System.out.println("Kamar gagal ditambahkan.");
        }
    }

    private static void tampilkanKamar() throws SQLException {

        System.out.println("\n--- DAFTAR KAMAR ---");

        List<Kamar> daftar = kamarService.cariSemuaKamar();

        if (daftar.isEmpty()) {
            System.out.println("Belum ada data kamar.");
            return;
        }

        for (Kamar kamar : daftar) {

            System.out.println("--------------------------------");
            System.out.println("ID Kamar       : " + kamar.getIdKamar());
            System.out.println("Nomor Kamar    : " + kamar.getNomorKamar());
            System.out.println("Harga          : Rp" + kamar.getHargaPerBulan());
            System.out.println("Deskripsi      : " + kamar.getDeskripsi());
            System.out.println("Status Kamar   : " + kamar.getStatusKamar());
            System.out.println("Status Sewa    : " + kamar.getStatusSewa());
            System.out.println("ID Pemilik     : " + kamar.getIdUserPemilik());
        }

        System.out.println("--------------------------------");
    }

    private static void ubahKamar() throws SQLException {

        System.out.println("\n--- UBAH KAMAR ---");

        System.out.print("Masukkan ID kamar: ");
        String id = input.nextLine();

        Kamar kamar = kamarService.cariKamarById(id);

        if (kamar == null) {
            System.out.println("Kamar tidak ditemukan.");
            return;
        }

        System.out.println("Data lama:");
        System.out.println("Nomor kamar: " + kamar.getNomorKamar());

        System.out.print("Nomor kamar baru: ");
        String nomor = input.nextLine();

        System.out.print("Harga baru: ");
        BigDecimal harga = new BigDecimal(input.nextLine());

        System.out.print("Deskripsi baru: ");
        String deskripsi = input.nextLine();

        System.out.print("Status kamar baru: ");
        String statusKamar = input.nextLine();

        System.out.print("Status sewa baru: ");
        String statusSewa = input.nextLine();

        System.out.print("ID pemilik baru: ");
        String idPemilik = input.nextLine();

        kamar.setNomorKamar(nomor);
        kamar.setHargaPerBulan(harga);
        kamar.setDeskripsi(deskripsi);
        kamar.setStatusKamar(statusKamar);
        kamar.setStatusSewa(statusSewa);
        kamar.setIdUserPemilik(idPemilik);

        if (kamarService.ubahKamar(kamar)) {
            System.out.println("Data kamar berhasil diubah!");
        } else {
            System.out.println("Data kamar gagal diubah.");
        }
    }

    private static void hapusKamar() throws SQLException {

        System.out.println("\n--- HAPUS KAMAR ---");

        System.out.print("Masukkan ID kamar: ");
        String id = input.nextLine();

        if (kamarService.hapusKamar(id)) {
            System.out.println("Kamar berhasil dihapus!");
        } else {
            System.out.println("Kamar tidak ditemukan.");
        }
    }

    // =====================================
    // MENU FASILITAS
    // =====================================

    private static void menuFasilitas() throws SQLException {

        boolean kembali = false;

        while (!kembali) {

            System.out.println("\n================================");
            System.out.println("     MANAJEMEN FASILITAS");
            System.out.println("================================");
            System.out.println("1. Tambah Fasilitas");
            System.out.println("2. Tampilkan Fasilitas");
            System.out.println("3. Ubah Fasilitas");
            System.out.println("4. Hapus Fasilitas");
            System.out.println("0. Kembali");
            System.out.println("================================");

            System.out.print("Pilih menu: ");
            String pilihan = input.nextLine();

            switch (pilihan) {

                case "1":
                    tambahFasilitas();
                    break;

                case "2":
                    tampilkanFasilitas();
                    break;

                case "3":
                    ubahFasilitas();
                    break;

                case "4":
                    hapusFasilitas();
                    break;

                case "0":
                    kembali = true;
                    break;

                default:
                    System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private static void tambahFasilitas() throws SQLException {

        System.out.println("\n--- TAMBAH FASILITAS ---");

        System.out.print("Nama fasilitas: ");
        String nama = input.nextLine();

        System.out.print("Keterangan: ");
        String keterangan = input.nextLine();

        Fasilitas fasilitas = new Fasilitas(
                null,
                nama,
                keterangan
        );

        if (fasilitasService.tambahFasilitas(fasilitas)) {
            System.out.println("Fasilitas berhasil ditambahkan!");
            System.out.println("ID fasilitas: " + fasilitas.getIdFasilitas());
        } else {
            System.out.println("Fasilitas gagal ditambahkan.");
        }
    }

    private static void tampilkanFasilitas() throws SQLException {

        System.out.println("\n--- DAFTAR FASILITAS ---");

        List<Fasilitas> daftar =
                fasilitasService.cariSemuaFasilitas();

        if (daftar.isEmpty()) {
            System.out.println("Belum ada data fasilitas.");
            return;
        }

        for (Fasilitas fasilitas : daftar) {

            System.out.println("--------------------------------");
            System.out.println("ID Fasilitas : " + fasilitas.getIdFasilitas());
            System.out.println("Nama         : " + fasilitas.getNamaFasilitas());
            System.out.println("Keterangan   : " + fasilitas.getKeterangan());
        }

        System.out.println("--------------------------------");
    }

    private static void ubahFasilitas() throws SQLException {

        System.out.println("\n--- UBAH FASILITAS ---");

        System.out.print("Masukkan ID fasilitas: ");
        String id = input.nextLine();

        Fasilitas fasilitas =
                fasilitasService.cariFasilitasById(id);

        if (fasilitas == null) {
            System.out.println("Fasilitas tidak ditemukan.");
            return;
        }

        System.out.println("Nama lama: " + fasilitas.getNamaFasilitas());

        System.out.print("Nama baru: ");
        String nama = input.nextLine();

        System.out.print("Keterangan baru: ");
        String keterangan = input.nextLine();

        fasilitas.setNamaFasilitas(nama);
        fasilitas.setKeterangan(keterangan);

        if (fasilitasService.ubahFasilitas(fasilitas)) {
            System.out.println("Fasilitas berhasil diubah!");
        } else {
            System.out.println("Fasilitas gagal diubah.");
        }
    }

    private static void hapusFasilitas() throws SQLException {

        System.out.println("\n--- HAPUS FASILITAS ---");

        System.out.print("Masukkan ID fasilitas: ");
        String id = input.nextLine();

        if (fasilitasService.hapusFasilitas(id)) {
            System.out.println("Fasilitas berhasil dihapus!");
        } else {
            System.out.println("Fasilitas tidak ditemukan.");
        }
    }
}