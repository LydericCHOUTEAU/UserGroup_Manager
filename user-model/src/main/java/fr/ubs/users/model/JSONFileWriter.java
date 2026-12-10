// java
package fr.ubs.users.model;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;

public class JSONFileWriter implements Closeable {

    private final File file;

    public JSONFileWriter(File file) throws IOException {
        this.file = file;
    }

    public void writeData(List<Group> groups, List<User> users) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"groups\": [\n");
        for (int i = 0; i < groups.size(); i++) {
            Object g = groups.get(i);
            sb.append("    ").append(serializeObject(g));
            if (i < groups.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n  \"users\": [\n");
        for (int i = 0; i < users.size(); i++) {
            Object u = users.get(i);
            sb.append("    ").append(serializeObject(u));
            if (i < users.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n}\n");

        // debug: print a short preview of what will be written
        String preview = sb.length() > 400 ? sb.substring(0,400) + "..." : sb.toString();
        System.out.println("DEBUG: JSONFileWriter will write to: " + file.getAbsolutePath());
        System.out.println("DEBUG: JSONFileWriter preview: \n" + preview);

        // Write atomically: write to temp file then move to final destination
        java.nio.file.Path dir = file.toPath().getParent();
        java.nio.file.Path tmp = java.nio.file.Files.createTempFile(dir, "data", ".json");
        try (java.io.BufferedWriter bw = java.nio.file.Files.newBufferedWriter(tmp, java.nio.charset.StandardCharsets.UTF_8)) {
            bw.write(sb.toString());
            bw.flush();
        }
        // Replace existing file atomically if possible
        try {
            java.nio.file.Files.move(tmp, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (java.io.IOException e) {
            // ATOMIC_MOVE may not be supported on some file systems; fallback to non-atomic move
            java.nio.file.Files.move(tmp, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private String serializeObject(Object o) {
        if (o == null) return "null";
        Class<?> c = o.getClass();
        try {
            // try Group-like object: getGid(), getName()
            try {
                Method mgid = c.getMethod("getGid");
                Method mname = c.getMethod("getName");
                Object gidObj = mgid.invoke(o);
                Object nameObj = mname.invoke(o);
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("gid", gidObj == null ? org.json.JSONObject.NULL : gidObj);
                obj.put("name", nameObj == null ? org.json.JSONObject.NULL : nameObj);
                return obj.toString();
            } catch (NoSuchMethodException ignored) { }

            // try User-like object: getUid(), getGid(), getLogin(), getDescription(), getPassword(), getExpirationDate()
            try {
                Method muid = c.getMethod("getUid");
                Method mgid = c.getMethod("getGid");
                Method mlogin = c.getMethod("getLogin");
                Method mdesc = c.getMethod("getDescription");
                Method mpass = c.getMethod("getPassword");
                Method mexp = c.getMethod("getExpirationDate");
                Object uidObj = muid.invoke(o);
                Object gidObj = mgid.invoke(o);
                Object loginObj = mlogin.invoke(o);
                Object descObj = mdesc.invoke(o);
                Object passObj = mpass.invoke(o);
                Object expObj = mexp.invoke(o);
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("uid", uidObj == null ? org.json.JSONObject.NULL : uidObj);
                obj.put("gid", gidObj == null ? org.json.JSONObject.NULL : gidObj);
                obj.put("login", loginObj == null ? org.json.JSONObject.NULL : loginObj);
                obj.put("description", descObj == null ? org.json.JSONObject.NULL : descObj);
                obj.put("password", passObj == null ? org.json.JSONObject.NULL : passObj);
                if (expObj == null) obj.put("expiration_date", org.json.JSONObject.NULL);
                else obj.put("expiration_date", expObj.toString());
                return obj.toString();
            } catch (NoSuchMethodException ignored) { }

            // try common JSON-producing method names
            for (String name : new String[]{"toJSON", "toJson", "toJSONObject", "toString"}) {
                try {
                    Method m = c.getMethod(name);
                    Object res = m.invoke(o);
                    if (res != null) return res.toString();
                } catch (NoSuchMethodException ignored) { }
            }
        } catch (Exception ignored) { }

        // fallback: escape and quote the toString()
        String s = o.toString();
        s = s.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + s + "\"";
    }

    @Override
    public void close() throws IOException {
        // nothing to close because writer is local to writeData
    }
}
