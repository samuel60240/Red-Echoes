package com.redechoes.menu.function.continueGame;

import com.redechoes.memory.datamanager.DataManager;

public class ContinueGameManager {

    private final DataManager dataManager;

    public ContinueGameManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public int loadMostRecentSave() {
        if (dataManager == null || dataManager.getSaveCount() == 0) {
            return -1;
        }
        dataManager.loadLastSave();
        return dataManager.getCurrentSave();
    }

    public void printSaveInfo(int saveId) {
        if (saveId == -1) {
            System.out.println("Nessun salvataggio disponibile da continuare.");
        } else {
            System.out.println("Caricamento ultimo salvataggio -> Slot ID: " + saveId);
        }
    }
}
