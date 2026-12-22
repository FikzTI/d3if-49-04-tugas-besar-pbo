package id.ac.telkom.kostku.controller;

import id.ac.telkom.kostku.dao.AuthDAO;
import id.ac.telkom.kostku.dao.FasilitasDAO;
import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.dao.KamarFasilitasDAO;
import id.ac.telkom.kostku.dao.PembayaranDAO;
import id.ac.telkom.kostku.dao.SewaDAO;
import id.ac.telkom.kostku.service.AuthService;
import id.ac.telkom.kostku.service.FasilitasService;
import id.ac.telkom.kostku.service.KamarFasilitasService;
import id.ac.telkom.kostku.service.KamarService;
import id.ac.telkom.kostku.service.LaporanService;
import id.ac.telkom.kostku.service.PembayaranService;
import id.ac.telkom.kostku.service.SewaService;
import java.sql.Connection;

public class AppContext {
    private final Connection connection;
    private final AuthService authService;
    private final KamarService kamarService;
    private final FasilitasService fasilitasService;
    private final KamarFasilitasService kamarFasilitasService;
    private final PembayaranService pembayaranService;
    private final SewaService sewaService;
    private final LaporanService laporanService;

    public AppContext(Connection connection) {
        this.connection = connection;

        AuthDAO authDAO = new AuthDAO(connection);
        KamarDAO kamarDAO = new KamarDAO(connection);
        FasilitasDAO fasilitasDAO = new FasilitasDAO(connection);
        KamarFasilitasDAO kamarFasilitasDAO = new KamarFasilitasDAO(connection);
        SewaDAO sewaDAO = new SewaDAO(connection);
        PembayaranDAO pembayaranDAO = new PembayaranDAO(connection);

        this.authService = new AuthService(authDAO, sewaDAO);
        this.kamarService = new KamarService(kamarDAO, kamarFasilitasDAO, sewaDAO);
        this.fasilitasService = new FasilitasService(fasilitasDAO);
        this.kamarFasilitasService = new KamarFasilitasService(kamarFasilitasDAO, kamarDAO, fasilitasDAO);
        this.pembayaranService = new PembayaranService(connection, pembayaranDAO, sewaDAO, kamarDAO);
        this.sewaService = new SewaService(connection, sewaDAO, kamarDAO, pembayaranDAO, pembayaranService);
        this.laporanService = new LaporanService(pembayaranDAO);
    }

    public Connection getConnection() {
        return connection;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public KamarService getKamarService() {
        return kamarService;
    }

    public FasilitasService getFasilitasService() {
        return fasilitasService;
    }

    public KamarFasilitasService getKamarFasilitasService() {
        return kamarFasilitasService;
    }

    public PembayaranService getPembayaranService() {
        return pembayaranService;
    }

    public SewaService getSewaService() {
        return sewaService;
    }

    public LaporanService getLaporanService() {
        return laporanService;
    }
}
