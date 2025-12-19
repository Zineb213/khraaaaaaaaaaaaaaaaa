package com.agenda.view;

import com.agenda.controller.AgendaController;
import com.agenda.model.Agenda;
import com.agenda.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.dnd.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;

public class MensuelPanel extends JPanel implements DropTargetListener {
    private final AgendaController controller;
    private final java.util.Map<LocalDate, JTextPane> zoneParDate = new java.util.HashMap<>();
    private Agenda selectedEvent;
    private int currentUserId = 0;
    private boolean visitorMode = false;
    private LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);

    public void setCurrentUserId(int id) { this.currentUserId = id; }
    public void setVisitorMode(boolean v) { this.visitorMode = v; }

    public MensuelPanel(AgendaController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(ModernUI.WINDOW_BG);

        // Header avec navigation et notifications
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // Zone principale du calendrier
        JPanel calendarPanel = new JPanel(new GridLayout(0, 7, 2, 2));
        calendarPanel.setBackground(ModernUI.WINDOW_BG);
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // En-têtes des jours
        String[] jours = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (String jour : jours) {
            JLabel label = new JLabel(jour, SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setForeground(ModernUI.PRIMARY_TEXT);
            label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            calendarPanel.add(label);
        }

        // Cases du calendrier (6 semaines × 7 jours = 42 cases)
        for (int i = 0; i < 42; i++) {
            JTextPane cell = createCalendarCell();
            calendarPanel.add(cell);
        }

        JScrollPane scrollPane = new JScrollPane(calendarPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(ModernUI.OUTLINE));
        add(scrollPane, BorderLayout.CENTER);

        // Activer le drop
        new DropTarget(this, this);

        actualiser();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ModernUI.CARD_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernUI.OUTLINE),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)));

        JButton prevButton = new JButton("←");
        JButton nextButton = new JButton("→");
        ModernUI.styleOutlineButton(prevButton);
        ModernUI.styleOutlineButton(nextButton);

        prevButton.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            actualiser();
        });

        nextButton.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            actualiser();
        });

        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        monthLabel.setForeground(ModernUI.PRIMARY_TEXT);

        header.add(prevButton, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextButton, BorderLayout.EAST);

        // Stocker la référence du label pour le mettre à jour
        header.putClientProperty("monthLabel", monthLabel);

        return header;
    }


    private JTextPane createCalendarCell() {
        JTextPane cell = new JTextPane();
        cell.setContentType("text/html");
        cell.setEditable(false);
        cell.setBackground(Color.WHITE);
        cell.setBorder(BorderFactory.createLineBorder(new Color(225, 232, 240)));
        cell.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        cell.setPreferredSize(new java.awt.Dimension(60, 60)); // Taille réduite pour chaque case
        cell.setMinimumSize(new java.awt.Dimension(55, 55));

        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                LocalDate date = (LocalDate) cell.getClientProperty("date");
                if (date == null) return;
                // Obtenir les événements du jour pour cette date
                java.util.List<Agenda> eventsAtDate = controller.getEvenementsDuJour(date);

                // Clic droit : comportement existant (menu contextuel pour un événement sélectionné)
                if (SwingUtilities.isRightMouseButton(e)) {
                    selectedEvent = findEventAtDate(date);
                    showContextMenu(cell, e, date);
                    return;
                }

                // Clic gauche simple : si cellule vide -> proposer d'ajouter, sinon afficher menu listant les événements
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                    Component root = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                    if (eventsAtDate == null || eventsAtDate.isEmpty()) {
                        if (visitorMode) {
                            JOptionPane.showMessageDialog(MensuelPanel.this, "Accès refusé : mode visiteur (lecture seule).", "Permission", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        if (root instanceof AgendaView view) {
                            int choix = JOptionPane.showConfirmDialog(MensuelPanel.this,
                                "Voulez-vous ajouter un événement le " + date + " ?",
                                "Ajouter un événement",
                                JOptionPane.YES_NO_OPTION);
                            if (choix == JOptionPane.YES_OPTION) {
                                AgendaForm form = new AgendaForm((JFrame) root, date, null, view.getCurrentUser());
                                form.setVisible(true);
                                if (form.estValide()) {
                                    Agenda newEvt = form.getEvenement();
                                    controller.ajouterEvenement(newEvt);
                                    view.actualiserToutesLesVues();
                                }
                            }
                        }
                    } else {
                        // Construire un menu listant les événements présents ce jour
                        JPopupMenu menu = new JPopupMenu();
                        for (Agenda evt : eventsAtDate) {
                            JMenuItem modifier = new JMenuItem("✏️ Modifier: " + evt.getTitre());
                            JMenuItem supprimer = new JMenuItem("🗑️ Supprimer: " + evt.getTitre());
                            JMenuItem partager = new JMenuItem("🔗 Partager: " + evt.getTitre());

                            // Activer seulement si l'utilisateur est autorisé (admin/créateur/participant)
                            boolean auth = controller.isAuthorized(evt);
                            modifier.setEnabled(auth);
                            supprimer.setEnabled(auth);
                            partager.setEnabled(auth);

                            modifier.addActionListener(ae -> {
                                Component localRoot = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                                User localUser = null;
                                if (localRoot instanceof AgendaView localView) {
                                    localUser = localView.getCurrentUser();
                                }
                                AgendaForm form = new AgendaForm((JFrame) localRoot, evt, localUser);
                                form.setVisible(true);
                                if (form.estValide()) {
                                    if (form.estSupprime()) {
                                        if (controller.isAuthorized(evt)) {
                                            controller.supprimerEvenement(evt.getDate(), evt.getTitre());
                                            if (localRoot instanceof AgendaView view) view.notifierAction("L'événement a été supprimé avec succès.");
                                        } else {
                                            JOptionPane.showMessageDialog(MensuelPanel.this,
                                                "Action non autorisée : vous n'êtes pas le créateur de cet événement.",
                                                "Autorisation requise", JOptionPane.WARNING_MESSAGE);
                                        }
                                    } else {
                                        boolean ok = controller.modifierEvenement(evt.getDate(), evt.getTitre(), form.getEvenement());
                                        if (ok && localRoot instanceof AgendaView view) {
                                            view.notifierAction("L'événement a été modifié avec succès.");
                                        }
                                    }
                                    actualiser();
                                    SwingUtilities.invokeLater(() -> {
                                        Component r = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                                        if (r instanceof AgendaView v) v.actualiserToutesLesVues();
                                    });
                                }
                            });

                            supprimer.addActionListener(ae -> {
                                int choix = JOptionPane.showConfirmDialog(MensuelPanel.this,
                                    "Voulez-vous vraiment supprimer l'événement '" + evt.getTitre() + "' ?",
                                    "Confirmation",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.WARNING_MESSAGE);
                                if (choix == JOptionPane.YES_OPTION) {
                                    if (controller.isAuthorized(evt)) {
                                        controller.supprimerEvenement(evt.getDate(), evt.getTitre());
                                        Component r = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                                        if (r instanceof AgendaView view) view.notifierAction("L'événement a été supprimé avec succès.");
                                    } else {
                                        JOptionPane.showMessageDialog(MensuelPanel.this,
                                            "Action non autorisée : vous n'êtes pas le créateur de cet événement.",
                                            "Autorisation requise", JOptionPane.WARNING_MESSAGE);
                                    }
                                    actualiser();
                                    SwingUtilities.invokeLater(() -> {
                                        Component r = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                                        if (r instanceof AgendaView v) v.actualiserToutesLesVues();
                                    });
                                }
                            });

                            partager.addActionListener(ae -> {
                                Component r = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                                if (r instanceof AgendaView view) {
                                    com.agenda.service.UserService us = new com.agenda.service.UserService();
                                    java.util.List<com.agenda.model.User> allUsers = us.loadAll();
                                    java.util.List<com.agenda.model.User> availableUsers = new java.util.ArrayList<>();
                                    for (com.agenda.model.User u : allUsers) {
                                        if (u.id != evt.getCreateurId() && "user".equalsIgnoreCase(u.role)) {
                                            availableUsers.add(u);
                                        }
                                    }
                                    PartageDialog pd = new PartageDialog((JFrame) r, availableUsers);
                                    pd.setVisible(true);
                                    if (pd.estValide()) {
                                        java.util.List<Integer> selectedIds = pd.getSelectedUserIds();
                                        evt.setPartageAvec(new java.util.ArrayList<>(selectedIds));
                                        boolean ok = view.getController().modifierEvenement(evt.getDate(), evt.getTitre(), evt);
                                        java.util.List<String> names = pd.getSelectedUsers();
                                        String namesStr = names.isEmpty() ? "(aucun)" : String.join(", ", names);
                                        if (ok) {
                                            view.notifierAction("Événement partagé avec : " + namesStr);
                                            view.actualiserToutesLesVues();
                                        }
                                    }
                                }
                            });

                            menu.add(modifier);
                            menu.add(supprimer);
                            menu.addSeparator();
                            menu.add(partager);
                            menu.addSeparator();
                        }
                        menu.show(cell, e.getX(), e.getY());
                    }
                    return;
                }

                // Double-clic gauche : ouvrir formulaire pour ajouter (compatibilité)
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    if (visitorMode) {
                        JOptionPane.showMessageDialog(MensuelPanel.this, "Accès refusé : mode visiteur (lecture seule).", "Permission", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    Component root = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                    if (root instanceof AgendaView view) {
                        AgendaForm form = new AgendaForm((JFrame) root, date, null, view.getCurrentUser());
                        form.setVisible(true);
                        if (form.estValide()) {
                            Agenda newEvt = form.getEvenement();
                            controller.ajouterEvenement(newEvt);
                            SwingUtilities.invokeLater(() -> {
                                Component rootUpdate = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                                if (rootUpdate instanceof AgendaView viewUpdate) {
                                    viewUpdate.actualiserToutesLesVues();
                                }
                            });
                        }
                    }
                }
            }
        });

        return cell;
    }

    private void showContextMenu(JTextPane cell, MouseEvent e, LocalDate date) {
        JPopupMenu menu = new JPopupMenu();

        if (selectedEvent != null) {
            JMenuItem modifier = new JMenuItem("✏️ Modifier");
            JMenuItem supprimer = new JMenuItem("🗑️ Supprimer");
            JMenuItem partager = new JMenuItem("🔗 Partager");
            boolean auth = controller.isAuthorized(selectedEvent);
            modifier.setEnabled(auth);
            supprimer.setEnabled(auth);
            partager.setEnabled(auth);

            modifier.addActionListener(ae -> {
                Component root = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                if (root instanceof AgendaView view) {
                    AgendaForm form = new AgendaForm((JFrame) root, selectedEvent, view.getCurrentUser());
                    form.setVisible(true);
                    if (form.estValide()) {
                        if (form.estSupprime()) {
                            if (controller.isAuthorized(selectedEvent)) {
                                controller.supprimerEvenement(date, selectedEvent.getTitre());
                                view.notifierAction("Événement supprimé : '" + selectedEvent.getTitre() + "' le " + date);
                                view.actualiserToutesLesVues();
                            }
                        } else {
                            boolean ok = controller.modifierEvenement(date, selectedEvent.getTitre(), form.getEvenement());
                            if (ok) {
                                view.notifierAction("Événement modifié : '" + form.getEvenement().getTitre() + "' le " + form.getEvenement().getDate());
                                view.actualiserToutesLesVues();
                            }
                        }
                    }
                }
            });

            supprimer.addActionListener(ae -> {
                if (visitorMode) {
                    JOptionPane.showMessageDialog(MensuelPanel.this, "Accès refusé : mode visiteur (lecture seule).", "Permission", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int choix = JOptionPane.showConfirmDialog(
                    MensuelPanel.this,
                    "Voulez-vous vraiment supprimer cet événement ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (choix == JOptionPane.YES_OPTION) {
                    controller.supprimerEvenement(date, selectedEvent.getTitre());
                    Component root = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                    if (root instanceof AgendaView view) {
                        view.notifierAction("Événement supprimé avec succès.");
                        view.actualiserToutesLesVues();
                    }
                }
            });

            partager.addActionListener(ae -> {
                if (visitorMode) {
                    JOptionPane.showMessageDialog(MensuelPanel.this, "Accès refusé : mode visiteur (lecture seule).", "Permission", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Component root = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                if (root instanceof AgendaView view) {
                    com.agenda.service.UserService us = new com.agenda.service.UserService();
                    java.util.List<com.agenda.model.User> allUsers = us.loadAll();
                    java.util.List<com.agenda.model.User> availableUsers = new java.util.ArrayList<>();
                    // Ne garder que les utilisateurs simples (role == "user") et exclure le créateur
                    for (com.agenda.model.User u : allUsers) {
                        if (u.id != selectedEvent.getCreateurId() && "user".equalsIgnoreCase(u.role)) {
                            availableUsers.add(u);
                        }
                    }
                    PartageDialog pd = new PartageDialog((JFrame) root, availableUsers);
                    pd.setVisible(true);
                    if (pd.estValide()) {
                        java.util.List<Integer> selectedIds = pd.getSelectedUserIds();
                        selectedEvent.setPartageAvec(new java.util.ArrayList<>(selectedIds));
                        boolean ok = view.getController().modifierEvenement(selectedEvent.getDate(), selectedEvent.getTitre(), selectedEvent);
                        java.util.List<String> names = pd.getSelectedUsers();
                        String namesStr = names.isEmpty() ? "(aucun)" : String.join(", ", names);
                        if (ok) {
                            view.notifierAction("Événement partagé avec : " + namesStr);
                            view.actualiserToutesLesVues();
                        }
                    }
                }
            });

            menu.add(modifier);
            menu.add(supprimer);
            menu.addSeparator();
            menu.add(partager);
        } else {
            // Ajouter un événement
            JMenuItem ajouter = new JMenuItem("➕ Ajouter un événement");
            ajouter.addActionListener(ae -> {
                if (visitorMode) {
                    JOptionPane.showMessageDialog(MensuelPanel.this, "Accès refusé : mode visiteur (lecture seule).", "Permission", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Component root = SwingUtilities.getWindowAncestor(MensuelPanel.this);
                if (root instanceof AgendaView view) {
                    AgendaForm form = new AgendaForm((JFrame) root, view.getCurrentUser());
                    form.setVisible(true);
                    if (form.estValide()) {
                        Agenda evt = form.getEvenement();
                        controller.ajouterEvenement(evt);
                        view.actualiserToutesLesVues();
                    }
                }
            });
            menu.add(ajouter);
        }

        menu.show(cell, e.getX(), e.getY());
    }

    private Agenda findEventAtDate(LocalDate date) {
        List<Agenda> eventsAtDate = controller.getEvenementsDuJour(date);
        return eventsAtDate.isEmpty() ? null : eventsAtDate.get(0);
    }


    public void actualiser() {
        // Mettre à jour le label du mois
        JPanel header = (JPanel) getComponent(0);
        if (header != null) {
            JLabel monthLabel = (JLabel) header.getClientProperty("monthLabel");
            if (monthLabel != null) {
                String monthName = currentMonth.getMonth().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH);
                monthLabel.setText(monthName + " " + currentMonth.getYear());
            }
        }

        // Calculer les dates pour chaque cellule du calendrier
        zoneParDate.clear();
        LocalDate firstDayOfMonth = currentMonth.withDayOfMonth(1);
        int firstDayOfWeek = firstDayOfMonth.getDayOfWeek().getValue() % 7; // 0 = lundi
        LocalDate firstCellDate = firstDayOfMonth.minusDays(firstDayOfWeek);

        // Obtenir le conteneur des cellules
        JScrollPane scrollPane = (JScrollPane) getComponent(1);
        JPanel calendarPanel = (JPanel) scrollPane.getViewport().getView();

        // Assigner les dates aux cellules et mettre à jour leur contenu
        for (int i = 0; i < 42; i++) {
            LocalDate cellDate = firstCellDate.plusDays(i);
            JTextPane cell = (JTextPane) calendarPanel.getComponent(i + 7); // +7 pour les en-têtes
            cell.putClientProperty("date", cellDate);
            zoneParDate.put(cellDate, cell);

            List<Agenda> eventsOfDay = controller.getEvenementsDuJour(cellDate);
            mettreAJourCellule(cell, cellDate, eventsOfDay);
        }
    }

    private void mettreAJourCellule(JTextPane zone, LocalDate date, List<Agenda> evenements) {
        StringBuilder contenu = new StringBuilder("<html><body style='width: 50px; padding: 2px; font-family: Segoe UI, sans-serif; font-size: 9px; line-height: 1.1;'>");

        // Afficher la date en haut
        boolean isToday = date.equals(LocalDate.now());
        boolean isCurrentMonth = date.getMonth() == currentMonth.getMonth() && date.getYear() == currentMonth.getYear();
        String dateColor = isToday ? "#FF5722" : (isCurrentMonth ? "#1976D2" : "#BDBDBD");

        // Style de fond pour toute la cellule selon le type de jour
        String cellBg = isToday ? "#FFF8E1" : (isCurrentMonth ? "#FFFFFF" : "#F8F8F8");
        contenu.append("<div style='background-color: ").append(cellBg).append("; min-height: 45px; border-radius: 4px; padding: 2px;'>");

        contenu.append("<div style='text-align: center; margin-bottom: 2px; font-weight: bold; color: ").append(dateColor).append("; ");
        if (isToday) {
            contenu.append("background-color: #FFE082; padding: 1px 2px; border-radius: 6px; font-size: 10px;");
        }
        contenu.append("'>").append(date.getDayOfMonth()).append("</div>");

        // Afficher les événements
        if (!evenements.isEmpty()) {
            for (Agenda evt : evenements) {
                // Determine styling depending on whether current user is the creator
                boolean isMine = evt.getCreateurId() == currentUserId;
                String caseBg = isMine ? "#E8F5E9" : "#F3F4F6";
                String borderColor = isMine ? "#4CAF50" : "#B0BEC5";
                String titleColor = isMine ? "#2E7D32" : "#374151";

                // Affichage court : heure + titre uniquement (description NON affichée dans la case)
                String heure = evt.getHeure() != null && !evt.getHeure().trim().isEmpty() ? evt.getHeure() : "--:--";
                contenu.append("<div style='background-color: ").append(caseBg).append("; padding: 2px; margin: 1px 0; border-left: 2px solid ").append(borderColor).append("; border-radius: 2px; font-size: 8px;'>");
                contenu.append("<div style='color: ").append(titleColor).append("; font-weight: bold; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;'>");
                contenu.append(heure).append(" ").append(evt.getTitre());
                contenu.append("</div>");
                contenu.append("</div>");
            }
        } else {
            // Case vide pour ce jour - espace minimal
            contenu.append("<div style='height: 10px;'></div>");
        }

        contenu.append("</div></body></html>");
        zone.setText(contenu.toString());
    }

    public Agenda getSelectedEvent() {
        return selectedEvent;
    }

    // Implémentation de DropTargetListener
    @Override
    public void dragEnter(DropTargetDragEvent dtde) {}

    @Override
    public void dragOver(DropTargetDragEvent dtde) {}

    @Override
    public void dropActionChanged(DropTargetDragEvent dtde) {}

    @Override
    public void dragExit(DropTargetEvent dte) {}

    @Override
    public void drop(DropTargetDropEvent dtde) {
        // Logique de drop pour déplacer les événements
        // À implémenter selon les besoins
    }
}