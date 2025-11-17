import javax.swing.*;

public class HouseRentingSystemLauncher {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            // Launch the cleaned main UI
            HouseRentingSystem app = new HouseRentingSystem();
            app.setLocationRelativeTo(null);
            app.setVisible(true);
        });
    }
}
