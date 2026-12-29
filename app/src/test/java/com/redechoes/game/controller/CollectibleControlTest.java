package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.jme3.scene.Node;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;
import com.redechoes.game.view.HudState;
import com.redechoes.game.view.WorldView;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CollectibleControlTest {

    private WorldView worldView;
    private HudState hud;

    @BeforeEach
    void setUp() {
        worldView = mock(WorldView.class);
        hud = mock(HudState.class);
    }

    private CollectibleControl collectible(Map<String, String> params) {
        return new CollectibleControl(new MarkerInfo(MarkerType.CLUE, "clue_1", params), worldView, hud);
    }

    @Test
    @DisplayName("TC01 - collecting updates the session, removes the object and shows a message")
    void tc01_interact_collectsTheObject() {
        // arrange
        GameSession session = new GameSession(new GameState.Builder().build());
        Node object = new Node("object");
        CollectibleControl control = collectible(Map.of("item", "recording"));
        object.addControl(control);
        assertEquals("Raccogli l'indizio", control.getPrompt());

        // act
        control.interact(session);

        // assert
        assertEquals(List.of("recording"), session.toGameState().getIndizi());
        assertTrue(session.isCollected("OPEN_WORLD/clue_1"));
        verify(worldView).removeObject(object);
        verify(hud).showMessage("Indizio raccolto");
    }

    @Test
    @DisplayName("TC02 - a missing or blank item is rejected")
    void tc02_constructor_rejectsMissingItem() {
        // act + assert
        for (Map<String, String> params : List.of(
                Map.<String, String>of(), Map.of("item", ""), Map.of("item", " "))) {
            assertThrows(IllegalArgumentException.class, () -> collectible(params), params.toString());
        }
    }

    @Test
    @DisplayName("TC03 - without the item the factory logs a warning and the object has no behaviour")
    void tc03_factory_warnsAboutMissingItem() {
        // arrange
        MarkerBehaviourFactory factory = new MarkerBehaviourFactory();
        factory.register(MarkerType.CLUE, marker -> new CollectibleControl(marker, worldView, hud));
        Node object = new Node("object");
        RecordingLog log = new RecordingLog(MarkerBehaviourFactory.class);

        // act
        try {
            assertDoesNotThrow(() -> factory.attach(
                    new MarkerInfo(MarkerType.CLUE, "clue_1", Map.of()), object));
        } finally {
            log.close();
        }

        // assert
        assertEquals(0, object.getNumControls());
        assertEquals(1, log.warnings.size());
        assertTrue(log.warnings.get(0).contains("clue_1"));
    }
}
