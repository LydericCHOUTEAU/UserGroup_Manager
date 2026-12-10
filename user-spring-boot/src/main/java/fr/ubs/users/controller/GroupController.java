package fr.ubs.users.controller;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Value("${data.file}")
    private String dataFilePath;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$");

    @GetMapping("/")
    public ResponseEntity<String> findAll() throws IOException {
        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        JSONArray array = root.optJSONArray("groups");
        if (array == null) {
            array = new JSONArray();
        }
        return ResponseEntity.ok().header("Content-Type", "application/json").body(array.toString());
    }

    @PostMapping("/")
    public ResponseEntity<String> addGroup(@RequestBody Map<String, Object> payload) throws IOException {
        if (payload == null) return ResponseEntity.badRequest().body("invalid data");
        Object gidObj = payload.get("gid");
        Object nameObj = payload.get("name");
        if (!(gidObj instanceof Number) || !(nameObj instanceof String)) {
            return ResponseEntity.badRequest().body("invalid data");
        }
        int gid = ((Number) gidObj).intValue();
        String name = ((String) nameObj).trim();
        if (gid < 0) return ResponseEntity.badRequest().body("invalid data");
        if (name.isEmpty() || !NAME_PATTERN.matcher(name).matches()) return ResponseEntity.badRequest().body("invalid data");

        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        JSONArray groups = root.optJSONArray("groups");
        if (groups == null) {
            groups = new JSONArray();
            root.put("groups", groups);
        }
        if (root.optJSONArray("users") == null) {
            root.put("users", new JSONArray());
        }

        for (int i = 0; i < groups.length(); i++) {
            JSONObject g = groups.optJSONObject(i);
            if (g == null) continue;
            int existingGid = g.optInt("gid", Integer.MIN_VALUE);
            String existingName = g.optString("name", null);
            if (existingGid == gid || (existingName != null && existingName.equalsIgnoreCase(name))) {
                return ResponseEntity.status(409).body("unauthorized operation");
            }
        }

        JSONObject newGroup = new JSONObject();
        newGroup.put("gid", gid);
        newGroup.put("name", name);
        groups.put(newGroup);
        writeRoot(f, root);
        return ResponseEntity.ok("success");
    }

    @DeleteMapping("/{gid}")
    public ResponseEntity<String> deleteGroup(@PathVariable("gid") int gid) throws IOException {
        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        JSONArray groups = root.optJSONArray("groups");
        if (groups == null) {
            groups = new JSONArray();
            root.put("groups", groups);
        }
        if (root.optJSONArray("users") == null) {
            root.put("users", new JSONArray());
        }

        boolean removed = false;
        JSONArray updated = new JSONArray();
        for (int i = 0; i < groups.length(); i++) {
            JSONObject g = groups.optJSONObject(i);
            if (g == null) continue;
            int current = g.optInt("gid", Integer.MIN_VALUE);
            if (current == gid) {
                removed = true;
                continue;
            }
            updated.put(g);
        }
        if (!removed) {
            return ResponseEntity.status(404).body("data does not exist");
        }
        root.put("groups", updated);
        writeRoot(f, root);
        return ResponseEntity.ok("success");
    }

    @DeleteMapping("/")
    public ResponseEntity<String> deleteAll() throws IOException {
        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        root.put("groups", new JSONArray());
        if (root.optJSONArray("users") == null) {
            root.put("users", new JSONArray());
        }
        writeRoot(f, root);
        return ResponseEntity.ok("[]");
    }

    private JSONObject readRoot(File f) throws IOException {
        String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
        JSONObject root = content == null || content.isBlank() ? new JSONObject() : new JSONObject(content);
        if (root.optJSONArray("groups") == null) {
            root.put("groups", new JSONArray());
        }
        if (root.optJSONArray("users") == null) {
            root.put("users", new JSONArray());
        }
        return root;
    }

    private void writeRoot(File f, JSONObject root) throws IOException {
        Files.writeString(f.toPath(), root.toString(2) + "\n", StandardCharsets.UTF_8);
    }

    private File resolveDataFile() throws IOException {
        File f = new File(dataFilePath);
        // create and initialize file if it does not exist
        if (!f.exists()) {
            File parent = f.getAbsoluteFile().getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            String json = "{\n  \"groups\": [\n    {\n      \"gid\": 0,\n      \"name\": \"root\"\n    }\n  ],\n  \"users\": []\n}\n";
            Files.writeString(f.toPath(), json, StandardCharsets.UTF_8);
        }
        // if file exists and readable, prefer it (so POST/GET operate on same file)
        if (f.exists() && f.canRead()) {
            System.out.println("DEBUG: GroupController using data file: " + f.getAbsolutePath());
            return f;
        }

        // fallback: try to load classpath resource into a temp file (existing behavior)
        InputStream is = getClass().getClassLoader().getResourceAsStream("data.json");
        if (is == null) throw new IOException("data.json resource not found in classpath");
        File temp = Files.createTempFile("data", ".json").toFile();
        temp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(temp)) {
            byte[] buf = new byte[8192];
            int r;
            while ((r = is.read(buf)) != -1) out.write(buf, 0, r);
        }
        System.out.println("DEBUG: GroupController using TEMP data file: " + temp.getAbsolutePath());
        return temp;
    }
}