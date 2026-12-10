package fr.ubs.users.init;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@Component
public class DataInitializer implements CommandLineRunner {

    private final String dataFilePath;

    public DataInitializer(@Value("${data.file}") String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            File f = new File(dataFilePath);
            if (!f.exists()) {
                File parent = f.getAbsoluteFile().getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                if (!f.createNewFile()) {
                    return;
                }
                String json = "{\n  \"groups\": [],\n  \"users\": []\n}\n";
                Files.writeString(f.toPath(), json, StandardCharsets.UTF_8);
                System.out.println("DataInitializer: initialized data file at " + f.getAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("DataInitializer: cannot initialize data file: " + e);
        }
    }
}

