package id.ac.telkom.kostku.model;

public class PemilikKost extends User {
    public PemilikKost(String idUser, String nama, String email, String password, String noHp, String fotoUser) {
        super(idUser, nama, email, password, noHp, "PEMILIK", fotoUser);
    }

    @Override
    public void tampilkanDashboard() {
        System.out.println("========================");
        System.out.println("    DASHBOARD PEMILIK   ");
        System.out.println("========================");
        System.out.println("Nama: " + getNama());
        System.out.println("Email: " + getEmail());
        System.out.println("Role: " + getRoleUser());
        System.out.println("========================");
    }
}