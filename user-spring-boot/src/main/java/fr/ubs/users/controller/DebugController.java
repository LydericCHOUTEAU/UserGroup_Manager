package fr.ubs.users.controller;

import fr.ubs.users.model.JSONFileReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugController {

    @Value("${data.file}")
    private String dataFilePath;

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> m = new HashMap<>();
        m.put("dataFilePath", dataFilePath);
        try {
            File f = new File(dataFilePath);
            m.put("fileExists", f.exists());
            m.put("canRead", f.canRead());
            m.put("canWrite", f.canWrite());
            boolean classpath = getClass().getClassLoader().getResourceAsStream("data.json") != null;
            m.put("classpathResource", classpath);
            String content = null;
            if (f.exists() && f.canRead()) {
                content = Files.readString(f.toPath());
            } else if (classpath) {
                try (InputStream is = getClass().getClassLoader().getResourceAsStream("data.json")) {
                    if (is != null) content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
            if (content != null) {
                int len = Math.min(1024, content.length());
                m.put("contentPreview", content.substring(0, len));
                m.put("contentLength", content.length());
            } else {
                m.put("contentPreview", null);
                m.put("contentLength", 0);
            }

            // try to parse using JSONFileReader to get actual counts; use resolved file if needed
            try {
                File rf = resolveDataFile();
                JSONFileReader reader = new JSONFileReader(rf);
                m.put("readerFile", rf.getAbsolutePath());
                m.put("groupsCount", reader.getGroups().size());
                m.put("usersCount", reader.getUsers().size());
            } catch (Exception ex) {
                StringWriter sw = new StringWriter();
                ex.printStackTrace(new PrintWriter(sw));
                m.put("readerError", ex.toString());
                m.put("readerErrorStack", sw.toString());
            }

        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            m.put("error", e.toString());
            m.put("errorStack", sw.toString());
        }
        return ResponseEntity.ok(m);
    }

    private File resolveDataFile() throws Exception {
        File f = new File(dataFilePath);
        if (f.exists() && f.canRead()) return f;
        InputStream is = getClass().getClassLoader().getResourceAsStream("data.json");
        if (is == null) throw new Exception("data.json resource not found in classpath");
        File temp = Files.createTempFile("data", ".json").toFile();
        temp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(temp)) {
            byte[] buf = new byte[8192];
            int r;
            while ((r = is.read(buf)) != -1) out.write(buf, 0, r);
        }
        return temp;
    }
}
