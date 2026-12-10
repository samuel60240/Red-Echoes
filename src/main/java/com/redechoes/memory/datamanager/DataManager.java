package com.redechoes.memory.datamanager;

import java.nio.file.Path;
import java.util.List;

public class DataManager {

    private static DataManager instance;
    private static Path saveDirectory;

    private DataManager() {
    }

    // ---------- Singleton (TC01, TC02) ----------

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    static void reset() {

    }

    static void setSaveDirectory(Path dir) {

    }

    public List<Integer> listSaves() {
        return List.of();
    }

    public int getSaveCount() {
        return 0;
    }

    public boolean exists(int id) {
        return false;
    }

    public int createSave() {
        return -1; // placeholder: not a valid id, so tests on ids fail as expected
    }

    public void selectSave(int id) {
    }

    int getCurrentSave() {
        return 0;
    }

    public void overwriteSave() {
    }

    public void deleteSave(int id) {
    }

    public void loadLastSave() {
    }
}