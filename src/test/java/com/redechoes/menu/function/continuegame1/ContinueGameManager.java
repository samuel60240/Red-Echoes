
package com.redechoes.menu.function.continuegame1;

import com.google.gson.Gson;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class ContinueGameManager {
    private final File savesDirectory;
    private final Gson gson;

    public ContinueGameManager(File savesDirectory) {
        this.savesDirectory = savesDirectory;
        this.gson = new Gson();
    }

    public SaveData loadMostRecentSave() {
        if (savesDirectory == null || !savesDirectory.exists() || !savesDirectory.isDirectory()) {
            return null;
        }

        File[] files = savesDirectory.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            return null;
        }

        SaveData mostRecent = null;

        for (File file : files) {
            try (FileReader reader = new FileReader(file)) {
                SaveData current = gson.fromJson(reader, SaveData.class);
                if (current != null) {
                    if (mostRecent == null || current.timestamp > mostRecent.timestamp) {
                        mostRecent = current;
                    }
                }
            } catch (IOException e) {
                System.err.println("Errore nella lettura del file: " + file.getName());
            }
        }

        return mostRecent;
    }

    public void printSaveInfo(SaveData save) {
        if (save == null) {
            System.out.println("Nessun salvataggio trovato.");
            return;
        }
        long ore = save.playTimeSeconds / 3600;
        long minuti = (save.playTimeSeconds % 3600) / 60;
        long secondi = save.playTimeSeconds % 60;

        System.out.println("\n>>> QUESTO E' IL SALVATAGGIO PIU' RECENTE! <<<");
        System.out.println("----------------------------------------------");
        System.out.println("Salute:          " + save.health + " HP");
        System.out.println("Inventario:      " + save.inventory);
        System.out.println("Posizione:       x=" + save.position.x + ", y=" + save.position.y);
        System.out.println("Livello (Stage): " + save.stage);
        System.out.printf("Tempo di gioco:  %02d:%02d:%02d%n", ore, minuti, secondi);
        System.out.println("----------------------------------------------\n");
    }
}
