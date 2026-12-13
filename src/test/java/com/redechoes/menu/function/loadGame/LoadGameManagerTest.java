package com.redechoes.menu.function.loadGame;

import com.redechoes.memory.datamanager.DataManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LoadGameManagerTest {

    @TempDir
    Path tempDir;

    private DataManager dataManager;
    private LoadGameManager manager;

    @BeforeEach
    void setup() {
        DataManager.reset();
        DataManager.setSaveDirectory(tempDir);
        dataManager = DataManager.getInstance();
        manager = new LoadGameManager(dataManager);
    }

    @AfterEach
    void tearDown() {
        DataManager.reset();
        manager = null;
    }

    @Test
    void testGetAllSaveSlots() {
        // Arrange
        int id0 = dataManager.createSave();
        int id1 = dataManager.createSave();
        int id2 = dataManager.createSave();

        // Act
        List<Integer> slots = manager.getAllSaveSlots();
        manager.printSaveSlotsPreview();

        // Assert
        assertEquals(3, slots.size());
        assertEquals(List.of(id0, id1, id2), slots);
    }

    @Test
    void testSelectAndLoadSpecificSlot() {
        // Arrange
        int id0 = dataManager.createSave();
        dataManager.createSave(); // ID 1

        // Act
        boolean loaded = manager.loadSaveById(id0);

        // Assert
        assertTrue(loaded);
        assertEquals(id0, manager.getCurrentLoadedSave());
    }

    @Test
    void testLoadInvalidOrNonExistentSlot() {
        // Arrange
        dataManager.createSave(); // ID 0

        // Act & Assert
        assertFalse(manager.loadSaveById(5));
        assertFalse(manager.loadSaveById(-1));
    }

    @Test
    void testEmptySavesAndNullDataManager() {
        // Act & Assert
        assertTrue(manager.getAllSaveSlots().isEmpty());
        assertFalse(manager.loadSaveById(0));

        LoadGameManager nullManager = new LoadGameManager(null);
        assertTrue(nullManager.getAllSaveSlots().isEmpty());
        assertFalse(nullManager.loadSaveById(0));
        assertEquals(-1, nullManager.getCurrentLoadedSave());
    }
}