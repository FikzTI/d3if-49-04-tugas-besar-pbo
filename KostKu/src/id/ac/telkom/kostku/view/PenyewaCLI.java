package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.model.Penyewa;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.FormatUtil;
import id.ac.telkom.kostku.util.InputUtil;
import java.util.List;

public class PenyewaCLI {
    private final AppContext context;
    private final InputUtil input;
    private final User pemilik;

    public PenyewaCLI(AppContext context, InputUtil input, User pemilik) {
        this.context = context;
        this.input = input;
        this.pemilik = pemilik;
    }

    public void menuPemilik() {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("MANAJEMEN DATA PENYEWA");
            try {
                cetakTabelPenyewa(context.getAuthService().cariSemuaPenyewa(pemilik));
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
            }

            System.out.println();
            System.out.println("  1. Ubah Data Penyewa");
            System.out.println("  2. Hapus Data Penyewa");
            System.out.println("  0. Kembali");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-2]: ", 0, 2);
            try {
                if (pilih == 1) {
                    String id = input.bacaTeksWajib("Masukkan ID Penyewa yang akan diubah: ");
                    Penyewa p = context.getAuthService().cariPenyewaById(pemilik, id);
                    if (p == null) {
                        ConsoleUI.tampilkanError("Penyewa tidak ditemukan.");
                    } else {
                        String nama = input.bacaTeksDenganDefault("Nama Lengkap", p.getNama());
                        String email = input.bacaTeksDenganDefault("Email", p.getEmail());
                        String noHp = input.bacaTeksDenganDefault("No. HP", p.getNoHp());
                        String foto = input.bacaTeksDenganDefault("Foto Profil", p.getFotoUser());
                        context.getAuthService().ubahDataPenyewa(pemilik, p, nama, email, noHp, foto);
                        ConsoleUI.tampilkanSukses("Data penyewa berhasil diperbarui.");
                    }
                    input.tekanEnter();
                } else if (pilih == 2) {
                    String id = input.bacaTeksWajib("Masukkan ID Penyewa yang akan dihapus: ");
                    if (input.bacaKonfirmasi("Yakin ingin menghapus penyewa ID " + id + "?")) {
                        context.getAuthService().hapusPenyewa(pemilik, id);
                        ConsoleUI.tampilkanSukses("Data penyewa berhasil dihapus.");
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

    public static void cetakTabelPenyewa(List<Penyewa> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            ConsoleUI.tampilkanInfo("Belum ada data penyewa terdaftar.");
            return;
        }
        String garis = "+------+----------------------+--------------------------+----------------+----------------------+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-20s | %-24s | %-14s | %-20s |%n",
                "ID", "Nama Penyewa", "Email", "No. HP", "Foto Profil");
        System.out.println(garis);
        for (int i = 0; i < daftar.size(); i++) {
            Penyewa p = daftar.get(i);
            System.out.printf("| %-4s | %-20s | %-24s | %-14s | %-20s |%n",
                    FormatUtil.potong(p.getIdUser(), 4),
                    FormatUtil.potong(p.getNama(), 20),
                    FormatUtil.potong(p.getEmail(), 24),
                    FormatUtil.potong(p.getNoHp(), 14),
                    FormatUtil.potong(p.getFotoUser(), 20));
        }
        System.out.println(garis);
    }
}
