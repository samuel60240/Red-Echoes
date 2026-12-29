package com.redechoes.game.view;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.jme3.app.Application;
import com.jme3.app.state.AppStateManager;
import com.jme3.asset.DesktopAssetManager;
import com.jme3.font.BitmapText;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class HudStateTest {

    private Node guiNode;
    private Camera camera;
    private AppStateManager stateManager;
    private HudState hud;

    @BeforeEach
    void setUp() {
        guiNode = new Node("gui");
        camera = new Camera(640, 480);
        Application app = mock(Application.class);
        when(app.getAssetManager()).thenReturn(new DesktopAssetManager(true));
        when(app.getCamera()).thenReturn(camera);
        stateManager = new AppStateManager(app);
        hud = new HudState(guiNode);
        stateManager.attach(hud);
        stateManager.update(0f);
    }

    private List<String> shownTexts() {
        return guiNode.descendantMatches(BitmapText.class).stream()
                .map(BitmapText::getText)
                .filter(text -> !text.isEmpty())
                .toList();
    }

    @Test
    @DisplayName("TC01 - the crosshair is shown only while the HUD is enabled")
    void tc01_enabled_showsCrosshair() {
        // assert: disabled at startup, when the main menu is open
        assertFalse(hud.isEnabled());
        assertEquals(0, guiNode.getQuantity());

        // act + assert
        hud.setEnabled(true);
        assertNotNull(guiNode.getChild("Crosshair"));
        assertEquals(List.of(), shownTexts());

        hud.setEnabled(false);
        assertEquals(0, guiNode.getQuantity());
    }

    @Test
    @DisplayName("TC02 - the prompt appears and disappears")
    void tc02_prompt_appearsAndDisappears() {
        // arrange
        hud.setEnabled(true);

        // act + assert
        hud.showPrompt("Premi E - Apri la porta");
        assertEquals(List.of("Premi E - Apri la porta"), shownTexts());

        hud.hidePrompt();
        assertEquals(List.of(), shownTexts());
    }

    @Test
    @DisplayName("TC03 - a message disappears after 3 seconds")
    void tc03_message_expires() {
        // arrange
        hud.setEnabled(true);
        hud.showPrompt("prompt");

        // act + assert
        hud.showMessage("message");
        stateManager.update(2.9f);
        assertTrue(shownTexts().contains("message"));

        stateManager.update(0.2f);
        assertEquals(List.of("prompt"), shownTexts());

        // a new message starts from the beginning
        hud.showMessage("first");
        stateManager.update(2f);
        hud.showMessage("second");
        stateManager.update(2f);
        assertTrue(shownTexts().contains("second"));
        assertFalse(shownTexts().contains("first"));
    }

    @Test
    @DisplayName("TC04 - the time of a message stops while the HUD is disabled")
    void tc04_message_stopsWhileDisabled() {
        // arrange
        hud.setEnabled(true);
        hud.showMessage("message");
        stateManager.update(2f);

        // act
        hud.setEnabled(false);
        stateManager.update(10f);
        assertEquals(List.of(), shownTexts());
        hud.setEnabled(true);

        // assert
        stateManager.update(0.5f);
        assertEquals(List.of("message"), shownTexts());
        stateManager.update(1f);
        assertEquals(List.of(), shownTexts());
    }

    @Test
    @DisplayName("TC05 - clear removes the prompt and the message")
    void tc05_clear_removesTexts() {
        // arrange
        hud.setEnabled(true);
        hud.showPrompt("prompt");
        hud.showMessage("message");
        assertEquals(2, shownTexts().size());

        // act
        hud.clear();

        // assert
        assertEquals(List.of(), shownTexts());
        assertNotNull(guiNode.getChild("Crosshair"));
    }

    // ---------- Window size ----------

    private void assertCentered() {
        Vector3f crosshair = guiNode.getChild("Crosshair").getWorldBound().getCenter();
        assertEquals(camera.getWidth() / 2f, crosshair.x, 1f, "crosshair x");
        assertEquals(camera.getHeight() / 2f, crosshair.y, 1f, "crosshair y");
        for (BitmapText text : guiNode.descendantMatches(BitmapText.class)) {
            float center = text.getWorldTranslation().x + text.getLineWidth() / 2f;
            assertEquals(camera.getWidth() / 2f, center, 1f, text.getText());
            assertTrue(text.getWorldTranslation().y < crosshair.y, text.getText() + " is not below the crosshair");
        }
    }

    @Test
    @DisplayName("TC06 - crosshair and texts stay centred when the window size changes")
    void tc06_resize_keepsHudCentered() {
        // arrange
        hud.setEnabled(true);
        hud.showPrompt("prompt");
        hud.showMessage("message");
        stateManager.update(0.1f);
        assertCentered();

        // act + assert: during the game
        camera.resize(1024, 768, true);
        stateManager.update(0.1f);
        assertCentered();

        // act + assert: while the HUD is hidden, for example in the options
        hud.setEnabled(false);
        camera.resize(800, 300, true);
        stateManager.update(0.1f);
        hud.setEnabled(true);
        stateManager.update(0.1f);
        assertCentered();
        assertEquals(List.of("prompt", "message"), shownTexts());
    }
}
