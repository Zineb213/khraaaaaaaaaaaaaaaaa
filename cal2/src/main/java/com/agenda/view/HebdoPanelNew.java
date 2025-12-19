package com.agenda.view;

import com.agenda.controller.AgendaController;
import com.agenda.model.Agenda;
import com.agenda.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.dnd.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class HebdoPanelNew extends JPanel {
    private final AgendaController controller;
    private final Map<String, CelluleHebdo> cellules = new HashMap<>();
    private LocalDate lundiSemaine;
    private int currentUserId = 0;
    private boolean visitorMode = false;

    public void setCurrentUserId(int id) { this.currentUserId = id; }
    public void setVisitorMode(boolean v) { this.visitorMode = v; }

    public HebdoPanelNew(AgendaController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(ModernUI.WINDOW_BG);

        LocalDate aujourd = LocalDate.now();
        lundiSemaine = aujourd.minusDays(aujourd.getDayOfWeek().getValue() - 1);

        JPanel grillePanel = buildGrillePanel();

        add(createNavPanel(), BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(grillePanel);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createLineBorder(ModernUI.OUTLINE)));
        scrollPane.getViewport().setBackground(ModernUI.CARD_BG);
        scrollPane.setBackground(ModernUI.CARD_BG);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        actualiser();
    }

    private Agenda selectedEvent;

    public Agenda getSelectedEvent() {
        return selectedEvent;
    }

    public void setSelectedEvent(Agenda evt) {
        this.selectedEvent = evt;
    }

    private JPanel creerCelluleEnTete(String texte) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(42, 59, 82));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(32, 45, 63)));
        JLabel label;
        if (texte.startsWith("<html>")) {
            label = new JLabel(texte, SwingConstants.CENTER);
        } else {
            label = new JLabel("<html><center>" + texte + "</center></html>", SwingConstants.CENTER);
        }
        ModernUI.styleHeaderCellLabel(label);
        panel.add(label);
        return panel;
    }

    private JPanel buildGrillePanel() {
        cellules.clear();
        JPanel grillePanel = new JPanel(new GridLayout(14, 8, 1, 1));
        grillePanel.setBackground(ModernUI.OUTLINE);
        grillePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        grillePanel.add(creerCelluleEnTete(""));
        String[] jours = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
        for (int j = 0; j < 7; j++) {
            LocalDate date = lundiSemaine.plusDays(j);
            String texte = "<html><center>" + jours[j] + "<br>" + date.getDayOfMonth() + "/" + date.getMonthValue() + "</center></html>";
            grillePanel.add(creerCelluleEnTete(texte));
        }

        for (int heure = 8; heure <= 20; heure++) {
            String heureStr = String.format("%02d:00", heure);
            grillePanel.add(creerCelluleEnTete(heureStr));

            for (int jour = 0; jour < 7; jour++) {
                LocalDate date = lundiSemaine.plusDays(jour);
                // Extract base hour (HH:00) for cell key to match events with minutes
                String baseHour = String.format("%02d:00", heure);
                String cle = date + "_" + baseHour;
                CelluleHebdo cellule = new CelluleHebdo(date, heureStr);
                cellules.put(cle, cellule);
                // Présentation d'origine : ajouter la cellule directement dans la grille
                grillePanel.add(cellule);
            }
        }
        return grillePanel;
    }

    private JPanel createNavPanel() {
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        navPanel.setBackground(ModernUI.WINDOW_BG);
        navPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton btnPrecedent = new JButton("← Semaine précédente");
        styleNavigationButton(btnPrecedent);
        btnPrecedent.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        btnPrecedent.addActionListener(e -> changerSemaine(-7));

        JButton btnAujourdhui = new JButton("Aujourd'hui");
        styleNavigationButton(btnAujourdhui);
        btnAujourdhui.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        styleNavigationButton(btnAujourdhui);
        btnAujourdhui.addActionListener(e -> {
            LocalDate auj = LocalDate.now();
            lundiSemaine = auj.minusDays(auj.getDayOfWeek().getValue() - 1);
            reconstruireVue();
        });

        JButton btnSuivant = new JButton("Semaine suivante →");
        styleNavigationButton(btnSuivant);
        btnSuivant.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        btnSuivant.addActionListener(e -> changerSemaine(7));

        JButton btnAjouter = new JButton("➕ AJOUTER");
        ModernUI.stylePrimaryButton(btnAjouter);
        btnAjouter.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        btnAjouter.addActionListener(e -> {
            Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
            if (visitorMode) {
                JOptionPane.showMessageDialog(HebdoPanelNew.this, "Accès refusé : mode visiteur (lecture seule).", "Permission", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (root instanceof AgendaView view) {
                AgendaForm form = new AgendaForm((JFrame) root, view.getCurrentUser());
                form.setVisible(true);
                if (form.estValide()) {
                    Agenda evt = form.getEvenement();
                    controller.ajouterEvenement(evt);
                    actualiser();
                    view.actualiserToutesLesVues();
                    view.notifierAction("Nouvel événement ajouté avec succès.");
                }
            }
        });

        navPanel.add(btnPrecedent);
        navPanel.add(btnAujourdhui);
        navPanel.add(btnSuivant);
        navPanel.add(Box.createHorizontalStrut(30));
        navPanel.add(btnAjouter);
        return navPanel;
    }

    private void styleNavigationButton(JButton button) {
        ModernUI.styleOutlineButton(button);
    }

    private void changerSemaine(int jours) {
        lundiSemaine = lundiSemaine.plusDays(jours);
        reconstruireVue();
    }

    private void reconstruireVue() {
        removeAll();

        JPanel grillePanel = buildGrillePanel();

        add(createNavPanel(), BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(grillePanel);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createLineBorder(ModernUI.OUTLINE)));
        scrollPane.getViewport().setBackground(ModernUI.CARD_BG);
        scrollPane.setBackground(ModernUI.CARD_BG);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        actualiser();
        revalidate();
        repaint();
    }

    public void actualiser() {
        // Vider toutes les cellules
        for (CelluleHebdo cellule : cellules.values()) {
            cellule.vider();
        }

        // Remplir avec les événements
        List<Agenda> evenements = controller.getEvenements();
        for (Agenda evt : evenements) {
            if (evt.getDate() != null && evt.getHeure() != null) {
                // Extract base hour (HH:00) to match event with correct hour row
                String timeStr = evt.getHeure().substring(0, Math.min(5, evt.getHeure().length()));
                String baseHour;
                try {
                    int hour = Integer.parseInt(timeStr.substring(0, 2));
                    baseHour = String.format("%02d:00", hour);
                } catch (Exception e) {
                    baseHour = timeStr;
                }
                String cle = evt.getDate() + "_" + baseHour;
                CelluleHebdo cellule = cellules.get(cle);
                if (cellule != null) {
                    cellule.ajouterEvenement(evt);
                }
            }
        }
    }

    // Classe interne pour une cellule du calendrier hebdomadaire
    class CelluleHebdo extends JPanel implements DropTargetListener {
        private final LocalDate date;
        private final String heure;
        private final List<Agenda> evenements = new ArrayList<>();
        private final JLabel label;

        public CelluleHebdo(LocalDate date, String heure) {
            this.date = date;
            this.heure = heure;

            setLayout(new BorderLayout());
            setBackground(ModernUI.CARD_BG);
            setBorder(BorderFactory.createLineBorder(new Color(228, 233, 240)));

            label = new JLabel("", SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setVerticalAlignment(SwingConstants.TOP);
            label.setForeground(ModernUI.PRIMARY_TEXT);
            add(label, BorderLayout.CENTER);

            // taille préférée pour voir au moins deux événements
            setPreferredSize(new Dimension(70, 45));

            // Activer le drop
            new DropTarget(this, this);

            // Menu contextuel (clic droit) et double-clic pour éditer
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e) && !evenements.isEmpty()) {
                        // Menu contextuel sur événement
                        Agenda evt = evenements.get(0);
                        JPopupMenu menu = new JPopupMenu();
                        JMenuItem modifier = new JMenuItem("✏️ Modifier");
                        JMenuItem supprimer = new JMenuItem("🗑️ Supprimer");
                        JMenuItem partager = new JMenuItem("🔗 Partager");
                        boolean auth = controller.isAuthorized(evt);
                        modifier.setEnabled(auth);
                        supprimer.setEnabled(auth);
                        partager.setEnabled(auth);

                        modifier.addActionListener(ev -> {
                            Component localRoot = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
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
                                        Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                        if (root instanceof AgendaView view) {
                                            view.notifierAction("L'événement a été supprimé avec succès.");
                                        }
                                    } else {
                                        JOptionPane.showMessageDialog(HebdoPanelNew.this,
                                                "Action non autorisée : vous n'êtes pas le créateur de cet événement.",
                                                "Autorisation requise", JOptionPane.WARNING_MESSAGE);
                                    }
                                } else {
                                    boolean ok = controller.modifierEvenement(evt.getDate(), evt.getTitre(), form.getEvenement());
                                    if (ok) {
                                        Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                        if (root instanceof AgendaView view) {
                                            view.notifierAction("L'événement a été modifié avec succès.");
                                        }
                                    }
                                }
                                actualiser();
                                rafraichirVuePrincipale();
                            }
                        });

                        supprimer.addActionListener(ev -> {
                            int choix = JOptionPane.showConfirmDialog(HebdoPanelNew.this,
                                "Voulez-vous vraiment supprimer cet événement ?",
                                "Confirmation",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE);
                            if (choix == JOptionPane.YES_OPTION) {
                                if (controller.isAuthorized(evt)) {
                                    controller.supprimerEvenement(evt.getDate(), evt.getTitre());
                                    Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                    if (root instanceof AgendaView view) {
                                        view.notifierAction("L'événement a été supprimé avec succès.");
                                    }
                                } else {
                                    JOptionPane.showMessageDialog(HebdoPanelNew.this,
                                            "Action non autorisée : vous n'êtes pas le créateur de cet événement.",
                                            "Autorisation requise", JOptionPane.WARNING_MESSAGE);
                                }
                                actualiser();
                                rafraichirVuePrincipale();
                            }
                        });

                        partager.addActionListener(ev -> {
                            Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                            if (root instanceof AgendaView view) {
                                // Charger les utilisateurs simples (role == "user") depuis le service
                                com.agenda.service.UserService us = new com.agenda.service.UserService();
                                java.util.List<com.agenda.model.User> all = us.loadAll();
                                java.util.List<com.agenda.model.User> users = new java.util.ArrayList<>();
                                for (com.agenda.model.User u : all) {
                                    if ("user".equalsIgnoreCase(u.role)) users.add(u);
                                }
                                PartageDialog pd = new PartageDialog((JFrame) root, users);
                                pd.setVisible(true);
                                if (pd.estValide()) {
                                    java.util.List<String> sel = pd.getSelectedUsers();
                                    // map selected names to user ids and persist via controller
                                    java.util.List<Integer> ids = new java.util.ArrayList<>();
                                    for (String nm : sel) {
                                        var u = us.findByName(nm);
                                        if (u != null) ids.add(u.id);
                                    }
                                    // update event partage list and persist
                                    evt.setPartageAvec(new java.util.ArrayList<>(ids));
                                    boolean ok = view.getController().modifierEvenement(evt.getDate(), evt.getTitre(), evt);
                                    String names = sel.isEmpty() ? "(aucun)" : String.join(", ", sel);
                                    if (ok) view.notifierAction("Événement partagé avec : " + names);
                                    else JOptionPane.showMessageDialog(HebdoPanelNew.this,
                                            "Impossible de partager : action non autorisée ou erreur.",
                                            "Erreur", JOptionPane.WARNING_MESSAGE);
                                }
                            }
                        });

                        menu.add(modifier);
                        menu.add(supprimer);
                        menu.addSeparator();
                        menu.add(partager);
                        menu.show(label, e.getX(), e.getY());
                    }
                }

                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    // Single left-click on an empty cell -> propose d'ajouter un événement
                    if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1 && evenements.isEmpty()) {
                        int choix = JOptionPane.showConfirmDialog(HebdoPanelNew.this,
                                "Voulez-vous ajouter un événement le " + date + " à " + heure + " ?",
                                "Ajouter un événement",
                                JOptionPane.YES_NO_OPTION);
                        if (choix == JOptionPane.YES_OPTION) {
                        Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                        if (root instanceof AgendaView view) {
                            AgendaForm form = new AgendaForm((JFrame) root, date, heure, view.getCurrentUser());
                            form.setVisible(true);
                                if (form.estValide()) {
                                    Agenda evt = form.getEvenement();
                                    controller.ajouterEvenement(evt);
                                    actualiser();
                                    view.actualiserToutesLesVues();
                                    view.notifierAction("Nouvel événement ajouté : " + evt.getTitre());
                                }
                            }
                        }
                        return;
                    }

                    if (e.getClickCount() == 2 && !evenements.isEmpty()) {
                        // Double-clic : ouvrir le formulaire d'édition du premier événement
                        Agenda evt = evenements.get(0);
                            Component localRoot = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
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
                                    Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                    if (root instanceof AgendaView view) {
                                        view.notifierAction("L'événement a été supprimé avec succès.");
                                    }
                                } else {
                                    JOptionPane.showMessageDialog(HebdoPanelNew.this,
                                            "Action non autorisée : vous n'êtes pas le créateur de cet événement.",
                                            "Autorisation requise", JOptionPane.WARNING_MESSAGE);
                                }
                            } else {
                                boolean ok = controller.modifierEvenement(evt.getDate(), evt.getTitre(), form.getEvenement());
                                if (ok) {
                                    Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                    if (root instanceof AgendaView view) {
                                        view.notifierAction("L'événement a été modifié avec succès.");
                                    }
                                }
                            }
                            actualiser();
                            rafraichirVuePrincipale();
                        }
                    }
                    // Mettre à jour la sélection pour raccourcis clavier
                    if (!evenements.isEmpty() && SwingUtilities.isLeftMouseButton(e)) {
                        HebdoPanelNew.this.setSelectedEvent(evenements.get(0));
                    }
                }
            });
        }

        public void ajouterEvenement(Agenda evt) {
            evenements.add(evt);
            actualiserAffichage();

            // Activer le drag si l'utilisateur est autorisé (admin ou créateur)
            if (controller.isAuthorized(evt)) {
                label.setTransferHandler(new TransferHandler("text") {
                    @Override
                    protected Transferable createTransferable(JComponent c) {
                        return new StringSelection(evt.getTitre() + "|" + evt.getDate() + "|" + evt.getHeure());
                    }

                    @Override
                    public int getSourceActions(JComponent c) {
                        return MOVE;
                    }

                    @Override
                    protected void exportDone(JComponent source, Transferable data, int action) {
                        if (action == MOVE) {
                            // Restaurer la couleur d'origine après le déplacement
                            actualiserAffichage();
                        }
                    }
                });

                // Ajouter un tooltip pour indiquer que c'est draggabble
                String tooltipText = "<html><b>" + evt.getTitre() + "</b><br>" +
                                   "Heure: " + evt.getHeure() + "<br>" +
                                   "<i>💡 Glissez pour déplacer</i></html>";
                label.setToolTipText(tooltipText);
            } else {
                // Désactiver le drag pour les événements non autorisés
                label.setTransferHandler(null);
                String tooltipText = "<html><b>" + evt.getTitre() + "</b><br>" +
                                   "Heure: " + evt.getHeure() + "<br>" +
                                   "<span style='color: red;'>🔒 Vous ne pouvez pas déplacer cet événement</span></html>";
                label.setToolTipText(tooltipText);
            }

            label.addMouseMotionListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseDragged(java.awt.event.MouseEvent e) {
                    if (!evenements.isEmpty() && evt.getCreateurId() == currentUserId) {
                        // Changement de couleur lors du déplacement
                        setBackground(new Color(144, 238, 144)); // Vert clair pour indiquer le drag
                        setBorder(BorderFactory.createLineBorder(new Color(34, 197, 94), 2)); // Bordure verte
                        JComponent c = (JComponent) e.getSource();
                        TransferHandler handler = c.getTransferHandler();
                        handler.exportAsDrag(c, e, TransferHandler.MOVE);
                    }
                }
            });
            
            // Ajouter effet de sélection au clic
            label.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (!evenements.isEmpty() && SwingUtilities.isLeftMouseButton(e)) {
                        setBackground(new Color(232, 245, 233)); // Vert doux sélectionné
                    }
                }
                
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    // Single left-click: afficher menu Modifier / Supprimer pour les événements présents
                    if (!evenements.isEmpty() && SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                        JPopupMenu menu = new JPopupMenu();
                        for (Agenda evt : new ArrayList<>(evenements)) {
                            JMenuItem editerItem = new JMenuItem("✏️ Modifier: " + evt.getTitre());
                            boolean auth = controller.isAuthorized(evt);
                            editerItem.setEnabled(auth);
                    editerItem.addActionListener(ev -> {
                        java.time.LocalDate ancienneDate = evt.getDate();
                        String ancienTitre = evt.getTitre();
                            Component localRoot = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                            User localUser = null;
                            if (localRoot instanceof AgendaView localView) {
                                localUser = localView.getCurrentUser();
                            }
                            AgendaForm form = new AgendaForm((JFrame) localRoot, evt, localUser);
                            form.setVisible(true);
                        if (form.estValide()) {
                            if (form.estSupprime()) {
                                controller.supprimerEvenement(ancienneDate, ancienTitre);
                                Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                if (root instanceof AgendaView view) {
                                    view.notifierAction("Événement supprimé : '" + ancienTitre + "' le " + ancienneDate);
                                }
                            } else {
                                boolean ok = controller.modifierEvenement(ancienneDate, ancienTitre, form.getEvenement());
                                if (ok) {
                                    Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                    if (root instanceof AgendaView view) {
                                        view.notifierAction("Événement modifié : '" + form.getEvenement().getTitre() + "' le " + form.getEvenement().getDate());
                                    }
                                }
                            }
                            actualiser();
                            rafraichirVuePrincipale();
                        }
                    });
                            menu.add(editerItem);

                            JMenuItem supprimerItem = new JMenuItem("🗑️ Supprimer: " + evt.getTitre());
                            supprimerItem.setEnabled(auth);
                            supprimerItem.addActionListener(ev -> {
                                int choix = JOptionPane.showConfirmDialog(
                                    HebdoPanelNew.this,
                                    "Voulez-vous vraiment supprimer l'événement '" + evt.getTitre() + "' ?",
                                    "Confirmation",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.WARNING_MESSAGE
                                );
                                if (choix == JOptionPane.YES_OPTION) {
                                    controller.supprimerEvenement(evt.getDate(), evt.getTitre());
                                    actualiser();
                                    rafraichirVuePrincipale();
                                }
                            });
                            menu.add(supprimerItem);
                            menu.addSeparator();
                            JMenuItem partagerItem = new JMenuItem("🔗 Partager: " + evt.getTitre());
                            partagerItem.setEnabled(auth);
                            partagerItem.addActionListener(ev -> {
                                Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                                if (root instanceof AgendaView view) {
                                    // Charger les utilisateurs simples (role == "user") depuis le service
                                    com.agenda.service.UserService us = new com.agenda.service.UserService();
                                    java.util.List<com.agenda.model.User> all = us.loadAll();
                                    java.util.List<com.agenda.model.User> users = new java.util.ArrayList<>();
                                    for (com.agenda.model.User u : all) {
                                        if ("user".equalsIgnoreCase(u.role)) users.add(u);
                                    }
                                    PartageDialog pd = new PartageDialog((JFrame) root, users);
                                    pd.setVisible(true);
                                    if (pd.estValide()) {
                                        java.util.List<String> sel = pd.getSelectedUsers();
                                        view.notifierAction("Événement partagé avec " + sel.size() + " utilisateur(s).");
                                    }
                                }
                            });
                            menu.add(partagerItem);
                        }
                        menu.show(label, e.getX(), e.getY());
                    }
                }

                @Override
                public void mouseReleased(java.awt.event.MouseEvent e) {
                    actualiserAffichage(); // Restaurer la couleur originale
                }
            });
        }

        public void vider() {
            evenements.clear();
            actualiserAffichage();
        }

        private void actualiserAffichage() {
            if (evenements.isEmpty()) {
                label.setText("");
                setBackground(ModernUI.CARD_BG);
                setToolTipText(null);
            } else {
                StringBuilder html = new StringBuilder("<html><center>");
                StringBuilder tooltip = new StringBuilder("<html><body style='width: 250px; padding: 5px;'>");
                
                for (Agenda evt : evenements) {
                    String color = (evt.getCreateurId() == currentUserId) ? "#2E7D32" : "#6B7785"; // green if mine, muted otherwise
                    String bg = (evt.getCreateurId() == currentUserId) ? "#E8F5E9" : "#F2F4F6";
                    html.append("<b style='color:" + color + ";'>").append(evt.getTitre()).append("</b><br>");
                    
                    tooltip.append("<div style='background-color: " + bg + "; padding: 6px; margin: 4px; border-left: 4px solid " + color + "; border-radius: 4px;'>");
                    tooltip.append("<b style='color: " + color + "; font-size: 13px;'>📋 ").append(evt.getTitre()).append("</b><br>");
                    tooltip.append("<hr style='border: 1px solid #C8E6C9;'>");
                    tooltip.append("🕒 <b>Heure:</b> ").append(evt.getHeure() != null ? evt.getHeure() : "-").append("<br>");
                    tooltip.append("📅 <b>Date:</b> ").append(evt.getDate()).append("<br>");
                    tooltip.append("👤 <b>Responsable:</b> ").append(evt.getResponsable() != null ? evt.getResponsable() : "Non assigné").append("<br>");
                    
                    if (evt.getParticipants() != null && !evt.getParticipants().isEmpty()) {
                        tooltip.append("👥 <b>Participants:</b> ").append(String.join(", ", evt.getParticipants())).append("<br>");
                    }
                    
                    if (evt.getDescription() != null && !evt.getDescription().isEmpty()) {
                        tooltip.append("📝 <b>Description:</b><br><i>").append(evt.getDescription()).append("</i><br>");
                    }
                    
                    tooltip.append("<span style='color: #5E7362; font-size: 10px;'>📌 Double-cliquez pour modifier</span>");
                    tooltip.append("</div>");
                }
                html.append("</center></html>");
                tooltip.append("</body></html>");
                
                label.setText(html.toString());
                setBackground(new Color(224, 242, 228));
                setToolTipText(tooltip.toString());
            }
        }

        // Implémentation du DropTargetListener
        @Override
        public void dragEnter(DropTargetDragEvent dtde) {
            setBackground(new Color(209, 238, 216)); // Vert clair pendant le survol
        }

        @Override
        public void dragOver(DropTargetDragEvent dtde) {
            // Feedback visuel pour indiquer la zone de drop valide
            dtde.acceptDrag(DnDConstants.ACTION_MOVE);
            setBackground(new Color(255, 255, 224)); // Jaune pâle pour indiquer la zone de drop
            setBorder(BorderFactory.createDashedBorder(new Color(255, 165, 0), 2, 2)); // Bordure orange en pointillés
        }

        @Override
        public void dropActionChanged(DropTargetDragEvent dtde) {
            // Rien
        }

        @Override
        public void dragExit(DropTargetEvent dte) {
            actualiserAffichage(); // Restaurer la couleur et bordure d'origine
        }

        @Override
        public void drop(DropTargetDropEvent dtde) {
            try {
                dtde.acceptDrop(DnDConstants.ACTION_MOVE);
                Transferable transferable = dtde.getTransferable();
                String data = (String) transferable.getTransferData(DataFlavor.stringFlavor);

                String[] parts = data.split("\\|");
                if (parts.length >= 3) {
                    String titre = parts[0];
                    LocalDate ancienneDate = LocalDate.parse(parts[1]);
                    String ancienneHeure = parts[2];

                    // Trouver l'événement dans le contrôleur (sans filtrage utilisateur)
                    Agenda evtADeplacer = controller.findEventByDetails(titre, ancienneDate, ancienneHeure);

                    if (evtADeplacer == null) {
                        JOptionPane.showMessageDialog(this,
                            "❌ Événement non trouvé: " + titre + " (" + ancienneDate + " " + ancienneHeure + ")",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                        dtde.dropComplete(false);
                        return;
                    }

                    // Vérifier les autorisations avant le déplacement
                    if (!controller.isAuthorized(evtADeplacer)) {
                        JOptionPane.showMessageDialog(this,
                            "❌ Vous n'avez pas les droits pour déplacer cet événement.",
                            "Permission refusée",
                            JOptionPane.WARNING_MESSAGE);
                        dtde.dropComplete(false);
                        return;
                    }

                    // Créer un nouvel événement avec la nouvelle date/heure
                    Agenda nouvelEvenement = new Agenda();
                    nouvelEvenement.setTitre(titre);
                    nouvelEvenement.setDate(date);
                    nouvelEvenement.setHeure(heure);
                    nouvelEvenement.setDescription(evtADeplacer.getDescription());
                    nouvelEvenement.setCreateurId(evtADeplacer.getCreateurId());
                    nouvelEvenement.setPartageAvec(new ArrayList<>(evtADeplacer.getPartageAvec()));
                    nouvelEvenement.setEventId(evtADeplacer.getEventId());

                    // Utiliser le contrôleur pour mettre à jour l'événement
                    boolean success = controller.modifierEvenement(
                        ancienneDate,
                        titre,
                        nouvelEvenement
                    );

                    if (success) {
                        // Rafraîchir l'affichage
                        actualiser();
                        rafraichirVuePrincipale();

                        // Message de confirmation
                        JOptionPane.showMessageDialog(this,
                            "✅ Événement '" + titre + "' déplacé vers " + date + " à " + heure,
                            "Déplacement réussi",
                            JOptionPane.INFORMATION_MESSAGE);

                        Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                        if (root instanceof AgendaView view) {
                            view.notifierAction("Événement '" + titre + "' déplacé avec succès vers " + date + " à " + heure);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "❌ Erreur lors du déplacement de l'événement.",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                        dtde.dropComplete(false);
                        return;
                    }
                }

                dtde.dropComplete(true);
            } catch (Exception e) {
                dtde.dropComplete(false);
            }
            actualiserAffichage();
        }

        private void rafraichirVuePrincipale() {
            SwingUtilities.invokeLater(() -> {
                Component root = SwingUtilities.getWindowAncestor(HebdoPanelNew.this);
                if (root instanceof AgendaView view) {
                    view.actualiserToutesLesVues();
                }
            });
        }
    }
}
