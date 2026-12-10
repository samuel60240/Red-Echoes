package com.redechoes.menu.function.continuegame1;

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

class ContinueGameManagerTest {

    @TempDir
    Path tempDir;

    private ContinueGameManager manager;
    private Gson gson;

    
    @BeforeEach
    void setup() {
        gson = new GsonBuilder().setPrettyPrinting().create();
        manager = new ContinueGameManager(tempDir.toFile());

        assertNotNull(manager, "Precondizione fallita: ContinueGameManager non inizializzato");
        assertTrue(tempDir.toFile().exists(), "Precondizione fallita: directory dei salvataggi inesistente");
    }

    
    @AfterEach
    void tearDown() {
        manager = null;
        assertNull(manager, "Postcondizione fallita: ContinueGameManager non resettato");
    }

    // TC1: Carica correttamente il salvataggio JSON con timestamp più recente
    @Test
    void testLoadMostRecentSave() throws IOException {
        SaveData oldSave = new SaveData(
                1000L, 50, Arrays.asList("Scanner"),
                new SaveData.Position(1.0, 2.0), "Stage 1 - Foresta", 320
        );

        SaveData newestSave = new SaveData(
                3000L, 95, Arrays.asList("Scanner", "Kit medico", "Tessera di accesso"),
                new SaveData.Position(45.5, -12.0), "Stage 3 - Laboratorio Sotterraneo", 3725
        );

        SaveData middleSave = new SaveData(
                2000L, 70, Arrays.asList("Scanner", "kit medico"),
                new SaveData.Position(10.0, 5.5), "Stage 2 - Navetta distrutta", 1540
        );

        writeSave(tempDir.resolve("slot_0.json").toFile(), oldSave);
        writeSave(tempDir.resolve("slot_1.json").toFile(), newestSave);
        writeSave(tempDir.resolve("slot_2.json").toFile(), middleSave);

        SaveData result = manager.loadMostRecentSave();
        manager.printSaveInfo(result);

        // Oracolo
        assertNotNull(result, "Il salvataggio caricato non dovrebbe essere null");
        assertEquals(3000L, result.timestamp, "Timestamp errato");
        assertEquals(95, result.health, "Salute errata");
        assertEquals("Stage 3 - Laboratorio Sotterraneo", result.stage, "Stage errato");
        assertEquals(3725, result.playTimeSeconds, "Tempo di gioco errato");
        assertEquals(45.5, result.position.x, "Coordinata X errata");
        assertEquals(-12.0, result.position.y, "Coordinata Y errata");
        assertEquals(3, result.inventory.size(), "Numero oggetti inventario errato");
    }

    // TC2: Directory vuota restituisce null
    @Test
    void testEmptyDirectoryReturnsNull() {
        SaveData result = manager.loadMostRecentSave();
        assertNull(result, "Una directory vuota deve restituire null");
    }

    // TC3: Directory inesistente o null restituisce null senza eccezioni
    @Test
    void testNonExistentDirectoryReturnsNull() {
        ContinueGameManager invalidManager = new ContinueGameManager(new File("percorso/che/non/esiste"));
        assertNull(invalidManager.loadMostRecentSave(), "Una directory inesistente deve restituire null");

        ContinueGameManager nullManager = new ContinueGameManager(null);
        assertNull(nullManager.loadMostRecentSave(), "Una directory null deve restituire null");
    }

    // TC4: Ignora file non JSON presenti nella directory
    @Test
    void testIgnoreNonJsonFiles() throws IOException {
        // Crea un file di testo che va ignorato
        File dummyFile = tempDir.resolve("note.txt").toFile();
        try (FileWriter writer = new FileWriter(dummyFile)) {
            writer.write("Questo non è un salvataggio JSON");
        }

        // Crea un solo salvataggio JSON valido
        SaveData validSave = new SaveData(
                1500L, 80, Arrays.asList("Scanner"),
                new SaveData.Position(5.0, 5.0), "Stage 1 - Ingresso", 600
        );
        writeSave(tempDir.resolve("slot_0.json").toFile(), validSave);

        SaveData result = manager.loadMostRecentSave();

        assertNotNull(result, "Dovrebbe caricare il file JSON valido ignorando il .txt");
        assertEquals(1500L, result.timestamp);
        assertEquals(80, result.health);
    }

    private void writeSave(File file, SaveData data) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        }
    }
}