package com.agenda.controller;

import com.agenda.model.Agenda;
import com.agenda.model.Event;
import com.agenda.model.Notification;
import com.agenda.model.User;
import com.agenda.service.EventService;
import com.agenda.service.NotificationService;
import com.agenda.service.UserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AgendaController {
    private final List<Agenda> evenements = new ArrayList<>();
    private final EventService eventService = new EventService();
    private final NotificationService notificationService = new NotificationService();
    private final UserService userService = new UserService();
    private int currentUserId = 0;

    public void setCurrentUserId(int id) { this.currentUserId = id; }

    public boolean isAuthorized(Agenda a) {
        if (a == null) return false;
        try {
            var cur = userService.findById(currentUserId);
            if (cur != null && cur.role != null) {
                // visitors can only view
                if (cur.role.equalsIgnoreCase("visitor")) return false;
                // admins can create, modify and delete all events
                if (cur.role.equalsIgnoreCase("admin")) return true;
            }
        } catch (Exception ignored) {}
        // regular users can act on events where they are responsable (owner) or participant
        if (a.getCreateurId() == currentUserId) return true;
        try {
            if (a.getPartageAvec() != null && a.getPartageAvec().contains(currentUserId)) return true;
        } catch (Exception ignored) {}
        return false;
    }

    public void rechargerEvenements() {
        // Vider la liste actuelle
        evenements.clear();

        // Recharger depuis le fichier
        for (Event e : eventService.loadAll()) {
            try {
                Agenda a = new Agenda();
                a.setTitre(e.titre);
                if (e.date != null && !e.date.isEmpty()) a.setDate(LocalDate.parse(e.date));
                a.setHeure(e.heure);
                a.setDescription(e.description);
                a.setCreateurId(e.responsable); // responsable est le créateur/admin de l'événement
                a.setEventId(e.event_id);

                // Convertir responsable ID en nom
                if (e.responsable > 0) {
                    User responsableUser = userService.findById(e.responsable);
                    if (responsableUser != null) {
                        a.setResponsable(responsableUser.nom);
                    }
                }

                // Convertir participants IDs en noms
                if (e.participants != null && !e.participants.isEmpty()) {
                    ArrayList<String> participantNames = new ArrayList<>();
                    ArrayList<Integer> partageIds = new ArrayList<>();
                    for (Integer userId : e.participants) {
                        User u = userService.findById(userId);
                        if (u != null) {
                            participantNames.add(u.nom);
                            // Tous les participants sont considérés comme partagés avec
                            if (userId != e.responsable) {
                                partageIds.add(userId);
                            }
                        }
                    }
                    a.setParticipants(participantNames);
                    a.setPartageAvec(partageIds);
                }

                evenements.add(a);
            } catch (Exception ex) {
                System.err.println("Erreur lors du chargement de l'événement: " + ex.getMessage());
            }
        }
    }

    public AgendaController() {
        // load persisted events and populate in-memory list
        rechargerEvenements();
    }

    public void ajouterEvenement(Agenda evt) {
        // persist d'abord
        try {
            int responsableId = evt.getCreateurId();

            // Construire la liste des participants (IDs) selon les règles de visibilité
            ArrayList<Integer> participantIds = new ArrayList<>();
            participantIds.add(responsableId); // Le responsable est toujours participant

            // Vérifier le rôle du créateur
            User creator = userService.findById(responsableId);
            boolean isAdmin = creator != null && "admin".equalsIgnoreCase(creator.role);

            if (isAdmin) {
                // Admin crée un événement → visible par tous les utilisateurs simples
                for (User u : userService.loadAll()) {
                    if ("user".equalsIgnoreCase(u.role) && !participantIds.contains(u.id)) {
                        participantIds.add(u.id);
                    }
                }
            } else {
                // Utilisateur simple crée un événement → visible pour lui, l'admin, et les utilisateurs choisis
                // Ajouter l'admin automatiquement
                for (User u : userService.loadAll()) {
                    if ("admin".equalsIgnoreCase(u.role) && !participantIds.contains(u.id)) {
                        participantIds.add(u.id);
                        break; // Il ne devrait y avoir qu'un admin
                    }
                }

                // Ajouter les participants sélectionnés depuis la liste des noms
                if (evt.getParticipants() != null) {
                    for (String participantName : evt.getParticipants()) {
                        User u = userService.findByName(participantName);
                        if (u != null && "user".equalsIgnoreCase(u.role) && !participantIds.contains(u.id)) {
                            participantIds.add(u.id);
                        }
                    }
                }
            }

            // Ajouter aussi les utilisateurs avec qui l'événement est partagé (pour compatibilité)
            if (evt.getPartageAvec() != null) {
                for (Integer userId : evt.getPartageAvec()) {
                    if (!participantIds.contains(userId)) {
                        participantIds.add(userId);
                    }
                }
            }

            Event e = new Event(0, evt.getTitre(),
                evt.getDate() != null ? evt.getDate().toString() : "",
                evt.getHeure() != null ? evt.getHeure() : "",
                evt.getDescription() != null ? evt.getDescription() : "",
                responsableId,
                participantIds);

            Event saved = eventService.addEvent(e);
            evt.setEventId(saved.event_id);

            // Recharge les événements depuis le fichier pour synchroniser
            rechargerEvenements();
            String creatorName = "";
            try { 
                var cu = userService.findById(responsableId); 
                if (cu != null) creatorName = cu.nom; 
            } catch (Exception ignored) {}
            
            // Notifier tous les participants sauf le responsable lors de la création
            for (Integer uid : participantIds) {
                if (uid != responsableId) {
                    Notification n = new Notification(0, uid, 
                        creatorName + " a partagé l'événement '" + evt.getTitre() + "' avec vous", false);
                    try { 
                        notificationService.addNotification(n); 
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void supprimerEvenement(LocalDate date, String titre) {
        // find matching events to remove and delete persisted
        List<Agenda> toRemove = new ArrayList<>();
        for (Agenda a : evenements) {
            if (a.getDate() != null && a.getDate().equals(date) && a.getTitre() != null && a.getTitre().equalsIgnoreCase(titre)) {
                // only mark for removal if current user is authorized
                if (isAuthorized(a)) toRemove.add(a);
            }
        }
        for (Agenda a : toRemove) {
            evenements.remove(a);
            try {
                if (a.getEventId() != 0) eventService.deleteEvent(a.getEventId());
            } catch (Exception ignored) {}
        }

        // Recharger les événements depuis le fichier pour synchroniser
        rechargerEvenements();
    }

    // Méthode pour trouver un événement sans filtrage d'utilisateur (pour drag & drop)
    public Agenda findEventByDetails(String titre, LocalDate date, String heure) {
        for (Agenda evt : evenements) {
            if (evt.getTitre() != null && evt.getTitre().equals(titre) &&
                evt.getDate() != null && evt.getDate().equals(date) &&
                evt.getHeure() != null && evt.getHeure().equals(heure)) {
                return evt;
            }
        }
        return null;
    }

    public List<Agenda> getEvenements() {
        if (currentUserId == 0) {
            return new ArrayList<>(evenements); // Si pas d'utilisateur connecté, retourner tous les événements
        }
        // Filtrer pour n'afficher que les événements où l'utilisateur est responsable ou participant
        List<Agenda> filtered = new ArrayList<>();
        for (Agenda evt : evenements) {
            // L'utilisateur voit les événements où il est responsable (createur) ou participant
            if (evt.getCreateurId() == currentUserId) {
                filtered.add(evt);
            } else {
                // Vérifier si l'utilisateur est dans les participants
                if (evt.getPartageAvec() != null && evt.getPartageAvec().contains(currentUserId)) {
                    filtered.add(evt);
                }
            }
        }
        return filtered;
    }

    public List<Agenda> getEvenementsDuJour(LocalDate date) {
        List<Agenda> duJour = new ArrayList<>();
        List<Agenda> filtered = getEvenements(); // Utiliser la méthode filtrée
        for (Agenda evt : filtered) {
            if (evt.getDate() != null && evt.getDate().equals(date)) {
                duJour.add(evt);
            }
        }
        duJour.sort((a, b) -> {
            String h1 = a.getHeure() != null ? a.getHeure() : "00:00";
            String h2 = b.getHeure() != null ? b.getHeure() : "00:00";
            return h1.compareTo(h2);
        });
        return duJour;
    }

    /**
     * Retourne tous les événements du jour, sans filtrage lié à l'utilisateur courant.
     */
    public List<Agenda> getAllEvenementsDuJour(LocalDate date) {
        List<Agenda> duJour = new ArrayList<>();
        for (Agenda evt : evenements) {
            if (evt.getDate() != null && evt.getDate().equals(date)) {
                duJour.add(evt);
            }
        }
        duJour.sort((a, b) -> {
            String h1 = a.getHeure() != null ? a.getHeure() : "00:00";
            String h2 = b.getHeure() != null ? b.getHeure() : "00:00";
            return h1.compareTo(h2);
        });
        return duJour;
    }

    /**
     * Modifie un événement identifié par sa date et son titre.
     * Retourne true si un événement a été trouvé et modifié.
     */
    public boolean modifierEvenement(LocalDate ancienneDate, String ancienTitre, Agenda evenementMisAJour) {
        for (Agenda e : evenements) {
            if (e.getDate() != null && e.getDate().equals(ancienneDate) && e.getTitre() != null && e.getTitre().equalsIgnoreCase(ancienTitre)) {
                // permission check
                if (!isAuthorized(e)) return false;

                e.setTitre(evenementMisAJour.getTitre());
                e.setDate(evenementMisAJour.getDate());
                e.setHeure(evenementMisAJour.getHeure());
                e.setResponsable(evenementMisAJour.getResponsable());
                e.setDescription(evenementMisAJour.getDescription());
                e.setParticipants(evenementMisAJour.getParticipants());
                
                // persist update
                try {
                    int responsableId = e.getCreateurId();
                    
                    // Construire la liste des participants (IDs)
                    ArrayList<Integer> participantIds = new ArrayList<>();
                    participantIds.add(responsableId); // Le responsable est toujours participant
                    
                    // Ajouter les participants depuis la liste des noms
                    if (evenementMisAJour.getParticipants() != null) {
                        for (String participantName : evenementMisAJour.getParticipants()) {
                            User u = userService.findByName(participantName);
                            if (u != null && !participantIds.contains(u.id)) {
                                participantIds.add(u.id);
                            }
                        }
                    }
                    
                    // Ajouter aussi les utilisateurs avec qui l'événement est partagé
                    if (evenementMisAJour.getPartageAvec() != null) {
                        for (Integer userId : evenementMisAJour.getPartageAvec()) {
                            if (!participantIds.contains(userId)) {
                                participantIds.add(userId);
                            }
                        }
                    }
                    
                    Event ev = new Event(e.getEventId(), e.getTitre(), 
                        e.getDate() != null ? e.getDate().toString() : "", 
                        e.getHeure() != null ? e.getHeure() : "",
                        e.getDescription() != null ? e.getDescription() : "",
                        responsableId, 
                        participantIds);
                    
                    eventService.updateEvent(ev);
                    
                    // Notifier les nouveaux participants ajoutés
                    String creatorName = "";
                    try { 
                        var cu = userService.findById(responsableId); 
                        if (cu != null) creatorName = cu.nom; 
                    } catch (Exception ignored) {}
                    
                    // Notifier tous les participants sauf le responsable lors de la modification/partage
                    for (Integer uid : participantIds) {
                        if (uid != responsableId) {
                            Notification n = new Notification(0, uid, 
                                creatorName + " a partagé l'événement '" + e.getTitre() + "' avec vous", false);
                            try { 
                                notificationService.addNotification(n); 
                            } catch (Exception ignored) {}
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

                // Recharger les événements depuis le fichier pour synchroniser
                rechargerEvenements();
                return true;
            }
        }
        return false;
    }
}
