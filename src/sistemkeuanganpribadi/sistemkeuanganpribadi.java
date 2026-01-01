package sistemkeuanganpribadi;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import ui.LoginForm;

public class sistemkeuanganpribadi {

    public static void main(String[] args) {

        /* Gunakan Look and Feel modern (Nimbus) */
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException |
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.out.println("Gagal load LookAndFeel");
        }

        /* Jalankan aplikasi di Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
