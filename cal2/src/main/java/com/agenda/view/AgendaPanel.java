package com.agenda.view;

import com.agenda.model.Agenda;
import com.agenda.model.AgendaTableModel;
import com.agenda.model.User;
import com.agenda.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class AgendaPanel extends JPanel {
    private JTable tableau;
    private AgendaTableModel modele;
    private TableRowSorter<AgendaTableModel> sorter;
    private JTextField champRecherche;
    private int currentUserId = 0;

    public void setCurrentUserId(int id) { this.currentUserId = id; }

    public AgendaPanel(List<Agenda> evenements) {
        setLayout(new BorderLayout());
        setBackground(ModernUI.WINDOW_BG);

        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setBackground(ModernUI.WINDOW_BG);
        headerWrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelRecherche = new JPanel(new BorderLayout(18, 0));
        panelRecherche.setBackground(ModernUI.CARD_BG);
        panelRecherche.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUI.OUTLINE),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        JLabel labelRecherche = new JLabel("RECHERCHE RAPIDE");
        labelRecherche.setFont(new Font("Segoe UI", Font.BOLD, 15));
        labelRecherche.setForeground(ModernUI.PRIMARY_TEXT);

        JLabel hint = new JLabel("Filtrez par titre, participants ou responsable");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(ModernUI.MUTED_TEXT);

        JPanel labelStack = new JPanel();
        labelStack.setOpaque(false);
        labelStack.setLayout(new BoxLayout(labelStack, BoxLayout.Y_AXIS));
        labelStack.add(labelRecherche);
        labelStack.add(Box.createVerticalStrut(4));
        labelStack.add(hint);

        champRecherche = new JTextField(45);
        champRecherche.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        champRecherche.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernUI.OUTLINE),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        champRecherche.setBackground(new Color(248, 250, 252));

        JButton btnAjouter = new JButton("AJOUTER");
        ModernUI.stylePrimaryButton(btnAjouter);
        btnAjouter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnAjouter.addActionListener(e -> {
            Component root = SwingUtilities.getWindowAncestor(this);
            if (root instanceof AgendaView view) {
                AgendaForm form = new AgendaForm((JFrame) root, view.getCurrentUser());
                form.setVisible(true);
                if (form.estValide()) {
                    Agenda evt = form.getEvenement();
                    view.getController().ajouterEvenement(evt);
                    view.actualiserToutesLesVues();
                    view.notifierAction("Nouvel événement ajouté avec succès.");
                }
            }
        });

        panelRecherche.add(labelStack, BorderLayout.WEST);
        panelRecherche.add(champRecherche, BorderLayout.CENTER);
        panelRecherche.add(btnAjouter, BorderLayout.EAST);

        headerWrapper.add(panelRecherche, BorderLayout.CENTER);

        // Création du tableau
        modele = new AgendaTableModel(evenements);
        tableau = new JTable(modele);
        tableau.setFillsViewportHeight(true);
        tableau.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tableau.setRowHeight(26);
        tableau.setShowGrid(false);
        tableau.setIntercellSpacing(new Dimension(0, 1));
        // Désactiver l'édition directe dans le tableau : modification via formulaire uniquement
        tableau.setDefaultEditor(Object.class, null);

        // Activation du tri automatique
        tableau.setAutoCreateRowSorter(true);
        sorter = new TableRowSorter<>(modele);
        tableau.setRowSorter(sorter);

        // En-tête
        JTableHeader header = tableau.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(ModernUI.PRIMARY_TEXT);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));

        // Couleurs des cellules
        tableau.setBackground(Color.WHITE);
        tableau.setForeground(ModernUI.PRIMARY_TEXT);
        tableau.setSelectionBackground(ModernUI.ACCENT_GREEN);
        tableau.setSelectionForeground(Color.WHITE);

        DefaultTableCellRenderer alternatingRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    // Determine model row and corresponding event
                    int modelRow = table.convertRowIndexToModel(row);
                    if (modele != null) {
                        java.util.List<com.agenda.model.Agenda> evts = modele.getEvenements();
                        if (modelRow >= 0 && modelRow < evts.size()) {
                            com.agenda.model.Agenda evt = evts.get(modelRow);
                            if (evt.getCreateurId() == currentUserId) {
                                comp.setBackground(new Color(232, 245, 233)); // light green for my events
                                comp.setForeground(ModernUI.PRIMARY_TEXT);
                            } else {
                                boolean isParticipant = false;
                                if (evt.getPartageAvec() != null) {
                                    isParticipant = evt.getPartageAvec().contains(currentUserId);
                                }
                                if (isParticipant) {
                                    comp.setBackground(new Color(235, 243, 255)); // light blue for participant
                                    comp.setForeground(ModernUI.PRIMARY_TEXT);
                                } else {
                                    comp.setBackground(row % 2 == 0 ? Color.WHITE : new Color(247, 249, 252));
                                    comp.setForeground(ModernUI.PRIMARY_TEXT);
                                }
                            }
                        } else {
                            comp.setBackground(row % 2 == 0 ? Color.WHITE : new Color(247, 249, 252));
                            comp.setForeground(ModernUI.PRIMARY_TEXT);
                        }
                    }
                }
                if (comp instanceof JComponent) {
                    ((JComponent) comp).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                return comp;
            }
        };
        tableau.setDefaultRenderer(Object.class, alternatingRenderer);

        // Recherche en temps réel
        champRecherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrer();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrer();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrer();
            }

            private void filtrer() {
                String texte = champRecherche.getText();
                if (texte.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texte));
                }
            }
        });

        // Double-clic pour éditer
        tableau.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tableau.getSelectedRow();
                    if (row != -1) {
                        int modelRow = tableau.convertRowIndexToModel(row);
                        List<Agenda> evenementsList = modele.getEvenements();
                        if (modelRow < evenementsList.size()) {
                            Agenda evt = evenementsList.get(modelRow);
                            ouvrirFormulaire(evt);
                        }
                    }
                }
                // Single left-click: afficher menu rapide Modifier / Supprimer
                else if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                    int row = tableau.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        tableau.setRowSelectionInterval(row, row);
                        int modelRow = tableau.convertRowIndexToModel(row);
                        List<Agenda> evenementsList = modele.getEvenements();
                        if (modelRow < evenementsList.size()) {
                            Agenda evt = evenementsList.get(modelRow);
                            JPopupMenu menu = new JPopupMenu();
                            JMenuItem modifier = new JMenuItem("✏️ Modifier");
                            JMenuItem supprimer = new JMenuItem("🗑️ Supprimer");

                            // Déterminer si l'utilisateur courant est autorisé via la vue parente
                            boolean auth;
                            Component rootComp = SwingUtilities.getWindowAncestor(AgendaPanel.this);
                            if (rootComp instanceof AgendaView parentView) {
                                auth = parentView.getController().isAuthorized(evt);
                            } else {
                                auth = false;
                            }
                            modifier.setEnabled(auth);
                            supprimer.setEnabled(auth);
                            modifier.addActionListener(ev -> ouvrirFormulaire(evt));

                            supprimer.addActionListener(ev -> {
                                Component rootDelete = SwingUtilities.getWindowAncestor(AgendaPanel.this);
                                if (rootDelete instanceof AgendaView viewDelete) {
                                    int choix = JOptionPane.showConfirmDialog(
                                        AgendaPanel.this,
                                        "Voulez-vous vraiment supprimer l'événement '" + evt.getTitre() + "' ?",
                                        "Confirmation",
                                        JOptionPane.YES_NO_OPTION,
                                        JOptionPane.WARNING_MESSAGE
                                    );
                                    if (choix == JOptionPane.YES_OPTION) {
                                        if (viewDelete.getController().isAuthorized(evt)) {
                                            viewDelete.getController().supprimerEvenement(evt.getDate(), evt.getTitre());
                                            viewDelete.actualiserToutesLesVues();
                                            viewDelete.notifierAction("L'événement a été supprimé avec succès.");
                                        } else {
                                            JOptionPane.showMessageDialog(AgendaPanel.this,
                                                    "Action non autorisée : vous n'êtes pas le créateur de cet événement.",
                                                    "Autorisation requise",
                                                    JOptionPane.WARNING_MESSAGE);
                                        }
                                    }
                                }
                            });

                            menu.add(modifier);
                            menu.add(supprimer);
                            menu.addSeparator();

                            // Bouton partager
                            JMenuItem partager = new JMenuItem("🔗 Partager");
                            // Partage uniquement si autorisé
                            partager.setEnabled(auth);
                            partager.addActionListener(ev -> {
                                Component rootShare = SwingUtilities.getWindowAncestor(AgendaPanel.this);
                                if (rootShare instanceof AgendaView viewShare) {
                                    UserService us = new UserService();
                                    java.util.List<User> allUsers = us.loadAll();
                                    // Exclure l'utilisateur courant (responsable de l'événement) et ne garder que les users simples
                                    java.util.List<User> availableUsers = new java.util.ArrayList<>();
                                    for (User u : allUsers) {
                                        if (u.id != evt.getCreateurId() && "user".equalsIgnoreCase(u.role)) {
                                            availableUsers.add(u);
                                        }
                                    }
                                    PartageDialog pd = new PartageDialog((JFrame) rootShare, availableUsers);
                                    pd.setVisible(true);
                                    if (pd.estValide()) {
                                        java.util.List<Integer> selectedIds = pd.getSelectedUserIds();
                                        evt.setPartageAvec(new java.util.ArrayList<>(selectedIds));
                                        boolean ok = viewShare.getController().modifierEvenement(evt.getDate(), evt.getTitre(), evt);
                                        java.util.List<String> names = pd.getSelectedUsers();
                                        String namesStr = names.isEmpty() ? "(aucun)" : String.join(", ", names);
                                        if (ok) {
                                            viewShare.notifierAction("Événement partagé avec : " + namesStr);
                                            viewShare.actualiserToutesLesVues();
                                        } else {
                                            JOptionPane.showMessageDialog(AgendaPanel.this, "Impossible de partager : action non autorisée ou erreur.", "Erreur", JOptionPane.WARNING_MESSAGE);
                                        }
                                    }
                                }
                            });

                            menu.add(partager);
                            menu.show(tableau, e.getX(), e.getY());
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableau);
        scrollPane.setBorder(BorderFactory.createLineBorder(ModernUI.OUTLINE));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(ModernUI.WINDOW_BG);
        tableWrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        tableWrapper.add(scrollPane, BorderLayout.CENTER);

        add(headerWrapper, BorderLayout.NORTH);
        add(tableWrapper, BorderLayout.CENTER);
    }

    private void ouvrirFormulaire(Agenda evt) {
        Component root = SwingUtilities.getWindowAncestor(this);
        if (root instanceof AgendaView view) {
            // Capturer l'identifiant actuel (date + titre) avant édition
            java.time.LocalDate ancienneDate = evt.getDate();
            String ancienTitre = evt.getTitre();

            AgendaForm form = new AgendaForm((JFrame) root, evt, view.getCurrentUser());
            form.setVisible(true);
            if (form.estValide()) {
                if (form.estSupprime()) {
                    Agenda tmp = new Agenda(); tmp.setDate(ancienneDate); tmp.setTitre(ancienTitre);
                    if (view.getController().isAuthorized(tmp)) {
                        view.getController().supprimerEvenement(ancienneDate, ancienTitre);
                        view.notifierAction("Événement supprimé : '" + ancienTitre + "' le " + ancienneDate);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Action non autorisée : vous n'êtes pas le créateur de cet événement.",
                                "Autorisation requise",
                                JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    // Appliquer la modification via le controller
                    boolean ok = view.getController().modifierEvenement(ancienneDate, ancienTitre, form.getEvenement());
                    if (ok) {
                        view.notifierAction("Événement modifié : '" + form.getEvenement().getTitre() + "' le " + form.getEvenement().getDate());
                    }
                }
                view.actualiserToutesLesVues();
            }
        }
    }

    public void mettreAJour(List<Agenda> evenements) {
        modele.actualiser(evenements);
        sorter.setModel(modele);
    }

    // Retourne l'événement sélectionné dans le tableau (ou null)
    public Agenda getSelectedEvent() {
        int row = tableau.getSelectedRow();
        if (row == -1) return null;
        int modelRow = tableau.convertRowIndexToModel(row);
        List<Agenda> evts = modele.getEvenements();
        if (modelRow < 0 || modelRow >= evts.size()) return null;
        return evts.get(modelRow);
    }
}