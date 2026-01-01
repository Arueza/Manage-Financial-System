package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import model.Transaksi;
import util.Laporan;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.PdfPTable;


public class LaporanForm extends JFrame {

    private JTable table;
    private JLabel lblSaldo, lblMasuk, lblKeluar;
    private DefaultTableModel tableModel;

    private List<Transaksi> listTransaksi;
    private double saldo, masuk, keluar;

    public LaporanForm(List<Transaksi> list,
                       double saldo,
                       double masuk,
                       double keluar) {

        this.listTransaksi = list;
        this.saldo = saldo;
        this.masuk = masuk;
        this.keluar = keluar;

        setTitle("Laporan Keuangan");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // ===== PANEL RINGKASAN =====
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblSaldo = createCard("Saldo", saldo);
        lblMasuk = createCard("Pemasukan", masuk);
        lblKeluar = createCard("Pengeluaran", keluar);

        topPanel.add(lblSaldo.getParent());
        topPanel.add(lblMasuk.getParent());
        topPanel.add(lblKeluar.getParent());

        add(topPanel, BorderLayout.NORTH);

        // ===== TABEL =====
        tableModel = new DefaultTableModel(
                new String[]{"Tanggal", "Keterangan", "Kategori", "Jenis", "Jumlah"}, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== TOMBOL =====
        JButton btnCetak = new JButton("Cetak PDF");
        btnCetak.addActionListener(e -> cetakPDF());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnCetak);

        add(bottom, BorderLayout.SOUTH);
    }

    private JLabel createCard(String title, double value) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(52, 152, 219));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblValue = new JLabel("Rp " + format(value));
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblValue.setForeground(Color.WHITE);

        panel.add(lblTitle);
        panel.add(lblValue);

        return lblValue;
    }

    private void loadData() {
        for (Transaksi t : listTransaksi) {
            tableModel.addRow(new Object[]{
                    t.getTanggal(),
                    t.getKeterangan(),
                    t.getKategori(),
                    t.getJenis(),
                    t.getJumlah()
            });
        }
    }

    private void cetakPDF() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Laporan_Keuangan.pdf"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            Laporan.cetakPDF(
                    chooser.getSelectedFile().getAbsolutePath(),
                    listTransaksi,
                    saldo,
                    masuk,
                    keluar
            );

            JOptionPane.showMessageDialog(this,
                    "PDF berhasil dibuat!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mencetak PDF\n" + ex.getMessage());
        }
    }

    private String format(double v) {
        return String.format("%,.0f", v).replace(',', '.');
    }
}
