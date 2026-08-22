package com.campusclub;

import com.campusclub.ui.LoginFrame;
import com.campusclub.ui.UITheme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UITheme.install();
            new LoginFrame().setVisible(true);
        });
    }
}
