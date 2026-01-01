package ui;

import javax.swing.*;
import java.awt.*;
import model.Transaksi;
import service.TransaksiListener;
import java.text.SimpleDateFormat;
import java.util.Date;


public class TransaksiForm extends JFrame {

    private JTextField txtTanggal, txtKeterangan, txtJumlah;
    private JComboBox<String> cbKategori, cbJenis;
    private JButton btnSimpan, btnBatal;
    private TransaksiListener listener;
    private int editRow = -1;
    private JSpinner spTanggal;



    public TransaksiForm(TransaksiListener listener) {
        this.listener = listener;

        setTitle("Transaksi - Sistem Keuangan Pribadi");
        setSize(600, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        setContentPane(new GradientPanel());
        setLayout(new BorderLayout());

        initUI();
    }
    
    public TransaksiForm(TransaksiListener listener, Transaksi t, int row) {
        this(listener);
        this.editRow = row;

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            spTanggal.setValue(sdf.parse(t.getTanggal()));
        } catch (Exception ignored) {}

        txtKeterangan.setText(t.getKeterangan());
        cbKategori.setSelectedItem(t.getKategori());
        cbJenis.setSelectedItem(t.getJenis());
        txtJumlah.setText(String.valueOf(t.getJumlah()));
}



private void initUI() {

    JPanel wrapper = new JPanel(new GridBagLayout());
    wrapper.setOpaque(false);

    JPanel cardPanel = new JPanel();
    cardPanel.setBackground(Color.WHITE);
    cardPanel.setPreferredSize(new Dimension(420, 460));
    cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
    cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

    JLabel lblTitle = new JLabel("TRANSAKSI KEUANGAN", JLabel.CENTER);
    lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

    cardPanel.add(lblTitle);
    cardPanel.add(Box.createVerticalStrut(20));

    cardPanel.add(createDateField("Tanggal"));
    cardPanel.add(createField("Keterangan", txtKeterangan = new JTextField()));
    cardPanel.add(createCombo("Kategori", cbKategori = new JComboBox<>(
            new String[]{"Gajian", "Makanan", "Transport", "Hiburan", "Lainnya"}
    )));
    cardPanel.add(createCombo("Jenis", cbJenis = new JComboBox<>(
            new String[]{"Pemasukan", "Pengeluaran"}
    )));
    cardPanel.add(createField("Jumlah", txtJumlah = new JTextField()));

    cardPanel.add(Box.createVerticalStrut(25));

    // ===== BUTTON PANEL =====
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
    btnPanel.setOpaque(false);
    btnPanel.setMaximumSize(new Dimension(420, 45));

    btnSimpan = new JButton("SIMPAN");
    btnBatal  = new JButton("BATAL");

    styleButton(btnSimpan, new Color(52, 152, 219));
    styleButton(btnBatal, new Color(52, 152, 219));

    // ✅ ACTION LISTENER DI SINI
btnSimpan.addActionListener(e -> {

    // ===== VALIDASI INPUT =====
    if (txtKeterangan.getText().trim().isEmpty()
            || txtJumlah.getText().trim().isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Harap mengisi data terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
        );
        return; // STOP proses simpan
    }

    // Validasi jumlah harus angka
    double jumlah;
    try {
        jumlah = Double.parseDouble(txtJumlah.getText());
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
                this,
                "Jumlah harus berupa angka!",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    // ===== PROSES SIMPAN =====
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    String tanggal = sdf.format((Date) spTanggal.getValue());

    Transaksi t = new Transaksi(
            tanggal,
            txtKeterangan.getText(),
            cbKategori.getSelectedItem().toString(),
            cbJenis.getSelectedItem().toString(),
            jumlah
    );

    if (listener != null) {
        if (editRow == -1) {
            listener.onTransaksiSaved(t);      // TAMBAH
        } else {
            listener.onTransaksiUpdated(t, editRow); // EDIT
        }
    }

    dispose();
});



    btnBatal.addActionListener(e -> dispose());

    btnPanel.add(btnSimpan);
    btnPanel.add(btnBatal);

    cardPanel.add(btnPanel);

    wrapper.add(cardPanel);
    add(wrapper, BorderLayout.CENTER);
}


    private void simpanTransaksi() {
        try {
            Transaksi t = new Transaksi(
                    txtTanggal.getText(),
                    txtKeterangan.getText(),
                    cbKategori.getSelectedItem().toString(),
                    cbJenis.getSelectedItem().toString(),
                    Double.parseDouble(txtJumlah.getText())
            );

            if (listener != null) {
                listener.onTransaksiSaved(t);
            }

            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Data tidak valid!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createField(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(420, 60));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(200, 30));

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCombo(String label, JComboBox<String> combo) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(420, 60));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setPreferredSize(new Dimension(200, 30));

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDateField(String label) {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.setOpaque(false);
    panel.setMaximumSize(new Dimension(420, 60));

    JLabel lbl = new JLabel(label);
    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    SpinnerDateModel model = new SpinnerDateModel();
    spTanggal = new JSpinner(model);

    JSpinner.DateEditor editor =
            new JSpinner.DateEditor(spTanggal, "yyyy-MM-dd");
    spTanggal.setEditor(editor);
    spTanggal.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    panel.add(lbl, BorderLayout.NORTH);
    panel.add(spTanggal, BorderLayout.CENTER);

    return panel;
}

    
    private void styleButton(JButton btn, Color bg) {
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(120, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ===== GRADIENT BACKGROUND =====
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(44, 62, 80),
                    getWidth(), getHeight(), new Color(52, 152, 219)
            );
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
