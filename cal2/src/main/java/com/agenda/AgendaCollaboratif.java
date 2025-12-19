package com.agenda;

import com.agenda.auth.AuthDialog;
import com.agenda.model.User;
import com.agenda.view.AgendaView;
import javax.swing.SwingUtilities;

public class AgendaCollaboratif {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AuthDialog auth = new AuthDialog();
            User user = auth.showLogin(null);
            if (user == null) {
                // offer signup
                int choice = javax.swing.JOptionPane.showConfirmDialog(null, "Pas de connexion - Inscription ?", "Connexion requise", javax.swing.JOptionPane.YES_NO_OPTION);
                if (choice == javax.swing.JOptionPane.YES_OPTION) {
                    user = auth.showSignup(null);
                }
            }
            if (user != null) {
                new AgendaView(user);
            }
        });
    }
}