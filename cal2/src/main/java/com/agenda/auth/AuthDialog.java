package com.agenda.auth;

import com.agenda.model.User;
import com.agenda.service.UserService;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class AuthDialog {
    private final UserService userService = new UserService();

    public User showLogin(Component parent) {
        LoginPanel login = new LoginPanel(userService);
        Object[] options = {"Se connecter", "S'inscrire", "Annuler"};
        while (true) {
            int res = JOptionPane.showOptionDialog(parent, login.getPanel(), "Connexion",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (res == 0) { // Se connecter
                String email = login.getEmail();
                String pass = login.getPassword();
                if (email == null || email.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(parent, "Veuillez remplir tous les champs.", "Erreur", JOptionPane.ERROR_MESSAGE);
                    // continue loop to allow correction
                    continue;
                }
                User u = userService.findByEmailAndPassword(email, pass);
                if (u != null) return u;
                JOptionPane.showMessageDialog(parent, "Identifiants invalides.", "Erreur", JOptionPane.ERROR_MESSAGE);
                // allow retry
                continue;
            } else if (res == 1) { // S'inscrire
                User created = showSignup(parent);
                if (created != null) return created; // if signup succeeded, return the new user (logged in)
                // otherwise show login again
                continue;
            } else { // Annuler or closed
                return null;
            }
        }
    }

    public User showSignup(Component parent) {
        SignupPanel signup = new SignupPanel(userService);
        int res = JOptionPane.showConfirmDialog(parent, signup.getPanel(), "Inscription", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                User u = signup.buildUser();
                if (u.nom == null || u.nom.trim().isEmpty() || 
                    u.email == null || u.email.trim().isEmpty() || 
                    u.password == null || u.password.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(parent, "Tous les champs sont obligatoires.", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                userService.addUser(u);
                JOptionPane.showMessageDialog(parent, "Compte créé avec succès ! Vous pouvez maintenant vous connecter.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                return u;
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, "Erreur en sauvegardant l'utilisateur.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
        return null;
    }
}
