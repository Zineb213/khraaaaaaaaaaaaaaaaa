package com.agenda.model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Agenda {
    private String titre;
    private LocalDate date;
    private String heure;
    private String responsable;
    private String description;
    private ArrayList<String> participants;
    // New fields for persistence/authorization
    private int eventId = 0;
    private int createurId = 0;
    private ArrayList<Integer> partageAvec = new ArrayList<>();

    public Agenda() {
        this.participants = new ArrayList<>();
    }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ArrayList<String> getParticipants() { return participants; }
    public void setParticipants(ArrayList<String> participants) { this.participants = participants; }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public int getCreateurId() { return createurId; }
    public void setCreateurId(int createurId) { this.createurId = createurId; }

    public ArrayList<Integer> getPartageAvec() { return partageAvec; }
    public void setPartageAvec(ArrayList<Integer> partageAvec) { this.partageAvec = partageAvec; }
}