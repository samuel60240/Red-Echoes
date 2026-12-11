
package com.redechoes.menu.function.loadgame1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class LoadGameManager {
    private static final int MAX_SLOTS = 3;
    private final File savesDirectory;
    private final Gson gson;

    public LoadGameManager(File savesDirectory) {
        this.savesDirectory = savesDirectory;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    // Legge tutti e 3 gli slot (slot_0.json, slot_1.json, slot_2.json)
    public SaveData[] getAllSaveSlots() {
        SaveData[] slots = new SaveData[MAX_SLOTS];
        if (savesDirectory == null || !savesDirectory.exists() || !savesDirectory.isDirectory()) {
            return slots;
        }

        for (int i = 0; i < MAX_SLOTS; i++) {
            File file = new File(savesDirectory, "slot_" + i + ".json");
            if (file.exists() && file.isFile()) {
                try (FileReader reader = new FileReader(file)) {
                    slots[i] = gson.fromJson(reader, SaveData.class);
                } catch (IOException e) {
                    System.err.println("Errore nella lettura di " + file.getName());
                }
            }
        }
        return slots;
    }

    // Stampa l'anteprima dei 3 salvataggi (Stage e Tempo di gioco)
    public void printSaveSlotsPreview() {
        SaveData[] slots = getAllSaveSlots();
        System.out.println("\n========== SELEZIONA UN SALVATAGGIO ==========");
        for (int i = 0; i < MAX_SLOTS; i++) {
            if (slots[i] == null) {
                System.out.printf("Slot %d: [VUOTO]%n", i + 1);
            } else {
                System.out.printf("Slot %d: %s | Tempo di gioco: %s%n",
                        i + 1,
                        slots[i].stage,
                        formatPlayTime(slots[i].playTimeSeconds));
            }
        }
        System.out.println("==============================================");
    }

    // Carica lo slot scelto (1, 2 o 3)
    public SaveData loadSaveBySlot(int slotNumber) {
        if (slotNumber < 1 || slotNumber > MAX_SLOTS) {
            System.out.println("Slot non valido: scegli tra 1 e " + MAX_SLOTS + ".");
            return null;
        }

        SaveData[] slots = getAllSaveSlots();
        return slots[slotNumber - 1];
    }

    // Stampa i dettagli completi del salvataggio caricato
    public void printLoadedSaveInfo(int slotNumber, SaveData save) {
        if (save == null) {
            System.out.println("Impossibile caricare lo Slot " + slotNumber + ": salvataggio vuoto o non trovato.\n");
            return;
        }

        System.out.println("\n>>> SALVATAGGIO CARICATO (SLOT " + slotNumber + ") <<<");
        System.out.println("----------------------------------------------");
        System.out.println("Salute:          " + save.health + " HP");
        System.out.println("Inventario:      " + save.inventory);
        System.out.println("Posizione:       x=" + save.position.x + ", y=" + save.position.y);
        System.out.println("Livello (Stage): " + save.stage);
        System.out.println("Tempo di gioco:  " + formatPlayTime(save.playTimeSeconds));
        System.out.println("----------------------------------------------\n");
    }

    private String formatPlayTime(long totalSeconds) {
        long ore = totalSeconds / 3600;
        long minuti = (totalSeconds % 3600) / 60;
        long secondi = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", ore, minuti, secondi);
    }
}