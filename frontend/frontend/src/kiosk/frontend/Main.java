package kiosk.frontend;

import javax.swing.SwingUtilities;

/** Starts the Syntax Bandits Cafe kiosk. */
public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new CafeFrame().setVisible(true));
    }
}
