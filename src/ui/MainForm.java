package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import model.Transaksi;
import service.TransaksiListener;

public class MainForm extends JFrame implements TransaksiListener {

    private JPanel sidebar;
    private JPanel contentPanel;
    private JPanel dashboardPanel;
    private JTable table;
    private JLabel lblSaldo, lblMasuk, lblKeluar;
    private DefaultTableModel tableModel;
    private CardLayout cardLayout;
    private double saldo = 0;
    private double totalMasuk = 0;
    private double totalKeluar = 0;
    private java.util.List<Transaksi> listTransaksi = new ArrayList<>();



    public MainForm() {
        setTitle("Sistem Keuangan Pribadi");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initSidebar();
        initContent();
        
        listTransaksi = util.FileUtil.load();
        refreshTable();
        updateSaldo();

    }

    
    private void initSidebar() {
    sidebar = new JPanel();
    sidebar.setPreferredSize(new Dimension(230, 0));
    sidebar.setBackground(new Color(32, 34, 37));
    sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

    // ===== TITLE =====
    JLabel title = new JLabel("ARUEZA");
    title.setForeground(Color.WHITE);
    title.setFont(new Font("Segoe UI", Font.BOLD, 20));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    sidebar.add(Box.createVerticalStrut(25));
    sidebar.add(title);
    sidebar.add(Box.createVerticalStrut(30));

    // ===== MENU =====
    sidebar.add(createSidebarButton("Dashboard", () ->
            cardLayout.show(contentPanel, "dashboard")
    ));

    sidebar.add(createSidebarButton("Tambah Transaksi", () -> {
        new TransaksiForm(this).setVisible(true);
    }));

    sidebar.add(createSidebarButton("Laporan", () -> {
        new LaporanForm(
            listTransaksi,
            saldo,
            totalMasuk,
            totalKeluar
        ).setVisible(true);
    }));

    sidebar.add(createSidebarButton("Creator", () ->
            cardLayout.show(contentPanel, "creator")
    ));

    sidebar.add(Box.createVerticalGlue()); // ⬇️ dorong logout ke bawah

    // ===== LOGOUT =====
    sidebar.add(new JSeparator());
    sidebar.add(Box.createVerticalStrut(10));

    sidebar.add(createSidebarButton("Logout", () -> {
        dispose();
        new LoginForm().setVisible(true);
    }));

    sidebar.add(Box.createVerticalStrut(15));

    add(sidebar, BorderLayout.WEST);
}



