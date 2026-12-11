package com.redechoes.menu.function.loadgame1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class LoadGameManagerTest {

    @TempDir
    Path tempDir;

    private LoadGameManager manager;
    private Gson gson;

    @BeforeEach
    void setup() {
        gson = new GsonBuilder().setPrettyPrinting().create();
        manager = new LoadGameManager(tempDir.toFile());

        assertNotNull(manager, "Precondizione fallita: LoadGameManager non inizializzato");
        assertTrue(tempDir.toFile().exists(), "Precondizione fallita: directory inesistente");
    }

    @AfterEach
    void tearDown() {
        manager = null;
        assertNull(manager, "Postcondizione fallita: LoadGameManager non resettato");
    }

    @Test
    void testSelectAndLoadSpecificSlot() throws IOException {
        SaveData slot1 = new SaveData(
                1000L, 50, Arrays.asList("Scanner"),
                new SaveData.Position(1.0, 2.0), "Stage 1 - Foresta", 320
        );
        SaveData slot2 = new SaveData(
                2000L, 70, Arrays.asList("Scanner", "Kit medico"),
                new SaveData.Position(10.0, 5.5), "Stage 2 - Navetta distrutta", 1540
        );
        SaveData slot3 = new SaveData(
                3000L, 95, Arrays.asList("Scanner", "Kit medico", "Tessera di accesso"),
                new SaveData.Position(45.5, -12.0), "Stage 3 - Laboratorio Sotterraneo", 3725
        );

        writeSave(tempDir.resolve("slot_0.json").toFile(), slot1);
        writeSave(tempDir.resolve("slot_1.json").toFile(), slot2);
        writeSave(tempDir.resolve("slot_2.json").toFile(), slot3);

        manager.printSaveSlotsPreview();

        SaveData loaded = manager.loadSaveBySlot(2);
        manager.printLoadedSaveInfo(2, loaded);

        assertNotNull(loaded, "Lo slot 2 dovrebbe essere caricato");
        assertEquals(2000L, loaded.timestamp);
        assertEquals(70, loaded.health);
        assertEquals("Stage 2 - Navetta distrutta", loaded.stage);
        assertEquals(1540, loaded.playTimeSeconds);
        assertEquals(2, loaded.inventory.size());
    }

    @Test
    void testLoadEmptySlotReturnsNull() throws IOException {
        SaveData slot1 = new SaveData(
                1000L, 50, Arrays.asList("Scanner"),
                new SaveData.Position(1.0, 2.0), "Stage 1 - Foresta", 320
        );
        writeSave(tempDir.resolve("slot_0.json").toFile(), slot1);

        SaveData loaded = manager.loadSaveBySlot(3);
        assertNull(loaded, "Uno slot vuoto deve restituire null");
    }

    @Test
    void testInvalidSlotNumberReturnsNull() {
        assertNull(manager.loadSaveBySlot(0));
        assertNull(manager.loadSaveBySlot(4));
        assertNull(manager.loadSaveBySlot(-1));
    }

    @Test
    void testNonExistentDirectoryReturnsNull() {
        LoadGameManager invalidManager = new LoadGameManager(new File("percorso/inesistente"));
        assertNull(invalidManager.loadSaveBySlot(1));

        LoadGameManager nullManager = new LoadGameManager(null);
        assertNull(nullManager.loadSaveBySlot(1));
    }

    private void writeSave(File file, SaveData data) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        }
    }
}