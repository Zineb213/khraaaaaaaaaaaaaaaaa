package com.agenda.view;

import com.agenda.controller.AgendaController;
import com.agenda.model.Agenda;
import com.agenda.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class HebdoPanel extends JPanel {
    private final AgendaController controller;
    private final Map<LocalDate, JTextPane> zoneParDate = new HashMap<>();
    private Agenda selectedEvent;

    public HebdoPanel(AgendaController controller) {
        this.controller = controller;
        setLayout(new GridLayout(1, 7, 5, 5));
        setBackground(new Color(245, 245, 245)); // Fond gris clair

        LocalDate aujourd = LocalDate.now();
        LocalDate lundi = aujourd.minusDays(aujourd.getDayOfWeek().getValue() - 1);

        for (int i = 0; i < 7; i++) {
            LocalDate date = lundi.plusDays(i);
            JTextPane zone = createZoneForDate(date);
            zoneParDate.put(date, zone);
            add(zone);
        }
    }

    private JTextPane createZoneForDate(LocalDate date) {
        JTextPane zone = new JTextPane();
        zone.setContentType("text/html");
        zone.setEditable(false);
        zone.setBackground(Color.WHITE);
        zone.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Menu contextuel
        zone.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    selectedEvent = findEventAtPosition(date, e.getY());
                    showContextMenu(zone, e);
                } else if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    // Double-clic pour ajouter un événement
                    Component rootAdd = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                    if (rootAdd instanceof AgendaView viewAdd) {
                        int choice = JOptionPane.showConfirmDialog(
                            HebdoPanel.this,
                            "Voulez-vous ajouter un événement le " + date + " ?",
                            "Ajouter un événement",
                            JOptionPane.YES_NO_OPTION);
                        if (choice == JOptionPane.YES_OPTION) {
                            AgendaForm form = new AgendaForm((JFrame) rootAdd, date, null, viewAdd.getCurrentUser());
                            form.setVisible(true);
                            if (form.estValide()) {
                                Agenda newEvt = form.getEvenement();
                                controller.ajouterEvenement(newEvt);
                                SwingUtilities.invokeLater(() -> {
                                    Component rootUpdate = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                                    if (rootUpdate instanceof AgendaView viewUpdate) {
                                        viewUpdate.actualiserToutesLesVues();
                                    }
                                });
                            }
                        }
                    }
                }
            }
        });

        actualiserAffichagePourDate(date);
        return zone;
    }

    private void showContextMenu(JTextPane zone, MouseEvent e) {
        JPopupMenu menu = new JPopupMenu();

        if (selectedEvent != null) {
            JMenuItem modifier = new JMenuItem("Modifier");
            JMenuItem supprimer = new JMenuItem("Supprimer");
            boolean auth = controller.isAuthorized(selectedEvent);
            modifier.setEnabled(auth);
            supprimer.setEnabled(auth);

            modifier.addActionListener(ev -> {
                Component rootModify = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                User currentUserModify = null;
                if (rootModify instanceof AgendaView viewModify) {
                    currentUserModify = viewModify.getCurrentUser();
                }
                AgendaForm form = new AgendaForm((JFrame) rootModify, selectedEvent, currentUserModify);
                form.setVisible(true);
                if (form.estValide()) {
                    if (form.estSupprime()) {
                        controller.supprimerEvenement(selectedEvent.getDate(), selectedEvent.getTitre());
                        Component rootDelete = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                        if (rootDelete instanceof AgendaView viewDelete) {
                            viewDelete.notifierAction("Événement supprimé : '" + selectedEvent.getTitre() + "' le " + selectedEvent.getDate());
                        }
                    } else {
                        boolean ok = controller.modifierEvenement(selectedEvent.getDate(), selectedEvent.getTitre(), form.getEvenement());
                        if (ok) {
                            Component rootUpdate = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                            if (rootUpdate instanceof AgendaView viewUpdate) {
                                viewUpdate.notifierAction("Événement modifié : '" + form.getEvenement().getTitre() + "' le " + form.getEvenement().getDate());
                                viewUpdate.actualiserToutesLesVues();
                            }
                        }
                    }
                }
            });

            supprimer.addActionListener(ev -> {
                int choix = JOptionPane.showConfirmDialog(
                    HebdoPanel.this,
                    "Voulez-vous vraiment supprimer cet événement ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (choix == JOptionPane.YES_OPTION) {
                    controller.supprimerEvenement(selectedEvent.getDate(), selectedEvent.getTitre());
                    Component rootDelete = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                    if (rootDelete instanceof AgendaView viewDelete) {
                        viewDelete.notifierAction("Événement supprimé avec succès.");
                        viewDelete.actualiserToutesLesVues();
                    }
                }
            });

            menu.add(modifier);
            menu.add(supprimer);
        } else {
            // Ajouter un événement
            JMenuItem ajouter = new JMenuItem("Ajouter un événement");
            ajouter.addActionListener(ev -> {
                Component rootAdd = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                User currentUserAdd = null;
                if (rootAdd instanceof AgendaView viewAdd) {
                    currentUserAdd = viewAdd.getCurrentUser();
                }
                AgendaForm form = new AgendaForm((JFrame) rootAdd, currentUserAdd);
                form.setVisible(true);
                if (form.estValide()) {
                    Agenda evt = form.getEvenement();
                    controller.ajouterEvenement(evt);
                    SwingUtilities.invokeLater(() -> {
                        Component rootRefresh = SwingUtilities.getWindowAncestor(HebdoPanel.this);
                        if (rootRefresh instanceof AgendaView viewRefresh) {
                            viewRefresh.actualiserToutesLesVues();
                        }
                    });
                }
            });
            menu.add(ajouter);
        }

        menu.show(zone, e.getX(), e.getY());
    }

    private Agenda findEventAtPosition(LocalDate date, int y) {
        List<Agenda> evenementsDuJour = controller.getEvenementsDuJour(date);
        if (!evenementsDuJour.isEmpty()) {
            // Simple heuristic: return first event
            return evenementsDuJour.get(0);
        }
        return null;
    }

    private void actualiserAffichagePourDate(LocalDate date) {
        JTextPane zone = zoneParDate.get(date);
        if (zone == null) return;

        List<Agenda> evenements = controller.getEvenementsDuJour(date);
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='padding: 5px;'>");
        html.append("<h3>").append(date.getDayOfMonth()).append("</h3>");

        for (Agenda evt : evenements) {
            Component rootColor = SwingUtilities.getWindowAncestor(HebdoPanel.this);
            boolean isCurrentUserEvent = false;
            if (rootColor instanceof AgendaView viewColor) {
                isCurrentUserEvent = evt.getCreateurId() == viewColor.getCurrentUser().id;
            }

            String color = isCurrentUserEvent ? "#2E7D32" : "#6B7785";
            String bgColor = isCurrentUserEvent ? "#E8F5E9" : "#F2F4F6";

            html.append("<div style='background-color: ").append(bgColor).append("; padding: 4px; margin: 2px; border-left: 3px solid ").append(color).append("; border-radius: 3px;'>");
            html.append("<b style='color: ").append(color).append(";'>").append(evt.getHeure() != null ? evt.getHeure() : "").append(" - ").append(evt.getTitre()).append("</b>");
            html.append("</div>");
        }

        html.append("</body></html>");
        zone.setText(html.toString());
    }

    public void actualiser() {
        for (LocalDate date : zoneParDate.keySet()) {
            actualiserAffichagePourDate(date);
        }
    }

    public Agenda getSelectedEvent() {
        return selectedEvent;
    }

    public void setCurrentUserId(int userId) {
        // Not used in this implementation
    }

    public void setVisitorMode(boolean visitor) {
        // Not used in this implementation
    }
}