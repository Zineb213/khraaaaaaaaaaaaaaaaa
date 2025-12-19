package com.agenda.service;

import com.agenda.model.Event;
import com.agenda.storage.JsonStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EventService {
    private final String path = "data/events.json";

    public List<Event> loadAll() {
        try {
            String raw = JsonStorage.readRaw(path).trim();
            List<Event> out = new ArrayList<>();
            Pattern p = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher m = p.matcher(raw);
            while (m.find()) {
                String obj = "{" + m.group(1) + "}";
                out.add(Event.fromJson(obj));
            }
            return out;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public void saveAll(List<Event> events) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < events.size(); i++) {
            if (i > 0) sb.append(",\n");
            sb.append(events.get(i).toJson());
        }
        sb.append("\n]");
        JsonStorage.writeRaw(path, sb.toString());
    }

    public Event addEvent(Event e) throws IOException {
        List<Event> events = loadAll();
        int next = 1;
        for (Event ex : events) next = Math.max(next, ex.event_id + 1);
        e.event_id = next;
        events.add(e);
        saveAll(events);
        return e;
    }

    public List<Event> getEventsForUser(int userId) {
        List<Event> res = new ArrayList<>();
        for (Event e : loadAll()) {
            // Un utilisateur voit les événements où il est responsable ou participant
            if (e.responsable == userId || (e.participants != null && e.participants.contains(userId))) {
                res.add(e);
            }
        }
        return res;
    }

    public void updateEvent(Event updated) throws IOException {
        List<Event> events = loadAll();
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).event_id == updated.event_id) {
                events.set(i, updated);
                saveAll(events);
                return;
            }
        }
    }

    public void deleteEvent(int eventId) throws IOException {
        List<Event> events = loadAll();
        events.removeIf(ev -> ev.event_id == eventId);
        saveAll(events);
    }
}
