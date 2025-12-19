package com.agenda.model;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Event {
    public int event_id;
    public String titre;
    public String date; // YYYY-MM-DD
    public String heure; // HH:mm
    public String description;
    public int responsable; // ID de l'utilisateur responsable
    public List<Integer> participants = new ArrayList<>(); // Liste d'IDs d'utilisateurs

    public Event() {}

    public Event(int event_id, String titre, String date, String heure, String description, int responsable, List<Integer> participants) {
        this.event_id = event_id;
        this.titre = titre;
        this.date = date;
        this.heure = heure != null ? heure : "";
        this.description = description != null ? description : "";
        this.responsable = responsable;
        if (participants != null) this.participants = participants;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"event_id\": ").append(event_id).append(",\n");
        sb.append("  \"titre\": \"").append(escape(titre)).append("\",\n");
        sb.append("  \"date\": \"").append(escape(date)).append("\",\n");
        sb.append("  \"heure\": \"").append(escape(heure != null ? heure : "")).append("\",\n");
        sb.append("  \"description\": \"").append(escape(description != null ? description : "")).append("\",\n");
        sb.append("  \"responsable\": ").append(responsable).append(",\n");
        sb.append("  \"participants\": [");
        for (int i = 0; i < participants.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(participants.get(i));
        }
        sb.append("]\n}");
        return sb.toString();
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static Event fromJson(String json) {
        Event e = new Event();
        e.event_id = extractInt(json, "event_id", 0);
        e.titre = extractString(json, "titre");
        e.date = extractString(json, "date");
        e.heure = extractString(json, "heure");
        e.description = extractString(json, "description");
        e.responsable = extractInt(json, "responsable", 0);
        e.participants = extractIntArray(json, "participants");
        
        // Migration: si createur_id existe mais pas responsable, l'utiliser
        if (e.responsable == 0) {
            int createurId = extractInt(json, "createur_id", 0);
            if (createurId > 0) {
                e.responsable = createurId;
                // Ajouter le responsable aux participants s'il n'y est pas
                if (e.participants == null) e.participants = new ArrayList<>();
                if (!e.participants.contains(createurId)) {
                    e.participants.add(createurId);
                }
            }
        }
        
        // Migration: si partage_avec existe mais pas participants, l'utiliser
        if ((e.participants == null || e.participants.isEmpty())) {
            List<Integer> partageAvec = extractIntArray(json, "partage_avec");
            if (partageAvec != null && !partageAvec.isEmpty()) {
                e.participants = partageAvec;
                // S'assurer que le responsable est aussi dans les participants
                if (e.responsable > 0 && !e.participants.contains(e.responsable)) {
                    e.participants.add(e.responsable);
                }
            }
        }
        
        return e;
    }

    private static List<Integer> extractIntArray(String json, String key) {
        List<Integer> out = new ArrayList<>();
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) {
            String inner = m.group(1).trim();
            if (!inner.isEmpty()) {
                String[] parts = inner.split("\\s*,\\s*");
                for (String s : parts) {
                    try { 
                        String clean = s.trim();
                        out.add(Integer.parseInt(clean)); 
                    } catch (Exception ex) {}
                }
            }
        }
        return out;
    }

    private static String extractString(String json, String key) {
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*\\\"(.*?)\\\"", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        return "";
    }

    private static int extractInt(String json, String key, int def) {
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        if (m.find()) return Integer.parseInt(m.group(1));
        return def;
    }
}
