package com.redechoes.continuegame1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ContinueGameManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testLoadMostRecentSave() throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        SaveData oldSave = new SaveData(
                1000L, 50, Arrays.asList("Spada di Legno"),
                new SaveData.Position(1.0, 2.0), "Stage 1 - Foresta", 320
        );

        SaveData newestSave = new SaveData(
                3000L, 95, Arrays.asList("Spada di Ferro", "Pozione", "Chiave Boss"),
                new SaveData.Position(45.5, -12.0), "Stage 3 - Castello", 3725
        );

        SaveData middleSave = new SaveData(
                2000L, 70, Arrays.asList("Spada di Legno", "Scudo"),
                new SaveData.Position(10.0, 5.5), "Stage 2 - Caverne", 1540
        );

        writeSave(gson, tempDir.resolve("slot_0.json").toFile(), oldSave);
        writeSave(gson, tempDir.resolve("slot_1.json").toFile(), newestSave);
        writeSave(gson, tempDir.resolve("slot_2.json").toFile(), middleSave);

        ContinueGameManager manager = new ContinueGameManager(tempDir.toFile());
        SaveData result = manager.loadMostRecentSave();

        manager.printSaveInfo(result);

        assertNotNull(result);
        assertEquals(3000L, result.timestamp);
        assertEquals(95, result.health);
        assertEquals("Stage 3 - Castello", result.stage);
        assertEquals(3725, result.playTimeSeconds);
        assertEquals(45.5, result.position.x);
        assertEquals(3, result.inventory.size());
    }

    @Test
    void testEmptyDirectoryReturnsNull() {
        ContinueGameManager manager = new ContinueGameManager(tempDir.toFile());
        assertNull(manager.loadMostRecentSave());
    }

    private void writeSave(Gson gson, File file, SaveData data) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        }
    }
}