    private JButton createMenuButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(60, 63, 65));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addActionListener(e -> action.run());

    return btn;
}
    private JButton createSidebarButton(String text, Runnable action) {
    JButton btn = new JButton(text);
    btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    btn.setPreferredSize(new Dimension(200, 45));
    btn.setAlignmentX(Component.CENTER_ALIGNMENT);

    btn.setFocusPainted(false);
    btn.setBackground(new Color(60, 63, 65));
    btn.setForeground(Color.WHITE);
    btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

    // Hover effect
    btn.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent e) {
            btn.setBackground(new Color(75, 110, 175));
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent e) {
            btn.setBackground(new Color(60, 63, 65));
        }
    });

    btn.addActionListener(e -> action.run());
    return btn;
}

    
    private void editTransaksi() {
    int row = table.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this,
                "Pilih transaksi yang ingin diedit!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    Transaksi t = new Transaksi(
            tableModel.getValueAt(row, 0).toString(),
            tableModel.getValueAt(row, 1).toString(),
            tableModel.getValueAt(row, 2).toString(),
            tableModel.getValueAt(row, 3).toString(),
            Double.parseDouble(tableModel.getValueAt(row, 4).toString())
    );

    TransaksiForm form = new TransaksiForm(this, t, row);
    form.setVisible(true);
}

    
    private void hapusTransaksi() {

    int row = table.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this,
                "Pilih transaksi yang ingin dihapus!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus transaksi ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) return;

    // Ambil data dari list (LEBIH AMAN)
    Transaksi t = listTransaksi.get(row);
    double jumlah = t.getJumlah();
    String jenis = t.getJenis();

    // LOGIKA PEMBALIKAN SALDO
    if (jenis.equalsIgnoreCase("Pemasukan")) {
        totalMasuk -= jumlah;
        saldo -= jumlah;
    } else if (jenis.equalsIgnoreCase("Pengeluaran")) {
        totalKeluar -= jumlah;
        saldo += jumlah;
    }

    // Update label
    lblSaldo.setText(formatRupiah(saldo));
    lblMasuk.setText(formatRupiah(totalMasuk));
    lblKeluar.setText(formatRupiah(totalKeluar));

    // 🔥 HAPUS DATA
    listTransaksi.remove(row);        // hapus dari list
    tableModel.removeRow(row);        // hapus dari tabel
    util.FileUtil.save(listTransaksi); // simpan ulang ke file
}





    private void initContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createTambahPanel(), "tambah");
        contentPanel.add(createLaporanPanel(), "laporan");
        contentPanel.add(createCreatorPanel(), "creator");


        add(contentPanel, BorderLayout.CENTER);
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);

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
    private void updateSaldo() {
        totalMasuk = 0;
        totalKeluar = 0;

        for (Transaksi t : listTransaksi) {
            if (t.getJenis().equalsIgnoreCase("Pemasukan")) {
                totalMasuk += t.getJumlah();
            } else {
                totalKeluar += t.getJumlah();
        }
    }

    saldo = totalMasuk - totalKeluar;

    lblSaldo.setText(formatRupiah(saldo));
    lblMasuk.setText(formatRupiah(totalMasuk));
    lblKeluar.setText(formatRupiah(totalKeluar));
}



    
    private JPanel createDashboardPanel() {
        dashboardPanel = new JPanel(new BorderLayout(15, 15));
        dashboardPanel.setBackground(new Color(245, 246, 250));
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initCards(dashboardPanel);

        table = new JTable();
        initTable();

        JScrollPane scrollPane = new JScrollPane(table);
        dashboardPanel.add(scrollPane, BorderLayout.CENTER);

        // ===== PANEL TOMBOL =====
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnEdit = new JButton("Edit Transaksi");
        JButton btnHapus = new JButton("Hapus Transaksi");

        btnEdit.addActionListener(e -> editTransaksi());
        btnHapus.addActionListener(e -> hapusTransaksi());

            bottomPanel.add(btnEdit);
            bottomPanel.add(btnHapus);

        dashboardPanel.add(bottomPanel, BorderLayout.SOUTH);

    return dashboardPanel;
}
    
    private JPanel createCreatorPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(new Color(245, 246, 250));
    panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    JLabel title = new JLabel("Creator Application", JLabel.CENTER);
    title.setFont(new Font("Segoe UI", Font.BOLD, 24));
    panel.add(title, BorderLayout.NORTH);

    JPanel cardWrapper = new JPanel(new GridLayout(1, 1));
    cardWrapper.setOpaque(false);

    // ===== CARD CREATOR =====
    JPanel card = new JPanel();
    card.setBackground(Color.WHITE);
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
    ));

    JLabel lblNama = new JLabel("Nama Developer : Alfreza Routya Faizan, Abdul Hanif, Verrel Aulia Rahman");
    JLabel lblApp = new JLabel("Aplikasi        : Sistem Keuangan Pribadi");
    JLabel lblVersi = new JLabel("Versi         : 1.0");
    JLabel lblTech = new JLabel("Teknologi      : Java Swing");
    JLabel lblYear = new JLabel("Tahun          : 2025");

    Font f = new Font("Segoe UI", Font.PLAIN, 16);
    lblNama.setFont(f);
    lblApp.setFont(f);
    lblVersi.setFont(f);
    lblTech.setFont(f);
    lblYear.setFont(f);

    lblNama.setAlignmentX(Component.LEFT_ALIGNMENT);
    lblApp.setAlignmentX(Component.LEFT_ALIGNMENT);
    lblVersi.setAlignmentX(Component.LEFT_ALIGNMENT);
    lblTech.setAlignmentX(Component.LEFT_ALIGNMENT);
    lblYear.setAlignmentX(Component.LEFT_ALIGNMENT);

    card.add(lblNama);
    card.add(Box.createVerticalStrut(10));
    card.add(lblApp);
    card.add(Box.createVerticalStrut(10));
    card.add(lblVersi);
    card.add(Box.createVerticalStrut(10));
    card.add(lblTech);
    card.add(Box.createVerticalStrut(10));
    card.add(lblYear);

    cardWrapper.add(card);
    panel.add(cardWrapper, BorderLayout.CENTER);

    return panel;
}

    private void initCards(JPanel parent) {
        JPanel cardPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        cardPanel.setOpaque(false);

        lblSaldo = createCard("Saldo", "Rp 0", new Color(52, 152, 219));
        lblMasuk = createCard("Pemasukan", "Rp 0", new Color(46, 204, 113));
        lblKeluar = createCard("Pengeluaran", "Rp 0", new Color(231, 76, 60));

        cardPanel.add(lblSaldo.getParent());
        cardPanel.add(lblMasuk.getParent());
        cardPanel.add(lblKeluar.getParent());

        parent.add(cardPanel, BorderLayout.NORTH);
    }

    private JLabel createCard(String title, String value, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblValue = new JLabel(value);
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 22));

        card.add(lblTitle);
        card.add(lblValue);

        return lblValue;
    }

    private void initTable() {
        String[] col = {"Tanggal", "Keterangan", "Kategori", "Jenis", "Jumlah"};
            tableModel = new DefaultTableModel(col, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table.setModel(tableModel);

        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(230, 230, 230));
        table.getTableHeader().setForeground(Color.BLACK);
    }
    
    private void hitungUlangSaldo() {
    double masuk = 0;
    double keluar = 0;

    for (int i = 0; i < tableModel.getRowCount(); i++) {
        String jenis = tableModel.getValueAt(i, 3).toString();
        double jumlah = Double.parseDouble(tableModel.getValueAt(i, 4).toString());

        if (jenis.equalsIgnoreCase("Pemasukan")) {
            masuk += jumlah;
        } else {
            keluar += jumlah;
        }
    }

    double saldo = masuk - keluar;

    lblMasuk.setText("Rp " + masuk);
    lblKeluar.setText("Rp " + keluar);
    lblSaldo.setText("Rp " + saldo);
}



    private JPanel createTambahPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 246, 250));

        JLabel lbl = new JLabel("Form Tambah Transaksi", JLabel.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        panel.add(lbl, BorderLayout.CENTER);
        return panel;
    }


    private JPanel createLaporanPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 246, 250));

        JLabel lbl = new JLabel("Halaman Laporan", JLabel.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        panel.add(lbl, BorderLayout.CENTER);
        return panel;
    }


