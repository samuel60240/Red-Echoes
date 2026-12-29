package com.redechoes.game.view;

import static org.junit.jupiter.api.Assertions.*;

import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class HudTextsTest {

    @Test
    @DisplayName("TC01 - the prompt of the marker is used")
    void tc01_prompt_usesTheMarker() {
        // arrange
        MarkerInfo marker = new MarkerInfo(MarkerType.DOOR, "door_1", Map.of("prompt", "Entra nel laboratorio"));

        // act + assert
        assertEquals("Entra nel laboratorio", HudTexts.prompt(marker));
    }

    @Test
    @DisplayName("TC02 - without a prompt the text of the type is used")
    void tc02_prompt_usesTheType() {
        for (Map<String, String> params : List.of(
                Map.<String, String>of(), Map.of("prompt", ""), Map.of("prompt", " "))) {
            // act + assert
            assertEquals("Apri la porta",
                    HudTexts.prompt(new MarkerInfo(MarkerType.DOOR, "object_1", params)));
            assertEquals("Raccogli l'equipaggiamento",
                    HudTexts.prompt(new MarkerInfo(MarkerType.EQUIPMENT, "object_1", params)));
            assertEquals("Raccogli l'indizio",
                    HudTexts.prompt(new MarkerInfo(MarkerType.CLUE, "object_1", params)));
        }
    }

    @Test
    @DisplayName("TC03 - texts for the key and for the collected objects")
    void tc03_pressKey_andCollected() {
        // act + assert
        assertEquals("Premi E - Apri la porta", HudTexts.pressKey("E", "Apri la porta"));
        assertEquals("Equipaggiamento raccolto", HudTexts.collected(MarkerType.EQUIPMENT));
        assertEquals("Indizio raccolto", HudTexts.collected(MarkerType.CLUE));
    }
}
