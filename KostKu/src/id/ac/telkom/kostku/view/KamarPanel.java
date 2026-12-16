package id.ac.telkom.kostku.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.service.KamarService;

public class KamarPanel extends JPanel {

    private final KamarService kamarService;

    private JTextField txtNomor;
    private JTextField txtHarga;
    private JTextField txtDeskripsi;
    private JTextField txtIdPemilik;

    private JComboBox<String> cbStatusKamar;
    private JComboBox<String> cbStatusSewa;

    private JTable tabel;
    private DefaultTableModel model;

    public KamarPanel(Connection connection) {
        this.kamarService = new KamarService(
                new KamarDAO(connection));

        setLayout(new BorderLayout(10, 10));

        buatForm();
        buatTabel();

        tampilkanData();
    }

    private void buatForm() {

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        txtNomor = new JTextField();
        txtHarga = new JTextField();
        txtDeskripsi = new JTextField();
        txtIdPemilik = new JTextField();

        cbStatusKamar = new JComboBox<>(
                new String[]{"KOSONG", "TERISI"});

        cbStatusSewa = new JComboBox<>(
                new String[]{"MENUNGGU_VERIFIKASI",
                    "AKTIF", "SELESAI", "DITOLAK"});

        form.add(new JLabel("Nomor Kamar"));
        form.add(txtNomor);

        form.add(new JLabel("Harga Per Bulan"));
        form.add(txtHarga);

        form.add(new JLabel("Deskripsi"));
        form.add(txtDeskripsi);

        form.add(new JLabel("Status Kamar"));
        form.add(cbStatusKamar);

        form.add(new JLabel("Status Sewa"));
        form.add(cbStatusSewa);

        form.add(new JLabel("ID Pemilik"));
        form.add(txtIdPemilik);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        JPanel tombol = new JPanel(new FlowLayout());

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);

        JPanel bagianAtas = new JPanel(new BorderLayout());
        bagianAtas.add(form, BorderLayout.CENTER);
        bagianAtas.add(tombol, BorderLayout.SOUTH);

        add(bagianAtas, BorderLayout.NORTH);

        btnTambah.addActionListener(e -> tambahKamar());
        btnUbah.addActionListener(e -> ubahKamar());
        btnHapus.addActionListener(e -> hapusKamar());
        btnReset.addActionListener(e -> resetForm());
    }

    private void buatTabel() {

        model = new DefaultTableModel(
                new String[]{
                    "ID", "Nomor", "Harga",
                    "Deskripsi", "Status Kamar",
                    "Status Sewa", "ID Pemilik"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && tabel.getSelectedRow() >= 0) {
                isiFormDariTabel();
            }
        });

        add(new JScrollPane(tabel), BorderLayout.CENTER);
    }

    private void tampilkanData() {

        try {
            model.setRowCount(0);

            List<Kamar> daftar = kamarService.cariSemuaKamar();

            for (Kamar kamar : daftar) {
                model.addRow(new Object[]{
                    kamar.getIdKamar(),
                    kamar.getNomorKamar(),
                    kamar.getHargaPerBulan(),
                    kamar.getDeskripsi(),
                    kamar.getStatusKamar(),
                    kamar.getStatusSewa(),
                    kamar.getIdUserPemilik()
                });
            }

        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private Kamar ambilDataForm() {

        return new Kamar(
                null,
                txtNomor.getText().trim(),
                new BigDecimal(txtHarga.getText().trim()),
                txtDeskripsi.getText().trim(),
                cbStatusKamar.getSelectedItem().toString(),
                cbStatusSewa.getSelectedItem().toString(),
                txtIdPemilik.getText().trim()
        );
    }

    private void tambahKamar() {

        try {
            Kamar kamar = ambilDataForm();

            if (kamarService.tambahKamar(kamar)) {
                JOptionPane.showMessageDialog(
                        this, "Kamar berhasil ditambahkan");

                resetForm();
                tampilkanData();
            }

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    private void ubahKamar() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(
                    this, "Pilih kamar yang ingin diubah");
            return;
        }

        try {
            Kamar kamar = ambilDataForm();

            kamar.setIdKamar(
                    model.getValueAt(baris, 0).toString());

            if (kamarService.ubahKamar(kamar)) {
                JOptionPane.showMessageDialog(
                        this, "Kamar berhasil diubah");

                resetForm();
                tampilkanData();
            }

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    private void hapusKamar() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(
                    this, "Pilih kamar yang ingin dihapus");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus kamar ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                String id = model.getValueAt(baris, 0).toString();

                if (kamarService.hapusKamar(id)) {
                    JOptionPane.showMessageDialog(
                            this, "Kamar berhasil dihapus");

                    resetForm();
                    tampilkanData();
                }

            } catch (Exception e) {
                tampilkanError(e);
            }
        }
    }

    private void isiFormDariTabel() {

        int baris = tabel.getSelectedRow();

        txtNomor.setText(
                model.getValueAt(baris, 1).toString());

        txtHarga.setText(
                model.getValueAt(baris, 2).toString());

        txtDeskripsi.setText(
                String.valueOf(model.getValueAt(baris, 3)));

        cbStatusKamar.setSelectedItem(
                model.getValueAt(baris, 4));

        cbStatusSewa.setSelectedItem(
                model.getValueAt(baris, 5));

        txtIdPemilik.setText(
                model.getValueAt(baris, 6).toString());
    }

    private void resetForm() {

        txtNomor.setText("");
        txtHarga.setText("");
        txtDeskripsi.setText("");
        txtIdPemilik.setText("");

        cbStatusKamar.setSelectedIndex(0);
        cbStatusSewa.setSelectedIndex(0);

        tabel.clearSelection();
    }

    private void tampilkanError(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Terjadi Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}
