package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.FormatUtil;
import id.ac.telkom.kostku.util.InputUtil;
import java.math.BigDecimal;
import java.util.List;

public class KamarCLI {
    private final AppContext context;
    private final InputUtil input;
    private final User aktor;

    public KamarCLI(AppContext context, InputUtil input, User aktor) {
        this.context = context;
        this.input = input;
        this.aktor = aktor;
    }

    public void menuPenyewa() {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("DAFTAR KAMAR & FASILITAS KOSTKU");
            System.out.println("  1. Tampilkan Semua Kamar");
            System.out.println("  2. Tampilkan Kamar Tersedia Saja");
            System.out.println("  3. Tampilkan Kamar Urut Harga Termurah");
            System.out.println("  4. Lihat Detail Kamar & Fasilitas Lengkap");
            System.out.println("  0. Kembali");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-4]: ", 0, 4);
            try {
                if (pilih == 1) {
                    ConsoleUI.cetakSubJudul("Daftar Semua Kamar");
                    cetakTabelKamar(context.getKamarService().cariSemuaKamar(false));
                    input.tekanEnter();
                } else if (pilih == 2) {
                    ConsoleUI.cetakSubJudul("Daftar Kamar Tersedia");
                    cetakTabelKamar(context.getKamarService().cariKamarTersedia(false));
                    input.tekanEnter();
                } else if (pilih == 3) {
                    ConsoleUI.cetakSubJudul("Daftar Kamar Urut Harga Termurah");
                    cetakTabelKamar(context.getKamarService().cariSemuaKamar(true));
                    input.tekanEnter();
                } else if (pilih == 4) {
                    lihatDetailKamar();
                } else {
                    kembali = true;
                }
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
                input.tekanEnter();
            }
        }
    }

    public void menuPemilik() {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("MANAJEMEN KAMAR & FASILITAS KAMAR");
            try {
                cetakTabelKamar(context.getKamarService().cariSemuaKamar(false));
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
            }

            System.out.println();
            System.out.println("  1. Tambah Kamar Baru");
            System.out.println("  2. Ubah Data Kamar");
            System.out.println("  3. Hapus Kamar");
            System.out.println("  4. Kelola Fasilitas per Kamar");
            System.out.println("  5. Urutkan Kamar Berdasarkan Harga");
            System.out.println("  6. Lihat Detail Kamar");
            System.out.println("  0. Kembali");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-6]: ", 0, 6);
            try {
                if (pilih == 1) {
                    tambahKamar();
                } else if (pilih == 2) {
                    ubahKamar();
                } else if (pilih == 3) {
                    hapusKamar();
                } else if (pilih == 4) {
                    kelolaFasilitasKamar();
                } else if (pilih == 5) {
                    ConsoleUI.cetakSubJudul("Daftar Kamar Diurutkan Berdasarkan Harga Termurah");
                    cetakTabelKamar(context.getKamarService().cariSemuaKamar(true));
                    input.tekanEnter();
                } else if (pilih == 6) {
                    lihatDetailKamar();
                } else {
                    kembali = true;
                }
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
                input.tekanEnter();
            }
        }
    }

    public static void cetakTabelKamar(List<Kamar> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            ConsoleUI.tampilkanInfo("Belum ada data kamar yang tersedia.");
            return;
        }
        String garis = "+------+---------+---------------+---------+---------------------+--------------------------+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-7s | %-13s | %-7s | %-19s | %-24s |%n",
                "ID", "Nomor", "Harga / Bulan", "Kamar", "Status Sewa", "Fasilitas");
        System.out.println(garis);
        for (int i = 0; i < daftar.size(); i++) {
            Kamar k = daftar.get(i);
            System.out.printf("| %-4s | %-7s | %-13s | %-7s | %-19s | %-24s |%n",
                    FormatUtil.potong(k.getIdKamar(), 4),
                    FormatUtil.potong(k.getNomorKamar(), 7),
                    FormatUtil.potong(FormatUtil.rupiah(k.getHargaPerBulan()), 13),
                    FormatUtil.potong(k.getStatusKamar(), 7),
                    FormatUtil.potong(k.getStatusSewa(), 19),
                    FormatUtil.potong(k.getRingkasanFasilitas(), 24));
        }
        System.out.println(garis);
    }

    private void lihatDetailKamar() throws Exception {
        String idKamar = input.bacaTeksWajib("Masukkan ID Kamar: ");
        Kamar k = context.getKamarService().cariKamarById(idKamar);
        if (k == null) {
            ConsoleUI.tampilkanError("Kamar dengan ID " + idKamar + " tidak ditemukan.");
            input.tekanEnter();
            return;
        }

        ConsoleUI.cetakSubJudul("Detail Kamar " + k.getNomorKamar());
        System.out.println("  ID Kamar      : " + k.getIdKamar());
        System.out.println("  Nomor Kamar   : " + k.getNomorKamar());
        System.out.println("  Harga / Bulan : " + FormatUtil.rupiah(k.getHargaPerBulan()));
        System.out.println("  Status Kamar  : " + k.getStatusKamar());
        System.out.println("  Status Sewa   : " + k.getStatusSewa());
        System.out.println("  Deskripsi     : " + (k.getDeskripsi() == null ? "-" : k.getDeskripsi()));
        System.out.println("  Daftar Fasilitas:");
        List<Fasilitas> fas = k.getDaftarFasilitas();
        if (fas == null || fas.isEmpty()) {
            System.out.println("    (Belum ada fasilitas terhubung)");
        } else {
            for (int i = 0; i < fas.size(); i++) {
                Fasilitas f = fas.get(i);
                System.out.println("    - [" + f.getIdFasilitas() + "] " + f.getNamaFasilitas()
                        + (f.getKeterangan() == null ? "" : " (" + f.getKeterangan() + ")"));
            }
        }
        input.tekanEnter();
    }

    private void tambahKamar() throws Exception {
        ConsoleUI.cetakSubJudul("Tambah Kamar Baru");
        String nomor = input.bacaTeksWajib("Nomor Kamar (contoh A-04) : ");
        BigDecimal harga = input.bacaNominalPositif("Harga per Bulan (Rp)      : ");
        String deskripsi = input.bacaTeksOpsional("Deskripsi (opsional)      : ");

        Kamar baru = context.getKamarService().tambahKamar(aktor, nomor, harga, deskripsi);
        ConsoleUI.tampilkanSukses("Kamar " + baru.getNomorKamar()
                + " berhasil ditambahkan dengan ID " + baru.getIdKamar() + ".");
        input.tekanEnter();
    }

    private void ubahKamar() throws Exception {
        ConsoleUI.cetakSubJudul("Ubah Data Kamar");
        String idKamar = input.bacaTeksWajib("Masukkan ID Kamar yang akan diubah: ");
        Kamar lama = context.getKamarService().cariKamarById(idKamar);
        if (lama == null) {
            ConsoleUI.tampilkanError("Kamar tidak ditemukan.");
            input.tekanEnter();
            return;
        }

        String nomor = input.bacaTeksDenganDefault("Nomor Kamar", lama.getNomorKamar());
        System.out.println("Harga lama: " + FormatUtil.rupiah(lama.getHargaPerBulan()));
        BigDecimal harga = input.bacaNominalPositif("Harga per Bulan Baru (Rp): ");
        String deskripsi = input.bacaTeksDenganDefault("Deskripsi", lama.getDeskripsi());

        context.getKamarService().ubahKamar(aktor, idKamar, nomor, harga, deskripsi);
        ConsoleUI.tampilkanSukses("Data kamar berhasil diperbarui.");
        input.tekanEnter();
    }

    private void hapusKamar() throws Exception {
        ConsoleUI.cetakSubJudul("Hapus Kamar");
        String idKamar = input.bacaTeksWajib("Masukkan ID Kamar yang akan dihapus: ");
        Kamar target = context.getKamarService().cariKamarById(idKamar);
        if (target == null) {
            ConsoleUI.tampilkanError("Kamar tidak ditemukan.");
            input.tekanEnter();
            return;
        }
        if (input.bacaKonfirmasi("Yakin ingin menghapus kamar " + target.getNomorKamar() + "?")) {
            context.getKamarService().hapusKamar(aktor, idKamar);
            ConsoleUI.tampilkanSukses("Kamar berhasil dihapus.");
        } else {
            ConsoleUI.tampilkanInfo("Penghapusan kamar dibatalkan.");
        }
        input.tekanEnter();
    }

    private void kelolaFasilitasKamar() throws Exception {
        String idKamar = input.bacaTeksWajib("Masukkan ID Kamar: ");
        Kamar kamar = context.getKamarService().cariKamarById(idKamar);
        if (kamar == null) {
            ConsoleUI.tampilkanError("Kamar tidak ditemukan.");
            input.tekanEnter();
            return;
        }

        boolean kembali = false;
        while (!kembali) {
            kamar = context.getKamarService().cariKamarById(idKamar);
            ConsoleUI.cetakSubJudul("Fasilitas Kamar " + kamar.getNomorKamar());
            FasilitasCLI.cetakTabelFasilitas(kamar.getDaftarFasilitas());

            System.out.println("  1. Tambahkan Fasilitas ke Kamar ini");
            System.out.println("  2. Lepaskan Fasilitas dari Kamar ini");
            System.out.println("  0. Kembali");
            int pilih = input.bacaPilihan("Pilih aksi [0-2]: ", 0, 2);

            if (pilih == 1) {
                ConsoleUI.cetakSubJudul("Daftar Master Fasilitas");
                FasilitasCLI.cetakTabelFasilitas(context.getFasilitasService().cariSemua());
                String idFasilitas = input.bacaTeksWajib("Masukkan ID Fasilitas yang ingin ditambahkan: ");
                context.getKamarFasilitasService().hubungkanFasilitas(aktor, idKamar, idFasilitas);
                ConsoleUI.tampilkanSukses("Fasilitas berhasil dihubungkan ke kamar " + kamar.getNomorKamar() + ".");
            } else if (pilih == 2) {
                String idFasilitas = input.bacaTeksWajib("Masukkan ID Fasilitas yang ingin dilepaskan: ");
                context.getKamarFasilitasService().lepaskanFasilitas(aktor, idKamar, idFasilitas);
                ConsoleUI.tampilkanSukses("Fasilitas berhasil dilepaskan dari kamar.");
            } else {
                kembali = true;
            }
        }
    }
}
