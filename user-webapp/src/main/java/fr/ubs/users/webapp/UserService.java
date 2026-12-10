package fr.ubs.users.webapp;

import fr.ubs.users.model.Group;
import fr.ubs.users.model.JSONFileReader;
import fr.ubs.users.model.JSONFileWriter;
import fr.ubs.users.model.User;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    private final String dataResource = System.getProperty(
            "data.file", System.getenv().getOrDefault("DATA_FILE", "../data.json"));

    public UserService() {
    }

    public List<User> findAllUsers() throws IOException {
        File f = new File(dataResource);
        JSONFileReader reader = new JSONFileReader(f);
        return reader.getUsers();
    }

    public List<User> searchUser(String keyword) throws IOException {
        if (keyword == null || keyword.isEmpty()) return findAllUsers();
        String k = keyword.toLowerCase();
        List<User> all = findAllUsers();
        List<User> res = new ArrayList<>();
        for (User u : all) {
            if (u == null) continue;
            try {
                if (u.toString() != null && u.toString().toLowerCase().contains(k)) {
                    res.add(u);
                    continue;
                }
            } catch (Exception ignored) {}
            try {
                if (u.getLogin() != null && u.getLogin().toLowerCase().contains(k)) { res.add(u); continue; }
            } catch (Exception ignored) {}
            try {
                if (u.getDescription() != null && u.getDescription().toLowerCase().contains(k)) { res.add(u); continue; }
            } catch (Exception ignored) {}
        }
        return res;
    }

    public void saveUsers(List<User> users) throws IOException {
        File f = new File(dataResource);
        List<Group> groups = new ArrayList<>();
        try {
            JSONFileReader reader = new JSONFileReader(f);
            groups = reader.getGroups();
        } catch (IOException ignored) {
        }
        JSONFileWriter writer = new JSONFileWriter(f);
        writer.writeData(groups, users);
        writer.close();
    }
}
