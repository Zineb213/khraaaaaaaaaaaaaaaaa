package com.agenda.service;

import com.agenda.model.User;
import com.agenda.storage.JsonStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserService {
    private final String path = "data/users.json";

    public List<User> loadAll() {
        try {
            String raw = JsonStorage.readRaw(path).trim();
            List<User> out = new ArrayList<>();
            Pattern p = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher m = p.matcher(raw);
            while (m.find()) {
                String obj = "{" + m.group(1) + "}";
                out.add(User.fromJson(obj));
            }
            return out;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public void saveAll(List<User> users) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < users.size(); i++) {
            if (i > 0) sb.append(",\n");
            sb.append(users.get(i).toJson());
        }
        sb.append("\n]");
        JsonStorage.writeRaw(path, sb.toString());
    }

    public User findByEmailAndPassword(String email, String password) {
        for (User u : loadAll()) {
            if (u.email != null && u.email.equalsIgnoreCase(email) && u.password != null && u.password.equals(password)) {
                return u;
            }
        }
        return null;
    }

    public User addUser(User u) throws IOException {
        List<User> users = loadAll();
        int next = 1;
        for (User ex : users) next = Math.max(next, ex.id + 1);
        u.id = next;
        users.add(u);
        saveAll(users);
        return u;
    }

    public List<String> getAllNames() {
        List<String> names = new ArrayList<>();
        for (User u : loadAll()) names.add(u.nom);
        return names;
    }

    public User findByName(String nom) {
        for (User u : loadAll()) {
            if (u.nom != null && u.nom.equalsIgnoreCase(nom)) return u;
        }
        return null;
    }

    public User findById(int id) {
        for (User u : loadAll()) {
            if (u.id == id) return u;
        }
        return null;
    }
}
