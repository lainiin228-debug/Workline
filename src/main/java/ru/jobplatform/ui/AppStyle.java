package ru.jobplatform.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.*;

/** Shared colors, typography, and component styling for the desktop UI. */
public final class AppStyle {
    public static final Color BACKGROUND = new Color(244, 247, 251);
    public static final Color SURFACE = Color.WHITE;
    public static final Color NAVY = new Color(15, 23, 42);
    public static final Color INK = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color BLUE = new Color(29, 78, 216);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color ROW = new Color(248, 250, 252);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 28);

    private AppStyle() { }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Use Swing's default look and feel if the system one is unavailable.
        }
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("Button.font", BODY);
    }

    public static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBorder(new CompoundBorder(
                new LineBorder(primary ? BLUE : new Color(203, 213, 225), 1),
                new EmptyBorder(9, 15, 9, 15)));
        button.setBackground(primary ? BLUE : SURFACE);
        button.setForeground(primary ? Color.WHITE : INK);
        return button;
    }

    public static JToggleButton navigationButton(String text) {
        JToggleButton button = new JToggleButton(text);
        button.setUI(new BasicToggleButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1), new EmptyBorder(9, 18, 9, 18)));
        button.setBackground(SURFACE);
        button.setForeground(INK);
        return button;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setFont(BODY);
        table.setForeground(INK);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(LABEL);
        table.getTableHeader().setForeground(new Color(71, 85, 105));
        table.getTableHeader().setBackground(ROW);
        table.getTableHeader().setPreferredSize(new Dimension(1, 38));
    }

    public static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SURFACE);
        panel.setBorder(new LineBorder(BORDER));
        return panel;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(TITLE);
        return label;
    }
}
