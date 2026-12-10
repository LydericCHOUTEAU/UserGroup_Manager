package fr.ubs.users.model;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class JSONFileReader {
    private File file;
    private List<Group> groups;
    private List<User> users;

    public JSONFileReader(File f) throws IOException {
        this.file = f;
        if (!f.exists() || !f.canRead()) {
            throw new IOException("File does not exist or cannot be read: " + f.getAbsolutePath());
        }
        parseFile();
    }

    private void parseFile() throws IOException {
        String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        JSONObject root = new JSONObject(content);

        // groups
        this.groups = new ArrayList<>();
        JSONArray groupsArray = root.optJSONArray("groups");
        if (groupsArray != null) {
            for (int i = 0; i < groupsArray.length(); i++) {
                JSONObject g = groupsArray.optJSONObject(i);
                if (g == null) continue;
                // Use Group.fromJSON to build Group instance
                Group group = Group.fromJSON(g);
                if (group != null) this.groups.add(group);
            }
        }

        // users
        this.users = new ArrayList<>();
        JSONArray usersArray = root.optJSONArray("users");
        if (usersArray != null) {
            for (int i = 0; i < usersArray.length(); i++) {
                JSONObject u = usersArray.optJSONObject(i);
                if (u == null) continue;
                // Use User.fromJson to build User instance
                User user = User.fromJson(u);
                if (user != null) this.users.add(user);
            }
        }
    }

    public List<Group> getGroups() {
        if (groups == null) {
            return new ArrayList<>();
        } else {
            return new ArrayList<>(groups);
        }
    }

    public List<User> getUsers() {
        if (users == null) {
            return new ArrayList<>();
        } else {
            return new ArrayList<>(users);
        }

    }

    @Override
    public String toString() {
        return "Groups: " + (groups == null ? "[]" : groups.toString()) +
                "\nUsers: " + (users == null ? "[]" : users.toString());
    }
}
