package ui;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginForm() {
        setTitle("Login - Sistem Keuangan Pribadi");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new GradientPanel());
        setLayout(new GridBagLayout());

        initUI();
    }

    private void initUI() {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(360, 420));
        card.setBackground(Color.WHITE);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblIcon = new JLabel();
        lblIcon.setHorizontalAlignment(JLabel.CENTER);

        ImageIcon icon = new ImageIcon(
        getClass().getResource("/resources/Icons/iconhane1.png")
        );

        Image img = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        lblIcon.setIcon(new ImageIcon(img));


        gbc.gridy = 0;
        card.add(lblIcon, gbc);

        JLabel lblTitle = new JLabel("Aplikasi Keuangan Pribadi", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(52, 73, 94));

        gbc.gridy++;
        card.add(lblTitle, gbc);

        JLabel lblSub = new JLabel("Silakan login untuk melanjutkan", JLabel.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(Color.GRAY);

        gbc.gridy++;
        card.add(lblSub, gbc);

        gbc.gridy++;
        card.add(new JLabel("Username"), gbc);

        txtUsername = new JTextField();
        styleField(txtUsername);
        gbc.gridy++;
        card.add(txtUsername, gbc);

        gbc.gridy++;
        card.add(new JLabel("Password"), gbc);

        txtPassword = new JPasswordField();
        styleField(txtPassword);
        gbc.gridy++;
        card.add(txtPassword, gbc);

        btnLogin = new JButton("LOGIN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(52, 152, 219));
        btnLogin.setForeground(Color.BLUE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btnLogin.setBackground(new Color(52, 152, 219));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btnLogin.setBackground(new Color(52, 152, 219));
            }
        });
        getRootPane().setDefaultButton(btnLogin);


        btnLogin.addActionListener(e -> loginAction());

        gbc.gridy++;
        gbc.insets = new Insets(20, 8, 8, 8);
        card.add(btnLogin, gbc);

        add(card);
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
    }

    private void loginAction() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());

        if (user.equals("admin") && pass.equals("123")) {
            JOptionPane.showMessageDialog(this, "Login berhasil");
            new MainForm().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Username atau password salah",
                    "Login gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /* PANEL GRADIENT */
    class GradientPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(44, 62, 80),
                    getWidth(), getHeight(), new Color(52, 152, 219)
            );
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
