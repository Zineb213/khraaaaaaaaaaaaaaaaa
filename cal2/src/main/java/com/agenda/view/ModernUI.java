package com.agenda.view;

import javax.swing.*;
import java.awt.*;

/**
 * Centralise a few colors and helpers so every panel can share the same look & feel
 * without duplicating styling code.
 */
public final class ModernUI {
    public static final Color WINDOW_BG = new Color(244, 247, 252);
    public static final Color CARD_BG = new Color(255, 255, 255);
    public static final Color PRIMARY_TEXT = new Color(34, 47, 63);
    public static final Color MUTED_TEXT = new Color(123, 139, 162);
    public static final Color ACCENT_GREEN = new Color(76, 175, 80); // conserve les créneaux verts
    public static final Color ACCENT_DARK = new Color(46, 125, 50);
    public static final Color OUTLINE = new Color(225, 232, 240);
    public static final Color NEUTRAL_BG = new Color(248, 250, 252);
    public static final Color DANGER = new Color(229, 57, 53);

    private ModernUI() {}

    // Central font family & sizes (Windows-friendly default)
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_REGULAR = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_LARGE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 28);

    public static void stylePrimaryButton(AbstractButton button) {
        button.setBackground(ACCENT_GREEN);
        button.setForeground(Color.WHITE);
        button.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(12, 26, 12, 26));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleGhostButton(AbstractButton button) {
        button.setBackground(new Color(255, 255, 255, 40));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 120), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleOutlineButton(AbstractButton button) {
        button.setBackground(CARD_BG);
        button.setForeground(PRIMARY_TEXT);
        button.setFont(FONT_BOLD);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OUTLINE),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleDangerButton(AbstractButton button) {
        button.setBackground(DANGER);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleInputField(JComponent component) {
        component.setFont(FONT_REGULAR);
        component.setBackground(NEUTRAL_BG);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OUTLINE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    // Helpers for labels and titles to ensure visual uniformity
    public static void styleTitleLabel(JLabel lbl) {
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(PRIMARY_TEXT);
    }

    public static void styleSubtitleLabel(JLabel lbl) {
        lbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 15));
        lbl.setForeground(MUTED_TEXT);
    }

    public static void styleDateLabel(JLabel lbl) {
        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        lbl.setForeground(new Color(255, 255, 255, 230));
    }

    public static void styleHeaderCellLabel(JLabel lbl) {
        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        lbl.setForeground(Color.WHITE);
    }

    public static void styleSmallHeaderLabel(JLabel lbl) {
        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        lbl.setForeground(PRIMARY_TEXT);
    }

    public static void styleStatusLabel(JLabel lbl) {
        lbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lbl.setForeground(MUTED_TEXT);
        lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    public static JPanel createInfoChip(String emoji, String title, String subtitle) {
        JPanel chip = new JPanel();
        chip.setBackground(new Color(255, 255, 255, 180));
        chip.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        chip.setLayout(new BoxLayout(chip, BoxLayout.Y_AXIS));
        chip.setOpaque(true);

        JLabel titleLabel = new JLabel(emoji + " " + title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(PRIMARY_TEXT);

        JLabel subtitleLabel = new JLabel("<html><span style='color:#7B8BA2;'>" + subtitle + "</span></html>");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        chip.add(titleLabel);
        chip.add(Box.createVerticalStrut(4));
        chip.add(subtitleLabel);
        return chip;
    }
}

