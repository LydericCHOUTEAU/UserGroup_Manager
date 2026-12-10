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
@RequestMapping("/users")
public class UserController {

    @Value("${data.file}")
    private String dataFilePath;

    private static final Pattern LOGIN_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$");

    @GetMapping("/")
    public ResponseEntity<String> findAll() throws IOException {
        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        JSONArray array = root.optJSONArray("users");
        if (array == null) {
            array = new JSONArray();
        }
        return ResponseEntity.ok().header("Content-Type", "application/json").body(array.toString());
    }

    @PostMapping("/")
    public ResponseEntity<String> addUser(@RequestBody Map<String, Object> payload) throws IOException {
        if (payload == null) return ResponseEntity.badRequest().body("invalid data");
        Object uidObj = payload.get("uid");
        Object gidObj = payload.get("gid");
        Object loginObj = payload.get("login");
        Object descObj = payload.get("description");
        Object passObj = payload.get("password");
        Object expObj = payload.get("expiration_date");

        if (!(uidObj instanceof Number) || !(gidObj instanceof Number) || !(loginObj instanceof String)) {
            return ResponseEntity.badRequest().body("invalid data");
        }
        int uid = ((Number) uidObj).intValue();
        int gid = ((Number) gidObj).intValue();
        String login = ((String) loginObj).trim();
        String desc = descObj instanceof String ? (String) descObj : null;
        String pass = passObj instanceof String ? (String) passObj : null;
        String exp = expObj instanceof String ? (String) expObj : null;

        if (uid < 0 || gid < 0) return ResponseEntity.badRequest().body("invalid data");
        if (login.isEmpty() || !LOGIN_PATTERN.matcher(login).matches()) return ResponseEntity.badRequest().body("invalid data");

        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        JSONArray users = root.optJSONArray("users");
        JSONArray groups = root.optJSONArray("groups");
        if (users == null) {
            users = new JSONArray();
            root.put("users", users);
        }
        if (groups == null) {
            groups = new JSONArray();
            root.put("groups", groups);
        }

        boolean gidExists = false;
        for (int i = 0; i < groups.length(); i++) {
            JSONObject g = groups.optJSONObject(i);
            if (g == null) continue;
            if (g.optInt("gid", Integer.MIN_VALUE) == gid) {
                gidExists = true;
                break;
            }
        }
        if (!gidExists) {
            return ResponseEntity.badRequest().body("invalid data");
        }

        for (int i = 0; i < users.length(); i++) {
            JSONObject u = users.optJSONObject(i);
            if (u == null) continue;
            if (u.optInt("uid", Integer.MIN_VALUE) == uid) {
                return ResponseEntity.status(409).body("failure");
            }
        }

        if (desc == null || pass == null || exp == null || exp.isBlank()) {
            return ResponseEntity.badRequest().body("invalid data");
        }

        try {
            java.time.LocalDate.parse(exp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("invalid data");
        }

        JSONObject newUser = new JSONObject();
        newUser.put("uid", uid);
        newUser.put("gid", gid);
        newUser.put("login", login);
        newUser.put("description", desc);
        newUser.put("password", pass);
        newUser.put("expiration_date", exp);
        users.put(newUser);
        writeRoot(f, root);
        return ResponseEntity.ok("success");
    }

    @DeleteMapping("/{uid}")
    public ResponseEntity<String> deleteUser(@PathVariable("uid") int uid) throws IOException {
        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        JSONArray users = root.optJSONArray("users");
        if (users == null) {
            users = new JSONArray();
            root.put("users", users);
        }

        boolean removed = false;
        JSONArray updated = new JSONArray();
        for (int i = 0; i < users.length(); i++) {
            JSONObject u = users.optJSONObject(i);
            if (u == null) continue;
            if (u.optInt("uid", Integer.MIN_VALUE) == uid) {
                removed = true;
                continue;
            }
            updated.put(u);
        }
        if (!removed) {
            return ResponseEntity.status(404).body("data does not exist");
        }
        root.put("users", updated);
        writeRoot(f, root);
        return ResponseEntity.ok("success");
    }

    @DeleteMapping("/")
    public ResponseEntity<String> deleteAllUsers() throws IOException {
        File f = resolveDataFile();
        JSONObject root = readRoot(f);
        root.put("users", new JSONArray());
        if (root.optJSONArray("groups") == null) {
            root.put("groups", new JSONArray());
        }
        writeRoot(f, root);
        return ResponseEntity.ok("success");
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
        // if file exists and readable/writable, prefer it (so POST/GET operate on same file)
        if (f.exists() && f.canRead() && f.canWrite()) {
            System.out.println("DEBUG: UserController using data file: " + f.getAbsolutePath());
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
        System.out.println("DEBUG: UserController using TEMP data file: " + temp.getAbsolutePath());
        return temp;
    }
}