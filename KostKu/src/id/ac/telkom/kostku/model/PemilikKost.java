package id.ac.telkom.kostku.model;

import id.ac.telkom.kostku.service.AuthService;
import id.ac.telkom.kostku.service.FasilitasService;
import id.ac.telkom.kostku.service.KamarService;
import id.ac.telkom.kostku.service.LaporanService;
import id.ac.telkom.kostku.service.PembayaranService;
import id.ac.telkom.kostku.service.SewaService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class PemilikKost extends User {

    public PemilikKost(String idUser, String nama, String email, String password,
            String noHp, String fotoUser) {
        super(idUser, nama, email, password, noHp, ROLE_PEMILIK, fotoUser);
    }

    @Override
    public void tampilkanDashboard() {
        System.out.println("+--------------------------------------------------------------+");
        System.out.println("|                     DASHBOARD PEMILIK KOST                   |");
        System.out.println("+--------------------------------------------------------------+");
        System.out.printf("| %-12s : %-45s |%n", "Nama", getNama());
        System.out.printf("| %-12s : %-45s |%n", "Email", getEmail());
        System.out.printf("| %-12s : %-45s |%n", "No. HP", getNoHp() == null ? "-" : getNoHp());
        System.out.printf("| %-12s : %-45s |%n", "Role", getRoleUser());
        System.out.println("+--------------------------------------------------------------+");
    }

    public List<Kamar> kelolaKamar(KamarService service) throws SQLException {
        return service.cariSemuaKamar(false);
    }

    public List<Fasilitas> kelolaFasilitas(FasilitasService service) throws SQLException {
        return service.cariSemua();
    }

    public List<Penyewa> kelolaPenyewa(AuthService service) throws SQLException {
        return service.cariSemuaPenyewa(this);
    }

    public List<Sewa> kelolaSewa(SewaService service) throws SQLException {
        return service.cariSemuaSewaTerurutTanggal();
    }

    public void verifikasiPembayaran(PembayaranService service, String idBayar,
            boolean diterima, String keterangan) throws SQLException {
        service.verifikasiPembayaran(this, idBayar, diterima, keterangan);
    }

    public BigDecimal lihatLaporanKeuangan(LaporanService service) throws SQLException {
        return service.hitungTotalPemasukanValid(this);
    }
}
