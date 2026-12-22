package id.ac.telkom.kostku.util;

public class ConsoleUI {
    public static final int LEBAR_LAYAR = 78;

    private ConsoleUI() {
    }

    public static void cetakInfoAwal() {
        cetakGaris('=', LEBAR_LAYAR);
        System.out.println("  KOSTKU - APLIKASI MANAJEMEN KOST BERBASIS TERMINAL (CLI)");
        System.out.println("  Menghubungkan ke database MySQL...");
        cetakGaris('=', LEBAR_LAYAR);
    }

    public static void cetakJudul(String judul) {
        System.out.println();
        cetakGaris('=', LEBAR_LAYAR);
        int spasiKiri = (LEBAR_LAYAR - judul.length()) / 2;
        if (spasiKiri < 0) {
            spasiKiri = 0;
        }
        StringBuilder baris = new StringBuilder();
        for (int i = 0; i < spasiKiri; i++) {
            baris.append(' ');
        }
        baris.append(judul);
        System.out.println(baris.toString());
        cetakGaris('=', LEBAR_LAYAR);
    }

    public static void cetakSubJudul(String subJudul) {
        System.out.println();
        System.out.println("--- " + subJudul + " ---");
    }

    public static void cetakGaris(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        System.out.println(sb.toString());
    }

    public static void tampilkanSukses(String pesan) {
        System.out.println("[BERHASIL] " + pesan);
    }

    public static void tampilkanError(String pesan) {
        System.out.println("[PERINGATAN] " + pesan);
    }

    public static void tampilkanInfo(String pesan) {
        System.out.println("[INFO] " + pesan);
    }
}
