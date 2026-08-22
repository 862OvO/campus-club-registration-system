package com.campusclub.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.util.Enumeration;

public final class UITheme {
    public static final Color BACKGROUND = new Color(246, 248, 251);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(37, 91, 155);
    public static final Color PRIMARY_DARK = new Color(27, 70, 123);
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(92, 105, 121);
    public static final Color BORDER = new Color(218, 224, 232);
    public static final Color SELECTION = new Color(221, 235, 250);

    private UITheme() {
    }

    public static void install() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException ignored) {
            // Fall back to the platform look and feel.
        }

        FontUIResource font = new FontUIResource(new Font("Microsoft YaHei UI", Font.PLAIN, 14));
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, font);
            }
        }

        UIManager.put("control", SURFACE);
        UIManager.put("info", SURFACE);
        UIManager.put("nimbusBase", PRIMARY);
        UIManager.put("nimbusFocus", PRIMARY);
        UIManager.put("nimbusLightBackground", SURFACE);
        UIManager.put("text", TEXT);
        UIManager.put("Table.alternateRowColor", new Color(250, 251, 253));
    }

    public static void stylePrimaryButton(JButton button) {
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_DARK),
                BorderFactory.createEmptyBorder(7, 18, 7, 18)
        ));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setBackground(SURFACE);
        button.setForeground(TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));
    }

    public static void styleField(JComponent component) {
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
    }
}
