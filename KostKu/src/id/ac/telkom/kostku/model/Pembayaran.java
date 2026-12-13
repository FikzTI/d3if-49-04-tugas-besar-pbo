package id.ac.telkom.kostku.model;

import id.ac.telkom.kostku.interfaces.TransaksiKeuangan;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Pembayaran implements TransaksiKeuangan {
    public static final String BELUM_DIBAYAR = "BELUM_DIBAYAR";
    public static final String PENDING = "PENDING";
    public static final String VALID = "VALID";
    public static final String DITOLAK = "DITOLAK";

    private String idBayar;
    private String idSewa;
    private int terminKe;
    private int jumlahBulanDibayar;
    private LocalDate tanggalJatuhTempo;
    private LocalDateTime tanggalBayar;
    private String buktiBayar;
    private BigDecimal nominal;
    private String statusVerifikasi;
    private String keterangan;

    public Pembayaran() {
        this.statusVerifikasi = BELUM_DIBAYAR;
    }

    public Pembayaran(String idBayar, String idSewa, int terminKe, int jumlahBulanDibayar, LocalDate tanggalJatuhTempo,
            BigDecimal nominal) {
        setIdBayar(idBayar);
        setIdSewa(idSewa);
        setTerminKe(terminKe);
        setJumlahBulanDibayar(jumlahBulanDibayar);
        setTanggalJatuhTempo(tanggalJatuhTempo);
        setNominal(nominal);

        this.statusVerifikasi = BELUM_DIBAYAR;
    }

    @Override
    public BigDecimal hitungNominal(BigDecimal hargaPerBulan, int jumlahBulanDibayar) {
        if (hargaPerBulan == null || hargaPerBulan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Harga per bulan harus lebih dari 0"
            );
        }

        if (jumlahBulanDibayar != 1
                && jumlahBulanDibayar != 6) {
            throw new IllegalArgumentException(
                "Jumlah bulan termin harus 1 atau 6");
        }

        return hargaPerBulan.multiply(BigDecimal.valueOf(jumlahBulanDibayar));
    }

    @Override
    public boolean validasiNominal(BigDecimal nominalDibayar, BigDecimal nominalTagihan) {

        if (nominalDibayar == null || nominalTagihan == null) {
            return false;
        }

        if (nominalTagihan.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        return nominalDibayar.compareTo(nominalTagihan) == 0;
    }

    public void unggahBuktiPembayaran(
            String buktiBayar,
            LocalDateTime tanggalBayar,
            BigDecimal nominalDibayar) {

        if (!BELUM_DIBAYAR.equals(statusVerifikasi)
                && !DITOLAK.equals(statusVerifikasi)) {
            throw new IllegalStateException(
                    "Termin belum dapat menerima bukti pembayaran");
        }

        if (buktiBayar == null || buktiBayar.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Bukti pembayaran tidak boleh kosong");
        }

        if (tanggalBayar == null) {
            throw new IllegalArgumentException(
                    "Tanggal pembayaran tidak boleh kosong");
        }

        if (!validasiNominal(nominalDibayar, nominal)) {
            throw new IllegalArgumentException(
                    "Nominal pembayaran tidak sesuai tagihan");
        }

        this.buktiBayar = buktiBayar;
        this.tanggalBayar = tanggalBayar;
        this.statusVerifikasi = PENDING;
    }

    public void verifikasiPembayaran(
            boolean diterima,
            String keterangan) {

        if (!PENDING.equals(statusVerifikasi)) {
            throw new IllegalStateException(
                    "Pembayaran belum siap diverifikasi");
        }

        this.statusVerifikasi = diterima ? VALID : DITOLAK;
        this.keterangan = keterangan;
    }

    public String getIdBayar() {
        return idBayar;
    }

    public void setIdBayar(String idBayar) {
        this.idBayar = idBayar;
    }

    public String getIdSewa() {
        return idSewa;
    }

    public void setIdSewa(String idSewa) {
        if (idSewa == null || idSewa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "ID sewa tidak boleh kosong"
            );
        }

        this.idSewa = idSewa;
    }

    public int getTerminKe() {
        return terminKe;
    }

    public void setTerminKe(int terminKe) {
        if (terminKe != 1 && terminKe != 2) {
            throw new IllegalArgumentException(
                "Termin hanya boleh 1 atau 2"
            );
        }

        this.terminKe = terminKe;
    }

    public int getJumlahBulanDibayar() {
        return jumlahBulanDibayar;
    }

    public void setJumlahBulanDibayar(int jumlahBulanDibayar) {
        if (jumlahBulanDibayar != 1
                && jumlahBulanDibayar != 6) {
            throw new IllegalArgumentException(
                "Jumlah bulan dibayar harus 1 atau 6"
            );
        }

        this.jumlahBulanDibayar = jumlahBulanDibayar;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        if (tanggalJatuhTempo == null) {
            throw new IllegalArgumentException(
                "Tanggal jatuh tempo tidak boleh kosong"
            );
        }

        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public LocalDateTime getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(LocalDateTime tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public String getBuktiBayar() {
        return buktiBayar;
    }

    public void setBuktiBayar(String buktiBayar) {
        this.buktiBayar = buktiBayar;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public void setNominal(BigDecimal nominal) {
        if (nominal == null
                || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Nominal harus lebih dari 0"
            );
        }

        this.nominal = nominal;
    }

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(String statusVerifikasi) {
        if (!BELUM_DIBAYAR.equals(statusVerifikasi)
                && !PENDING.equals(statusVerifikasi)
                && !VALID.equals(statusVerifikasi)
                && !DITOLAK.equals(statusVerifikasi)) {
            throw new IllegalArgumentException(
                "Status pembayaran tidak valid"
            );
        }

        this.statusVerifikasi = statusVerifikasi;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}