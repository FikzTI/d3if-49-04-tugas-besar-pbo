package id.ac.telkom.kostku.model;

public class Penyewa extends User {
    public Penyewa(String idUser, String nama, String email, String password, String noHp, String fotoUser) {
        super(idUser, nama, email, password, noHp, "PENYEWA", fotoUser);
    }

    @Override
    public void tampilkanDashboard() {
        System.out.println("========================");
        System.out.println("    DASHBOARD PENYEWA   ");
        System.out.println("========================");
        System.out.println("Nama: " + getNama());
        System.out.println("Email: " + getEmail());
        System.out.println("Role: " + getRoleUser());
        System.out.println("========================");
    }
}