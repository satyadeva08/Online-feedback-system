import javax.swing.*;

public class Main {
    public static void main(String[] args) throws Exception {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UITheme.applyGlobalDefaults();
        Database.init();
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
