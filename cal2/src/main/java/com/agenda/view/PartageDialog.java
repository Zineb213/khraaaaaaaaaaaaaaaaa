package com.agenda.view;

import com.agenda.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartageDialog extends JDialog {
    private final List<JCheckBox> boxes = new ArrayList<>();
    private final Map<JCheckBox, User> userMap = new HashMap<>(); // Mapping checkbox -> User
    private boolean valide = false;

    // Constructeur avec List<User>
    public PartageDialog(JFrame parent, List<User> utilisateurs) {
        super(parent, "🔗 Partager l'événement", true);
        setSize(420, 450);
        setLocationRelativeTo(parent);
        setResizable(false);
        initDialog(utilisateurs);
    }
    
    // Constructeur de compatibilité avec List<String>
    // Note: Java ne peut pas distinguer List<User> et List<String> à cause de l'érasure de type
    // Solution: utiliser Object et vérifier le type à l'exécution
    @SuppressWarnings("unchecked")
    public PartageDialog(JFrame parent, Object userList) {
        super(parent, "🔗 Partager l'événement", true);
        setSize(420, 450);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        List<User> utilisateurs;
        if (userList instanceof List) {
            List<?> list = (List<?>) userList;
            if (!list.isEmpty() && list.get(0) instanceof User) {
                // C'est une List<User>
                utilisateurs = (List<User>) userList;
            } else {
                // C'est probablement une List<String>
                com.agenda.service.UserService userService = new com.agenda.service.UserService();
                utilisateurs = new ArrayList<>();
                for (Object item : list) {
                    if (item instanceof String) {
                        User u = userService.findByName((String) item);
                        if (u != null) utilisateurs.add(u);
                    }
                }
            }
        } else {
            utilisateurs = new ArrayList<>();
        }
        
        initDialog(utilisateurs);
    }
    
    private void initDialog(List<User> utilisateurs) {
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(ModernUI.WINDOW_BG);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titre
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        
        JLabel title = new JLabel("Sélectionnez les utilisateurs");
        ModernUI.styleSubtitleLabel(title);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(title);
        main.add(titlePanel, BorderLayout.NORTH);

        // Liste des utilisateurs avec checkboxes
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(ModernUI.CARD_BG);
        listPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernUI.OUTLINE),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        if (utilisateurs.isEmpty()) {
            JLabel noUsersLabel = new JLabel("Aucun utilisateur disponible");
            noUsersLabel.setFont(ModernUI.FONT_REGULAR);
            noUsersLabel.setForeground(ModernUI.MUTED_TEXT);
            noUsersLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            listPanel.add(noUsersLabel);
        } else {
            for (User u : utilisateurs) {
                JCheckBox cb = new JCheckBox(u.nom + " (" + u.email + ")");
                cb.setFont(ModernUI.FONT_REGULAR);
                cb.setForeground(ModernUI.PRIMARY_TEXT);
                cb.setBackground(ModernUI.CARD_BG);
                cb.setOpaque(false);
                cb.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                boxes.add(cb);
                userMap.put(cb, u);
                listPanel.add(cb);
            }
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createLineBorder(ModernUI.OUTLINE));
        scroll.getViewport().setBackground(ModernUI.CARD_BG);
        scroll.setPreferredSize(new Dimension(380, 280));
        main.add(scroll, BorderLayout.CENTER);

        // Boutons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(ModernUI.WINDOW_BG);
        
        JButton ok = new JButton("✅ Partager");
        ModernUI.stylePrimaryButton(ok);
        ok.addActionListener(e -> {
            valide = true;
            dispose();
        });
        
        JButton ann = new JButton("✕ Annuler");
        ModernUI.styleOutlineButton(ann);
        ann.addActionListener(e -> dispose());
        
        btnPanel.add(ann);
        btnPanel.add(ok);

        main.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(main);
    }

    // Retourne les IDs des utilisateurs sélectionnés
    public List<Integer> getSelectedUserIds() {
        List<Integer> sel = new ArrayList<>();
        for (JCheckBox cb : boxes) {
            if (cb.isSelected() && userMap.containsKey(cb)) {
                sel.add(userMap.get(cb).id);
            }
        }
        return sel;
    }
    
    // Retourne les noms des utilisateurs sélectionnés (pour compatibilité)
    public List<String> getSelectedUsers() {
        List<String> sel = new ArrayList<>();
        for (JCheckBox cb : boxes) {
            if (cb.isSelected() && userMap.containsKey(cb)) {
                sel.add(userMap.get(cb).nom);
            }
        }
        return sel;
    }

    public boolean estValide() {
        return valide;
    }
}
