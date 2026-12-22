package id.ac.telkom.kostku.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputUtil {
    private final Scanner scanner;

    public InputUtil(Scanner scanner) {
        this.scanner = scanner;
    }

    public String bacaTeksWajib(String prompt) {
        while (true) {
            System.out.print(prompt);
            String nilai = scanner.nextLine().trim();
            if (!nilai.isEmpty()) {
                return nilai;
            }
            ConsoleUI.tampilkanError("Input tidak boleh kosong.");
        }
    }

    public String bacaTeksOpsional(String prompt) {
        System.out.print(prompt);
        String nilai = scanner.nextLine().trim();
        if (nilai.isEmpty()) {
            return null;
        }
        return nilai;
    }

    public String bacaTeksDenganDefault(String prompt, String nilaiLama) {
        System.out.print(prompt + " [" + (nilaiLama == null ? "-" : nilaiLama) + "]: ");
        String nilai = scanner.nextLine().trim();
        if (nilai.isEmpty()) {
            return nilaiLama;
        }
        return nilai;
    }

    public int bacaAngka(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                ConsoleUI.tampilkanError("Masukkan angka bulat yang valid.");
            }
        }
    }

    public int bacaPilihan(String prompt, int min, int max) {
        while (true) {
            int angka = bacaAngka(prompt);
            if (angka >= min && angka <= max) {
                return angka;
            }
            ConsoleUI.tampilkanError("Pilihan harus antara " + min + " sampai " + max + ".");
        }
    }

    public BigDecimal bacaNominalPositif(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim()
                    .replaceAll("[.,]\\d{1,2}$", "") // buang desimal, mis. 800.000,00
                    .replace(".", "").replace(",", "");
            try {
                BigDecimal nilai = new BigDecimal(input);
                if (nilai.compareTo(BigDecimal.ZERO) > 0) {
                    return nilai;
                }
                ConsoleUI.tampilkanError("Nominal harus lebih dari 0.");
            } catch (NumberFormatException e) {
                ConsoleUI.tampilkanError("Masukkan angka nominal yang valid (contoh: 800000).");
            }
        }
    }

    public LocalDate bacaTanggal(String prompt) {
        while (true) {
            System.out.print(prompt + " (YYYY-MM-DD): ");
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                ConsoleUI.tampilkanError("Format tanggal salah. Gunakan format YYYY-MM-DD, contoh 2026-12-20.");
            }
        }
    }

    public boolean bacaKonfirmasi(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String jawab = scanner.nextLine().trim().toLowerCase();
            if ("y".equals(jawab) || "ya".equals(jawab)) {
                return true;
            }
            if ("n".equals(jawab) || "tidak".equals(jawab)) {
                return false;
            }
            ConsoleUI.tampilkanError("Ketik 'y' untuk ya atau 'n' untuk tidak.");
        }
    }

    public void tekanEnter() {
        System.out.print("\nTekan ENTER untuk melanjutkan...");
        scanner.nextLine();
    }
}
