package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.dao.FasilitasDAO;
import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.service.FasilitasService;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FasilitasPanel extends JPanel {

    private final FasilitasService fasilitasService;

    private JTextField txtNama;
    private JTextField txtKeterangan;

    private JTable tabel;
    private DefaultTableModel modelTabel;

    private String idTerpilih;

    public FasilitasPanel(Connection connection) {
        fasilitasService = new FasilitasService(
                new FasilitasDAO(connection)
        );

        setLayout(new BorderLayout(10, 10));

        buatForm();
        buatTabel();
        tampilkanData();
    }

    private void buatForm() {
        JPanel panelForm = new JPanel(new GridLayout(2, 2, 10, 10));

        txtNama = new JTextField();
        txtKeterangan = new JTextField();

        panelForm.add(new JLabel("Nama Fasilitas"));
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Keterangan"));
        panelForm.add(txtKeterangan);

        JPanel panelTombol = new JPanel();

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        JPanel bagianAtas = new JPanel(new BorderLayout(10, 10));
        bagianAtas.add(panelForm, BorderLayout.CENTER);
        bagianAtas.add(panelTombol, BorderLayout.SOUTH);

        add(bagianAtas, BorderLayout.NORTH);

        btnTambah.addActionListener(e -> tambahData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
    }

    private void buatTabel() {
        modelTabel = new DefaultTableModel(
                new String[]{
                    "ID", "Nama Fasilitas", "Keterangan"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && tabel.getSelectedRow() != -1) {

                int baris = tabel.getSelectedRow();

                idTerpilih = modelTabel.getValueAt(baris, 0).toString();
                txtNama.setText(
                        modelTabel.getValueAt(baris, 1).toString()
                );

                Object keterangan = modelTabel.getValueAt(baris, 2);
                txtKeterangan.setText(
                        keterangan == null ? "" : keterangan.toString()
                );
            }
        });

        add(new JScrollPane(tabel), BorderLayout.CENTER);
    }

    private void tampilkanData() {
        try {
            modelTabel.setRowCount(0);

            List<Fasilitas> daftar =
                    fasilitasService.cariSemuaFasilitas();

            for (Fasilitas fasilitas : daftar) {
                modelTabel.addRow(new Object[]{
                    fasilitas.getIdFasilitas(),
                    fasilitas.getNamaFasilitas(),
                    fasilitas.getKeterangan()
                });
            }

        } catch (Exception e) {
            tampilkanPesanError(e);
        }
    }

    private void tambahData() {
        try {
            Fasilitas fasilitas = new Fasilitas();

            fasilitas.setNamaFasilitas(txtNama.getText().trim());
            fasilitas.setKeterangan(txtKeterangan.getText().trim());

            fasilitasService.tambahFasilitas(fasilitas);

            JOptionPane.showMessageDialog(
                    this, "Data fasilitas berhasil ditambahkan."
            );

            resetForm();
            tampilkanData();

        } catch (Exception e) {
            tampilkanPesanError(e);
        }
    }

    private void ubahData() {
        try {
            if (idTerpilih == null) {
                JOptionPane.showMessageDialog(
                        this, "Pilih data fasilitas terlebih dahulu."
                );
                return;
            }

            Fasilitas fasilitas = new Fasilitas();

            fasilitas.setIdFasilitas(idTerpilih);
            fasilitas.setNamaFasilitas(txtNama.getText().trim());
            fasilitas.setKeterangan(txtKeterangan.getText().trim());

            fasilitasService.ubahFasilitas(fasilitas);

            JOptionPane.showMessageDialog(
                    this, "Data fasilitas berhasil diubah."
            );

            resetForm();
            tampilkanData();

        } catch (Exception e) {
            tampilkanPesanError(e);
        }
    }

    private void hapusData() {
        try {
            if (idTerpilih == null) {
                JOptionPane.showMessageDialog(
                        this, "Pilih data fasilitas terlebih dahulu."
                );
                return;
            }

            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Yakin ingin menghapus fasilitas ini?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi == JOptionPane.YES_OPTION) {
                fasilitasService.hapusFasilitas(idTerpilih);

                JOptionPane.showMessageDialog(
                        this, "Data fasilitas berhasil dihapus."
                );

                resetForm();
                tampilkanData();
            }

        } catch (Exception e) {
            tampilkanPesanError(e);
        }
    }

    private void resetForm() {
        txtNama.setText("");
        txtKeterangan.setText("");

        idTerpilih = null;
        tabel.clearSelection();
    }

    private void tampilkanPesanError(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
