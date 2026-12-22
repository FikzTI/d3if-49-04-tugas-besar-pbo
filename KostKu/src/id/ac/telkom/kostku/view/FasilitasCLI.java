package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.FormatUtil;
import id.ac.telkom.kostku.util.InputUtil;
import java.util.List;

public class FasilitasCLI {
    private final AppContext context;
    private final InputUtil input;
    private final User pemilik;

    public FasilitasCLI(AppContext context, InputUtil input, User pemilik) {
        this.context = context;
        this.input = input;
        this.pemilik = pemilik;
    }

    public void menuPemilik() {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("MANAJEMEN MASTER FASILITAS");
            try {
                cetakTabelFasilitas(context.getFasilitasService().cariSemua());
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
            }

            System.out.println();
            System.out.println("  1. Tambah Fasilitas Baru");
            System.out.println("  2. Ubah Fasilitas");
            System.out.println("  3. Hapus Fasilitas");
            System.out.println("  0. Kembali");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-3]: ", 0, 3);
            try {
                if (pilih == 1) {
                    String nama = input.bacaTeksWajib("Nama Fasilitas      : ");
                    String ket = input.bacaTeksOpsional("Keterangan (opsional): ");
                    Fasilitas baru = context.getFasilitasService().tambahFasilitas(pemilik, nama, ket);
                    ConsoleUI.tampilkanSukses("Fasilitas '" + baru.getNamaFasilitas() + "' berhasil ditambahkan.");
                    input.tekanEnter();
                } else if (pilih == 2) {
                    String id = input.bacaTeksWajib("Masukkan ID Fasilitas yang akan diubah: ");
                    Fasilitas lama = context.getFasilitasService().cariById(id);
                    if (lama == null) {
                        ConsoleUI.tampilkanError("Fasilitas tidak ditemukan.");
                    } else {
                        String nama = input.bacaTeksDenganDefault("Nama Fasilitas", lama.getNamaFasilitas());
                        String ket = input.bacaTeksDenganDefault("Keterangan", lama.getKeterangan());
                        context.getFasilitasService().ubahFasilitas(pemilik, id, nama, ket);
                        ConsoleUI.tampilkanSukses("Fasilitas berhasil diperbarui.");
                    }
                    input.tekanEnter();
                } else if (pilih == 3) {
                    String id = input.bacaTeksWajib("Masukkan ID Fasilitas yang akan dihapus: ");
                    if (input.bacaKonfirmasi("Hapus fasilitas ID " + id + "?")) {
                        context.getFasilitasService().hapusFasilitas(pemilik, id);
                        ConsoleUI.tampilkanSukses("Fasilitas berhasil dihapus.");
                    }
                    input.tekanEnter();
                } else {
                    kembali = true;
                }
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
                input.tekanEnter();
            }
        }
    }

    public static void cetakTabelFasilitas(List<Fasilitas> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            ConsoleUI.tampilkanInfo("Belum ada data fasilitas.");
            return;
        }
        String garis = "+------+--------------------------+------------------------------------------+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-24s | %-40s |%n", "ID", "Nama Fasilitas", "Keterangan");
        System.out.println(garis);
        for (int i = 0; i < daftar.size(); i++) {
            Fasilitas f = daftar.get(i);
            System.out.printf("| %-4s | %-24s | %-40s |%n",
                    FormatUtil.potong(f.getIdFasilitas(), 4),
                    FormatUtil.potong(f.getNamaFasilitas(), 24),
                    FormatUtil.potong(f.getKeterangan(), 40));
        }
        System.out.println(garis);
    }
}
