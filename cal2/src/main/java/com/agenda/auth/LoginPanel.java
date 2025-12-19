package com.agenda.auth;

import com.agenda.service.UserService;
import com.agenda.view.ModernUI;

import javax.swing.*;
import java.awt.*;

public class LoginPanel {
    private final JPanel panel;
    private final JTextField emailField = new JTextField(25);
    private final JPasswordField passField = new JPasswordField(25);

    public LoginPanel(UserService svc) {
        panel = new JPanel(new BorderLayout());
        panel.setBackground(ModernUI.WINDOW_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Titre
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        
        JLabel title = new JLabel("🔐 Connexion");
        ModernUI.styleTitleLabel(title);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Connectez-vous à votre compte");
        ModernUI.styleSubtitleLabel(subtitle);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);
        
        // Formulaire
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernUI.OUTLINE),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        form.setBackground(ModernUI.CARD_BG);
        
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(12, 12, 12, 12);
        c.anchor = GridBagConstraints.WEST;
        
        // Email
        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        JLabel emailLabel = new JLabel("📧 Email:");
        emailLabel.setFont(ModernUI.FONT_BOLD);
        emailLabel.setForeground(ModernUI.PRIMARY_TEXT);
        form.add(emailLabel, c);
        
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        ModernUI.styleInputField(emailField);
        form.add(emailField, c);
        
        // Mot de passe
        c.gridx = 0; c.gridy = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        JLabel passLabel = new JLabel("🔑 Mot de passe:");
        passLabel.setFont(ModernUI.FONT_BOLD);
        passLabel.setForeground(ModernUI.PRIMARY_TEXT);
        form.add(passLabel, c);
        
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        ModernUI.styleInputField(passField);
        form.add(passField, c);
        
        // Assemblage
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(titlePanel, BorderLayout.NORTH);
        centerPanel.add(form, BorderLayout.CENTER);
        
        panel.add(centerPanel, BorderLayout.CENTER);
    }

    public JPanel getPanel() { return panel; }
    public String getEmail() { return emailField.getText().trim(); }
    public String getPassword() { return new String(passField.getPassword()); }
}
