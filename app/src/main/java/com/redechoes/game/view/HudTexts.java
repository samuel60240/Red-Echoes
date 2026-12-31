package com.redechoes.game.view;

import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

/** The only place with the texts of the HUD, which will move to the translation file. */
public final class HudTexts {

    private HudTexts() {
    }

    /** Returns the parameter "prompt" of the marker or, without it, the text of its type. */
    public static String prompt(MarkerInfo marker) {
        String prompt = marker.params().getOrDefault("prompt", "");
        return prompt.isBlank() ? defaultPrompt(marker.type()) : prompt;
    }

    public static String pressKey(String keyName, String prompt) {
        return "Premi " + keyName + " - " + prompt;
    }

    public static String collected(MarkerType type) {
        return switch (type) {
            case EQUIPMENT -> "Equipaggiamento raccolto";
            case CLUE -> "Indizio raccolto";
            case DOOR, ARRIVAL -> throw new IllegalArgumentException("not collectible: " + type);
        };
    }

    private static String defaultPrompt(MarkerType type) {
        return switch (type) {
            case DOOR -> "Apri la porta";
            case EQUIPMENT -> "Raccogli l'equipaggiamento";
            case CLUE -> "Raccogli l'indizio";
            case ARRIVAL -> throw new IllegalArgumentException("cannot be used: " + type);
        };
    }
}
