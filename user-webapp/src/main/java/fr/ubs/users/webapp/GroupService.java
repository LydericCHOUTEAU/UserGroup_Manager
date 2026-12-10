package fr.ubs.users.webapp;

import fr.ubs.users.model.Group;
import fr.ubs.users.model.JSONFileReader;
import fr.ubs.users.model.JSONFileWriter;
import fr.ubs.users.model.User;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GroupService {

    private String dataResource = System.getProperty(
            "data.file", System.getenv().getOrDefault("DATA_FILE", "../data.json"));

    public GroupService() {
    }

    public GroupService(String file) {
        this.dataResource = file;
    }

    public List<Group> findAllGroups() throws IOException {
        File f = new File(dataResource);
        JSONFileReader reader = new JSONFileReader(f);
        return reader.getGroups();
    }

    public List<Group> searchGroup(String keyword) throws IOException {
        if (keyword == null || keyword.isEmpty()) return findAllGroups();
        String k = keyword.toLowerCase();
        List<Group> all = findAllGroups();
        List<Group> res = new ArrayList<>();
        for (Group g : all) {
            if (g == null) continue;
            try {
                if (g.toString() != null && g.toString().toLowerCase().contains(k)) { res.add(g); continue; }
            } catch (Exception ignored) {}
            try {
                if (g.getName() != null && g.getName().toLowerCase().contains(k)) { res.add(g); continue; }
            } catch (Exception ignored) {}
        }
        return res;
    }

    public void saveGroups(List<Group> groups) throws IOException {
        File f = new File(dataResource);
        List<User> users = new ArrayList<>();
        try {
            JSONFileReader reader = new JSONFileReader(f);
            users = reader.getUsers();
        } catch (IOException ignored) {
        }
        JSONFileWriter writer = new JSONFileWriter(f);
        writer.writeData(groups, users);
        writer.close();
    }
}
