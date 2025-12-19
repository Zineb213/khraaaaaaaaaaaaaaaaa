package com.agenda.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Notification {
    public int notif_id;
    public int user_id;
    public String message;
    public boolean lu;

    public Notification() {}

    public Notification(int notif_id, int user_id, String message, boolean lu) {
        this.notif_id = notif_id;
        this.user_id = user_id;
        this.message = message;
        this.lu = lu;
    }

    public String toJson() {
        return String.format("{\n  \"notif_id\": %d,\n  \"user_id\": %d,\n  \"message\": \"%s\",\n  \"lu\": %s\n}", notif_id, user_id, escape(message), lu ? "true" : "false");
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static Notification fromJson(String json) {
        Notification n = new Notification();
        n.notif_id = extractInt(json, "notif_id", 0);
        n.user_id = extractInt(json, "user_id", 0);
        n.message = extractString(json, "message");
        n.lu = extractBoolean(json, "lu", false);
        return n;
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

    private static boolean extractBoolean(String json, String key, boolean def) {
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(json);
        if (m.find()) return "true".equalsIgnoreCase(m.group(1));
        return def;
    }
}
