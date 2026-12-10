package fr.ubs.users.init;

import junit.framework.TestCase;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class DataInitializerTest extends TestCase {

    private Path temporaryDirectory;

    @Override
    protected void setUp() throws Exception {
        temporaryDirectory = Files.createTempDirectory("data-initializer-test-");
    }

    @Override
    protected void tearDown() throws Exception {
        Files.deleteIfExists(temporaryDirectory.resolve("data.json"));
        Files.deleteIfExists(temporaryDirectory);
    }

    public void testCreatesMissingDataFile() throws Exception {
        Path dataFile = temporaryDirectory.resolve("data.json");

        new DataInitializer(dataFile.toString()).run();

        assertEquals("{\n  \"groups\": [],\n  \"users\": []\n}\n",
                Files.readString(dataFile, StandardCharsets.UTF_8));
    }

    public void testPreservesExistingDataFile() throws Exception {
        Path dataFile = temporaryDirectory.resolve("data.json");
        String existingData = "{\"groups\":[{\"gid\":1,\"name\":\"admin\"}],\"users\":[]}";
        Files.writeString(dataFile, existingData, StandardCharsets.UTF_8);

        new DataInitializer(dataFile.toString()).run();

        assertEquals(existingData, Files.readString(dataFile, StandardCharsets.UTF_8));
    }
}
