package com.agenda.service;

import com.agenda.model.Notification;
import com.agenda.storage.JsonStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NotificationService {
    private final String path = "data/notifications.json";

    public List<Notification> loadAll() {
        try {
            String raw = JsonStorage.readRaw(path).trim();
            List<Notification> out = new ArrayList<>();
            Pattern p = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher m = p.matcher(raw);
            while (m.find()) {
                String obj = "{" + m.group(1) + "}";
                out.add(Notification.fromJson(obj));
            }
            return out;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public void saveAll(List<Notification> notes) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < notes.size(); i++) {
            if (i > 0) sb.append(",\n");
            sb.append(notes.get(i).toJson());
        }
        sb.append("\n]");
        JsonStorage.writeRaw(path, sb.toString());
    }

    public Notification addNotification(Notification n) throws IOException {
        List<Notification> notes = loadAll();
        int next = 1;
        for (Notification ex : notes) next = Math.max(next, ex.notif_id + 1);
        n.notif_id = next;
        notes.add(n);
        saveAll(notes);
        return n;
    }

    public List<Notification> getForUser(int userId) {
        List<Notification> res = new ArrayList<>();
        for (Notification n : loadAll()) if (n.user_id == userId) res.add(n);
        return res;
    }

    public void markAsRead(int notifId) throws IOException {
        List<Notification> notes = loadAll();
        for (Notification n : notes) {
            if (n.notif_id == notifId) {
                n.lu = true;
                break;
            }
        }
        saveAll(notes);
    }
}
