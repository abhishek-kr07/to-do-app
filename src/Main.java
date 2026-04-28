import ui.MainFrame;

import javax.swing.*;
import java.awt.Color;

/**
 * Main — application entry point.
 *
 * Sets the Nimbus Look-and-Feel for a modern cross-platform appearance,
 * then launches the MainFrame on the Event Dispatch Thread (EDT).
 *
 * Compile:
 *   javac -d out src/model/*.java src/manager/*.java src/ui/*.java src/Main.java
 *
 * Run:
 *   java -cp out Main
 */
public class Main {

    public static void main(String[] args) {

        // ── Apply Nimbus Look & Feel ─────────────────────────────────────
        try {
            for (UIManager.LookAndFeelInfo lf : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(lf.getName())) {
                    UIManager.setLookAndFeel(lf.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Fall back to default system L&F — not critical
            System.err.println("Nimbus L&F unavailable, using system default.");
        }

        // ── Override key Nimbus tokens for dark theme compatibility ──────
        UIManager.put("control",          new Color(28, 28, 45));
        UIManager.put("info",             new Color(28, 28, 45));
        UIManager.put("nimbusBase",       new Color(18, 18, 30));
        UIManager.put("nimbusBlueGrey",   new Color(50, 50, 75));
        UIManager.put("nimbusLightBackground", new Color(18, 18, 30));
        UIManager.put("text",             new Color(230, 230, 240));
        UIManager.put("nimbusFocus",      new Color(108, 92, 231));
        UIManager.put("OptionPane.background",  new Color(28, 28, 45));
        UIManager.put("Panel.background",       new Color(28, 28, 45));

        // ── Launch on EDT ────────────────────────────────────────────────
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
