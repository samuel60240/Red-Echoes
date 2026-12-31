package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class KeyBindingsTest {

    private static final int[] KEYS = {
        KeyInput.KEY_W, KeyInput.KEY_S, KeyInput.KEY_A, KeyInput.KEY_D, KeyInput.KEY_ESCAPE
    };
    private static final List<String> KEY_ACTIONS = List.of(
            GameAction.MOVE_FORWARD.name(), GameAction.MOVE_BACKWARD.name(),
            GameAction.MOVE_LEFT.name(), GameAction.MOVE_RIGHT.name(), GameAction.PAUSE.name());

    private FakeKeyInput keyboard;
    private InputManager input;
    private KeyBindings keyBindings;
    private List<String> received;

    @BeforeEach
    void setUp() {
        keyboard = new FakeKeyInput();
        input = keyboard.newInputManager();
        keyBindings = new KeyBindings();
        received = new ArrayList<>();
    }

    private void listenToAllActions() {
        String[] names = Arrays.stream(GameAction.values()).map(GameAction::name).toArray(String[]::new);
        ActionListener listener = (name, pressed, tpf) -> {
            if (pressed) {
                received.add(name);
            }
        };
        input.addListener(listener, names);
    }

    private void pressAllKeys() {
        for (int key : KEYS) {
            keyboard.press(key);
            keyboard.release(key);
        }
        input.update(0.016f);
    }

    @Test
    @DisplayName("TC01 - after enable, W S A D and Esc trigger their own action")
    void tc01_enable_bindsKeysToActions() {
        // arrange
        keyBindings.enable(input);
        listenToAllActions();

        // act
        pressAllKeys();

        // assert
        assertEquals(KEY_ACTIONS, received);
    }

    @Test
    @DisplayName("TC02 - after disable, no key triggers an action")
    void tc02_disable_removesAllBindings() {
        // arrange
        keyBindings.enable(input);
        listenToAllActions();
        pressAllKeys();
        assertEquals(KEY_ACTIONS, received);
        received.clear();

        // act
        keyBindings.disable(input);
        pressAllKeys();

        // assert
        assertTrue(received.isEmpty());
        for (GameAction action : GameAction.values()) {
            assertFalse(input.hasMapping(action.name()), action.name());
        }
    }

    @Test
    @DisplayName("TC03 - after enabling again, each key triggers its action only once")
    void tc03_enableAgain_doesNotDuplicateBindings() {
        // arrange
        keyBindings.enable(input);
        keyBindings.disable(input);
        keyBindings.enable(input);
        for (GameAction action : GameAction.values()) {
            assertTrue(input.hasMapping(action.name()), action.name());
        }
        listenToAllActions();

        // act
        pressAllKeys();

        // assert
        assertEquals(KEY_ACTIONS, received);
    }

    @Test
    @DisplayName("TC04 - after enable, E triggers the interaction")
    void tc04_enable_bindsInteractionKey() {
        // arrange
        keyBindings.enable(input);
        listenToAllActions();

        // act
        keyboard.press(KeyInput.KEY_E);
        keyboard.release(KeyInput.KEY_E);
        input.update(0.016f);

        // assert
        assertEquals(List.of(GameAction.INTERACT.name()), received);
    }

    @Test
    @DisplayName("TC05 - the name of the interaction key is E")
    void tc05_getKeyName_returnsTheKey() {
        // act + assert
        assertEquals("E", keyBindings.getKeyName(GameAction.INTERACT));
    }
}
