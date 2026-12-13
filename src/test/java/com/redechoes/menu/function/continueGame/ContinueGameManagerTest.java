package com.redechoes.menu.function.continueGame;

import com.redechoes.memory.datamanager.DataManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ContinueGameManagerTest {

    @TempDir
    Path tempDir;

    private DataManager dataManager;
    private ContinueGameManager manager;

    @BeforeEach
    void setup() {
        DataManager.reset();
        DataManager.setSaveDirectory(tempDir);
        dataManager = DataManager.getInstance();
        manager = new ContinueGameManager(dataManager);
    }

    @AfterEach
    void tearDown() {
        DataManager.reset();
        manager = null;
    }

    @Test
    void testLoadMostRecentSave() {
        // Arrange
        int firstId = dataManager.createSave();
        dataManager.createSave();
        int thirdId = dataManager.createSave();

        // Selezioniamo il primo per verificare che trovi comunque il più recente
        dataManager.selectSave(firstId);

        // Act
        int loadedId = manager.loadMostRecentSave();
        manager.printSaveInfo(loadedId);

        // Assert
        assertEquals(thirdId, loadedId);
    }

    @Test
    void testLoadMostRecentSaveWhenEmpty() {
        // Act
        int loadedId = manager.loadMostRecentSave();
        manager.printSaveInfo(loadedId);

        // Assert
        assertEquals(-1, loadedId);
    }

    @Test
    void testLoadMostRecentSaveAfterDelete() {
        // Arrange
        dataManager.createSave(); // ID 0
        int secondId = dataManager.createSave(); // ID 1
        int thirdId = dataManager.createSave(); // ID 2
        dataManager.deleteSave(thirdId);

        // Act
        int loadedId = manager.loadMostRecentSave();

        // Assert
        assertEquals(secondId, loadedId);
    }

    @Test
    void testLoadMostRecentSaveWithNullDataManager() {
        // Arrange
        ContinueGameManager nullManager = new ContinueGameManager(null);

        // Act & Assert
        assertEquals(-1, nullManager.loadMostRecentSave());
    }
}