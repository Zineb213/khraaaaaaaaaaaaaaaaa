package com.agenda.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class User {
    public int id;
    public String nom;
    public String email;
    public String password;
    public String role; // "admin" or "user"

    public User() {}

    public User(int id, String nom, String email, String password, String role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String toJson() {
        return String.format("{\n  \"id\": %d,\n  \"nom\": \"%s\",\n  \"email\": \"%s\",\n  \"password\": \"%s\",\n  \"role\": \"%s\"\n}", id, escape(nom), escape(email), escape(password), escape(role));
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // Very small parser: expects keys present in the JSON object string
    public static User fromJson(String json) {
        User u = new User();
        u.id = extractInt(json, "id", 0);
        u.nom = extractString(json, "nom");
        u.email = extractString(json, "email");
        u.password = extractString(json, "password");
        u.role = extractString(json, "role");
        return u;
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
