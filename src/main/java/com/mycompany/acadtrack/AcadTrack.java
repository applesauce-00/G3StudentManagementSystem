package com.mycompany.acadtrack;

import com.mycompany.acadtrack.ui.UITheme;
import javax.swing.SwingUtilities;

public class AcadTrack {

    static {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
    }

    public static void main(String[] args) {
        UITheme.initDefaults();
        SwingUtilities.invokeLater(() -> {
            LandingPageGUI lp = new LandingPageGUI();
            lp.setVisible(true);
        });
    }
}
