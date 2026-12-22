package id.ac.telkom.kostku.model;

import id.ac.telkom.kostku.service.KamarService;
import id.ac.telkom.kostku.service.PembayaranService;
import id.ac.telkom.kostku.service.SewaService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Penyewa extends User {

    public Penyewa(String idUser, String nama, String email, String password,
            String noHp, String fotoUser) {
        super(idUser, nama, email, password, noHp, ROLE_PENYEWA, fotoUser);
    }

    @Override
    public void tampilkanDashboard() {
        System.out.println("+--------------------------------------------------------------+");
        System.out.println("|                       DASHBOARD PENYEWA                      |");
        System.out.println("+--------------------------------------------------------------+");
        System.out.printf("| %-12s : %-45s |%n", "Nama", getNama());
        System.out.printf("| %-12s : %-45s |%n", "Email", getEmail());
        System.out.printf("| %-12s : %-45s |%n", "No. HP", getNoHp() == null ? "-" : getNoHp());
        System.out.printf("| %-12s : %-45s |%n", "Role", getRoleUser());
        System.out.println("+--------------------------------------------------------------+");
    }

    public List<Kamar> cariKamar(KamarService service) throws SQLException {
        return service.cariKamarTersedia(true);
    }

    public Sewa ajukanSewa(SewaService service, String idKamar, LocalDate tanggalSewa,
            int durasiSewa) throws SQLException {
        return service.ajukanSewa(this, idKamar, tanggalSewa, durasiSewa);
    }

    public List<Sewa> lihatStatusSewa(SewaService service) throws SQLException {
        return service.cariSewaByIdPenyewa(getIdUser());
    }

    public void lakukanPembayaran(PembayaranService service, String idBayar,
            String buktiBayar, BigDecimal nominal) throws SQLException {
        service.unggahBuktiPembayaran(this, idBayar, buktiBayar, nominal);
    }
}
