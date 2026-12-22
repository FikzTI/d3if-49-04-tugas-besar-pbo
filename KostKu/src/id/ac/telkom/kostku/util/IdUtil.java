package id.ac.telkom.kostku.util;

public class IdUtil {

    private IdUtil() {
    }

    public static long konversiId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tidak boleh kosong");
        }
        try {
            long hasil = Long.parseLong(id.trim());
            if (hasil <= 0) {
                throw new IllegalArgumentException("ID harus lebih dari 0");
            }
            return hasil;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID harus berupa angka yang valid", e);
        }
    }
}