@Override
public void onTransaksiSaved(Transaksi transaksi) {
    
    listTransaksi.add(transaksi);
    util.FileUtil.save(listTransaksi);

    // 1. Tambah ke tabel
    tableModel.addRow(new Object[]{
            transaksi.getTanggal(),
            transaksi.getKeterangan(),
            transaksi.getKategori(),
            transaksi.getJenis(),
            transaksi.getJumlah()
    });

    double jumlah = transaksi.getJumlah();

    // 2. LOGIKA KEUANGAN
    if (transaksi.getJenis().equalsIgnoreCase("Pemasukan")) {
        totalMasuk += jumlah;
        saldo += jumlah;
    } else if (transaksi.getJenis().equalsIgnoreCase("Pengeluaran")) {
        totalKeluar += jumlah;
        saldo -= jumlah;
    }

    // 3. Update tampilan label
    lblSaldo.setText(formatRupiah(saldo));
    lblMasuk.setText(formatRupiah(totalMasuk));
    lblKeluar.setText(formatRupiah(totalKeluar));
}
    private String formatRupiah(double value) {
    return "Rp " + String.format("%,.0f", value).replace(',', '.');
    
    
    
}
 
    @Override
    public void onTransaksiUpdated(Transaksi t, int row) {

    tableModel.setValueAt(t.getTanggal(), row, 0);
    tableModel.setValueAt(t.getKeterangan(), row, 1);
    tableModel.setValueAt(t.getKategori(), row, 2);
    tableModel.setValueAt(t.getJenis(), row, 3);
    tableModel.setValueAt(t.getJumlah(), row, 4);

    hitungUlangSaldo();
}
   

}
