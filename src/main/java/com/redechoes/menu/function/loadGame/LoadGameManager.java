package com.redechoes.menu.function.loadGame;

import com.redechoes.memory.datamanager.DataManager;

import java.util.Collections;
import java.util.List;

public class LoadGameManager {

    private final DataManager dataManager;

    public LoadGameManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public List<Integer> getAllSaveSlots() {
        if (dataManager == null) {
            return Collections.emptyList();
        }
        return dataManager.listSaves();
    }

    public boolean loadSaveById(int saveId) {
        if (dataManager == null || !dataManager.exists(saveId)) {
            return false;
        }
        dataManager.selectSave(saveId);
        return true;
    }

    public int getCurrentLoadedSave() {
        if (dataManager == null) {
            return -1;
        }
        return dataManager.getCurrentSave();
    }

    public void printSaveSlotsPreview() {
        List<Integer> slots = getAllSaveSlots();
        if (slots.isEmpty()) {
            System.out.println("Nessuno slot di salvataggio disponibile.");
            return;
        }
        System.out.println("Slot di salvataggio disponibili:");
        for (Integer id : slots) {
            System.out.println(" - Save Slot ID: " + id);
        }
    }
}
