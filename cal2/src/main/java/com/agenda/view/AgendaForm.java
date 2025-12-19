package com.agenda.view;

import com.agenda.model.Agenda;
import com.agenda.service.UserService;
import com.agenda.model.User;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;

public class AgendaForm extends JDialog {
    // Utilisateur connecté (passé en paramètre)
    private User currentUser;
    
    private JTextField titreField;
    private JComboBox<String> heureCombo;
    private JTextArea descriptionArea;
    private JList<String> shareList;
    private JSpinner dateSpinner;
    private JComboBox<String> responsableCombo;
    private DefaultListModel<String> participantsListModel;
    private JList<String> participantsList;
    private JComboBox<String> participantCombo;
    private boolean valide = false;
    private boolean modeEdition = false;
    private Agenda evenementOriginal;
    private boolean supprime = false;

    // Heures disponibles de 08:00 à 20:00
    private static final String[] HEURES = {
        "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
        "11:00", "11:30", "12:00", "12:30", "13:00", "13:30",
        "14:00", "14:30", "15:00", "15:30", "16:00", "16:30",
        "17:00", "17:30", "18:00", "18:30", "19:00", "19:30", "20:00"
    };

    // Constructeur pour AJOUTER un événement
    public AgendaForm(JFrame parent, User currentUser) {
        this(parent, null, currentUser);
    }

    // Constructeur pour AJOUTER un événement en pré-remplissant date et heure
    public AgendaForm(JFrame parent, java.time.LocalDate date, String heure, User currentUser) {
        this(parent, (Agenda) null, currentUser);
        if (date != null) {
            java.util.Date d = java.util.Date.from(date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
            dateSpinner.setValue(d);
        }
        if (heure != null && !heure.isEmpty()) {
            heureCombo.setSelectedItem(heure);
        }
    }

    // Constructeur pour ÉDITER un événement
    public AgendaForm(JFrame parent, Agenda evenement, User currentUser) {
        super(parent, evenement == null ? "Ajouter un événement" : "Modifier l'événement", true);
        this.evenementOriginal = evenement;
        this.modeEdition = (evenement != null);
        this.currentUser = currentUser;

        setSize(600, 650);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        // Panel principal avec fond
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(ModernUI.WINDOW_BG);
        mainPanel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // TITRE STYLISÉ EN HAUT
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(ModernUI.CARD_BG);
        titlePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.OUTLINE),
                new EmptyBorder(16, 20, 16, 20)
        ));

        JLabel titreDialog = new JLabel(modeEdition ? "📝 Modifier l'événement" : "➕ Nouveau rendez-vous");
        ModernUI.styleTitleLabel(titreDialog);
        titreDialog.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sousTitre = new JLabel(modeEdition ? "Actualisez les informations tout en gardant vos créneaux verts cohérents."
            : "Planifiez un créneau et gardez la même identité visuelle.");
        ModernUI.styleSubtitleLabel(sousTitre);
        sousTitre.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titreDialog);
        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(sousTitre);

        // FORMULAIRE
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ModernUI.CARD_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernUI.OUTLINE, 1),
            new EmptyBorder(18, 18, 18, 18)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Titre
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel lblTitre = createFormLabel("📋 INTITULÉ * :");
        formPanel.add(lblTitre, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        titreField = new JTextField();
        ModernUI.styleInputField(titreField);
        formPanel.add(titreField, gbc);

        // Date
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblDate = createFormLabel("📅 DATE * :");
        formPanel.add(lblDate, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        styleDateSpinner();
        formPanel.add(dateSpinner, gbc);

        // Heure
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel lblHeure = createFormLabel("🕒 HEURE * :");
        formPanel.add(lblHeure, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        heureCombo = new JComboBox<>(HEURES);
        heureCombo.setEditable(true); // Permettre saisie libre d'une heure
        ModernUI.styleInputField(heureCombo);
        formPanel.add(heureCombo, gbc);

        // Responsable (sélection parmi les admins)
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel lblResponsable = createFormLabel("👤 RESPONSABLE * :");
        formPanel.add(lblResponsable, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        responsableCombo = new JComboBox<>(buildResponsableOptions());
        ModernUI.styleInputField(responsableCombo);
        // Pré-sélectionner l'utilisateur courant
        if (currentUser != null) {
            responsableCombo.setSelectedItem(currentUser.nom);
        }
        formPanel.add(responsableCombo, gbc);

        // Participants (interface moderne)
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblParticipants = createFormLabel("👥 PARTICIPANTS :");
        formPanel.add(lblParticipants, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        JPanel participantsPanel = new JPanel(new BorderLayout(5, 5));
        participantsPanel.setBackground(ModernUI.CARD_BG);
        participantsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.OUTLINE),
                new EmptyBorder(12, 12, 12, 12)
        ));
        
        // Champ de saisie + bouton ajouter
        JPanel inputPanel = new JPanel(new BorderLayout(5, 0));
        inputPanel.setBackground(ModernUI.CARD_BG);

        // Liste déroulante des utilisateurs simples
        participantCombo = new JComboBox<>(buildParticipantOptions());
        ModernUI.styleInputField(participantCombo);

        JButton btnAjouterParticipant = new JButton("➕ Ajouter");
        ModernUI.stylePrimaryButton(btnAjouterParticipant);
        btnAjouterParticipant.setPreferredSize(new Dimension(120, 36));
        btnAjouterParticipant.setToolTipText("Ajouter ce participant à la liste");

        inputPanel.add(participantCombo, BorderLayout.CENTER);
        inputPanel.add(btnAjouterParticipant, BorderLayout.EAST);
        
        // Liste des participants
        participantsListModel = new DefaultListModel<>();
        participantsList = new JList<>(participantsListModel);
        participantsList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        participantsList.setBackground(ModernUI.NEUTRAL_BG);
        participantsList.setBorder(new EmptyBorder(6, 6, 6, 6));
        participantsList.setSelectionBackground(ModernUI.ACCENT_GREEN);
        participantsList.setSelectionForeground(Color.WHITE);
        participantsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane listScroll = new JScrollPane(participantsList);
        listScroll.setPreferredSize(new Dimension(250, 60));
        listScroll.setBorder(BorderFactory.createLineBorder(ModernUI.OUTLINE));
        listScroll.getViewport().setBackground(ModernUI.CARD_BG);
        
        // Bouton supprimer
        JButton btnSupprimerParticipant = new JButton("Retirer la sélection");
        ModernUI.styleDangerButton(btnSupprimerParticipant);
        btnSupprimerParticipant.setPreferredSize(new Dimension(170, 36));
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomPanel.setBackground(ModernUI.CARD_BG);
        bottomPanel.add(btnSupprimerParticipant);
        
        participantsPanel.add(inputPanel, BorderLayout.NORTH);
        participantsPanel.add(listScroll, BorderLayout.CENTER);
        participantsPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        // Actions des boutons participants
        btnAjouterParticipant.addActionListener(e -> {
            String nom = (String) participantCombo.getSelectedItem();
            if (nom != null && !nom.trim().isEmpty() && !participantsListModel.contains(nom)) {
                participantsListModel.addElement(nom);
                // Remettre à la première option (vide)
                participantCombo.setSelectedIndex(0);
            }
        });
        
        btnSupprimerParticipant.addActionListener(e -> {
            int selectedIndex = participantsList.getSelectedIndex();
            if (selectedIndex != -1) {
                participantsListModel.remove(selectedIndex);
            }
        });
        
        formPanel.add(participantsPanel, gbc);

        // PARTAGE - sélection des utilisateurs
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblShare = createFormLabel("🔗 PARTAGER AVEC :");
        formPanel.add(lblShare, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        DefaultListModel<String> shareModel = new DefaultListModel<>();
        UserService userService = new UserService();
        for (String name : userService.getAllNames()) {
            if (currentUser == null || !name.equalsIgnoreCase(currentUser.nom)) {
                shareModel.addElement(name);
            }
        }
        shareList = new JList<>(shareModel);
        shareList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        shareList.setVisibleRowCount(3);
        shareList.setBorder(new EmptyBorder(6,6,6,6));
        JScrollPane shareScroll = new JScrollPane(shareList);
        shareScroll.setPreferredSize(new Dimension(250, 70));
        shareScroll.setBorder(BorderFactory.createLineBorder(ModernUI.OUTLINE));
        formPanel.add(shareScroll, gbc);

        // Description (sous participants)
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weighty = 0;
        JLabel lblDesc = createFormLabel("📝 DESCRIPTION :");
        formPanel.add(lblDesc, gbc);

        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1;
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        ModernUI.styleInputField(descriptionArea);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(300, 100));
        descScroll.setBorder(BorderFactory.createLineBorder(ModernUI.OUTLINE));
        descScroll.getViewport().setBackground(ModernUI.CARD_BG);
        formPanel.add(descScroll, gbc);

        // Si mode édition, pré-remplir les champs
        if (modeEdition && evenement != null) {
            titreField.setText(evenement.getTitre());
            
            if (evenement.getDate() != null) {
                Date date = Date.from(evenement.getDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
                dateSpinner.setValue(date);
            }
            
            if (evenement.getHeure() != null && !evenement.getHeure().isEmpty()) {
                heureCombo.setSelectedItem(evenement.getHeure());
            }
            
            if (evenement.getResponsable() != null && !evenement.getResponsable().isEmpty()) {
                responsableCombo.setSelectedItem(evenement.getResponsable());
            }
            
            if (evenement.getDescription() != null) {
                descriptionArea.setText(evenement.getDescription());
            }
            
            // Charger les participants
            if (evenement.getParticipants() != null && !evenement.getParticipants().isEmpty()) {
                for (String participant : evenement.getParticipants()) {
                    participantsListModel.addElement(participant);
                }
            }
            // Charger partage
            if (evenement.getPartageAvec() != null && !evenement.getPartageAvec().isEmpty()) {
                ListModel<String> model = shareList.getModel();
                ArrayList<Integer> pv = evenement.getPartageAvec();
                java.util.List<Integer> selectedIdx = new ArrayList<>();
                for (int i = 0; i < model.getSize(); i++) {
                    String nm = model.getElementAt(i);
                    User u = userService.findByName(nm);
                    if (u != null && pv.contains(u.id)) selectedIdx.add(i);
                }
                int[] arr = selectedIdx.stream().mapToInt(Integer::intValue).toArray();
                shareList.setSelectedIndices(arr);
            }
        }

        // PANNEAU BOUTONS
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(ModernUI.WINDOW_BG);
        btnPanel.setBorder(new EmptyBorder(5, 0, 0, 0));

        if (modeEdition) {
            // Mode édition : Modifier, Supprimer, Annuler
            JButton btnModifier = new JButton("✔️ Valider");
            ModernUI.stylePrimaryButton(btnModifier);
            btnModifier.setPreferredSize(new Dimension(160, 40));
            btnModifier.addActionListener(e -> validerFormulaire());

            JButton btnSupprimer = new JButton("🗑️ Supprimer");
            ModernUI.styleDangerButton(btnSupprimer);
            btnSupprimer.setPreferredSize(new Dimension(160, 40));
            btnSupprimer.addActionListener(e -> {
                int choix = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment supprimer cet événement ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (choix == JOptionPane.YES_OPTION) {
                    supprime = true;
                    valide = true;
                    JOptionPane.showMessageDialog(
                        this,
                        "L'événement a été supprimé avec succès.",
                        "Suppression confirmée",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    dispose();
                }
            });

            JButton btnAnnuler = new JButton("✕ Annuler");
            ModernUI.styleOutlineButton(btnAnnuler);
            btnAnnuler.setPreferredSize(new Dimension(150, 40));
            btnAnnuler.addActionListener(e -> dispose());

            btnPanel.add(btnModifier);
            btnPanel.add(btnSupprimer);
            btnPanel.add(btnAnnuler);
        } else {
            // Mode ajout : Ajouter, Annuler
            JButton btnAjouter = new JButton("➕ Ajouter");
            ModernUI.stylePrimaryButton(btnAjouter);
            btnAjouter.setPreferredSize(new Dimension(160, 40));
            btnAjouter.addActionListener(e -> validerFormulaire());

            JButton btnAnnuler = new JButton("✕ Annuler");
            ModernUI.styleOutlineButton(btnAnnuler);
            btnAnnuler.setPreferredSize(new Dimension(150, 40));
            btnAnnuler.addActionListener(e -> dispose());

            btnPanel.add(btnAjouter);
            btnPanel.add(btnAnnuler);
        }

        // Assemblage
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private ComboBoxModel<String> buildResponsableOptions() {
        LinkedHashSet<String> responsables = new LinkedHashSet<>();
        UserService userService = new UserService();
        // Ajouter tous les utilisateurs comme responsables potentiels
        for (User u : userService.loadAll()) {
            responsables.add(u.nom);
        }
        // Si l'utilisateur courant n'est pas dans la liste, l'ajouter
        if (currentUser != null && !responsables.contains(currentUser.nom)) {
            responsables.add(currentUser.nom);
        }
        return new DefaultComboBoxModel<>(responsables.toArray(new String[0]));
    }

    private ComboBoxModel<String> buildParticipantOptions() {
        LinkedHashSet<String> participants = new LinkedHashSet<>();
        UserService userService = new UserService();

        // Ajouter une option vide au début
        participants.add("");

        // Ajouter seulement les utilisateurs avec rôle "user"
        for (User u : userService.loadAll()) {
            if ("user".equalsIgnoreCase(u.role)) {
                participants.add(u.nom);
            }
        }

        return new DefaultComboBoxModel<>(participants.toArray(new String[0]));
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(ModernUI.PRIMARY_TEXT);
        return label;
    }

    private void styleDateSpinner() {
        ModernUI.styleInputField(dateSpinner);
        if (dateSpinner.getEditor() instanceof JSpinner.DateEditor editor) {
            JFormattedTextField field = editor.getTextField();
            field.setBackground(ModernUI.NEUTRAL_BG);
            field.setBorder(BorderFactory.createEmptyBorder());
            field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }
    }

    private void resetValidationState() {
        ModernUI.styleInputField(titreField);
        styleDateSpinner();
        ModernUI.styleInputField(heureCombo);
        ModernUI.styleInputField(responsableCombo);
    }

    private Border createErrorBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.RED, 2),
                new EmptyBorder(6, 10, 6, 10)
        );
    }

    // Normalize différents formats d'heure en HH:mm (retourne null si invalide)
    private String normalizeHour(String raw) {
        if (raw == null) return null;
        String s = raw.trim().toLowerCase();
        s = s.replaceAll("\\s+", "");
        s = s.replace(',', ':');
        s = s.replace('h', ':');

        // Si format numérique compact comme 930 ou 0930
        if (s.matches("^\\d{3,4}$")) {
            try {
                int val = Integer.parseInt(s);
                int minutes = val % 100;
                int hours = val / 100;
                if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) return null;
                return String.format("%02d:%02d", hours, minutes);
            } catch (Exception ignored) {
                return null;
            }
        }

        // Si simple heure comme "9" -> 09:00
        if (s.matches("^\\d{1,2}$")) {
            try {
                int h = Integer.parseInt(s);
                if (h < 0 || h > 23) return null;
                return String.format("%02d:00", h);
            } catch (Exception ignored) { return null; }
        }

        // Assurer qu'il y a deux composants séparés par ':'
        if (!s.contains(":")) return null;
        String[] parts = s.split(":");
        if (parts.length != 2) return null;
        try {
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);
            if (h < 0 || h > 23 || m < 0 || m > 59) return null;
            return String.format("%02d:%02d", h, m);
        } catch (Exception ex) {
            return null;
        }
    }

    private void validerFormulaire() {
        // Réinitialiser les bordures
        resetValidationState();

        // Validation
        if (titreField.getText().trim().isEmpty()) {
            titreField.setBorder(createErrorBorder());
            JOptionPane.showMessageDialog(this, 
                "Le titre est obligatoire.", 
                "Erreur de validation", 
                JOptionPane.ERROR_MESSAGE);
            titreField.requestFocus();
            return;
        }

        // Validation et normalisation de l'heure (acceptation d'entrées libres)
        Object rawHeure = heureCombo.getSelectedItem();
        if (rawHeure == null || rawHeure.toString().trim().isEmpty()) {
            heureCombo.setBorder(createErrorBorder());
            JOptionPane.showMessageDialog(this,
                "L'heure est obligatoire.",
                "Erreur de validation",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        String inputHeure = rawHeure.toString().trim();
        String normalized = normalizeHour(inputHeure);
        if (normalized == null) {
            heureCombo.setBorder(createErrorBorder());
            JOptionPane.showMessageDialog(this,
                "Format d'heure invalide. Utilisez HH:mm (ex. 09:30) ou 9h30, 0930, 9.",
                "Erreur de validation",
                JOptionPane.ERROR_MESSAGE);
            // remettre le focus sur le composant modifiable
            SwingUtilities.invokeLater(() -> {
                Component editor = heureCombo.getEditor().getEditorComponent();
                if (editor instanceof JTextField) ((JTextField) editor).requestFocus();
            });
            return;
        }
        // remplacer l'affichage par la valeur normalisée
        heureCombo.setSelectedItem(normalized);
        
        if (responsableCombo.getSelectedItem() == null) {
            responsableCombo.setBorder(createErrorBorder());
            JOptionPane.showMessageDialog(this, 
                "Le responsable est obligatoire.", 
                "Erreur de validation", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Tout est valide
        valide = true;
        dispose();
        
        // Message de succès
        String message = modeEdition ? "Événement modifié avec succès !" : "Événement ajouté avec succès !";
        JOptionPane.showMessageDialog(getParent(), 
            message, 
            "Succès", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean estValide() {
        return valide;
    }

    public boolean estSupprime() {
        return supprime;
    }

    public Agenda getEvenement() {
        Agenda evt = modeEdition ? evenementOriginal : new Agenda();
        evt.setTitre(titreField.getText().trim());
        
        // Conversion de la date
        Date dateValue = (Date) dateSpinner.getValue();
        LocalDate localDate = dateValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        evt.setDate(localDate);
        
        evt.setHeure((String) heureCombo.getSelectedItem());
        evt.setDescription(descriptionArea.getText().trim());
        
        evt.setResponsable((String) responsableCombo.getSelectedItem());
        
        // Récupérer les participants depuis la liste
        ArrayList<String> participantsSelectionnes = new ArrayList<>();
        for (int i = 0; i < participantsListModel.getSize(); i++) {
            participantsSelectionnes.add(participantsListModel.getElementAt(i));
        }
        evt.setParticipants(participantsSelectionnes);
        // set createur id from selected responsable
        UserService us = new UserService();
        String selectedResponsable = (String) responsableCombo.getSelectedItem();
        User creator = us.findByName(selectedResponsable);
        if (creator != null) {
            evt.setCreateurId(creator.id);
        } else if (currentUser != null) {
            // Fallback à l'utilisateur courant
            evt.setCreateurId(currentUser.id);
        } else {
            evt.setCreateurId(1); // fallback
        }
        // partage_avec from selection
        java.util.List<String> sel = shareList.getSelectedValuesList();
        ArrayList<Integer> partageIds = new ArrayList<>();
        for (String sname : sel) {
            User u = us.findByName(sname);
            if (u != null) partageIds.add(u.id);
        }
        evt.setPartageAvec(partageIds);
        
        return evt;
    }
}
