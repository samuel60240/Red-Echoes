package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Node;
import com.jme3.scene.control.AbstractControl;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class MarkerBehaviourFactoryTest {

    /** Control without behaviour that remembers its marker. */
    static class TestControl extends AbstractControl {
        final MarkerInfo marker;

        TestControl(MarkerInfo marker) {
            this.marker = marker;
        }

        @Override
        protected void controlUpdate(float tpf) {
            // No behaviour
        }

        @Override
        protected void controlRender(RenderManager renderManager, ViewPort viewPort) {
            // Nothing to render
        }
    }

    private static final MarkerInfo DOOR = new MarkerInfo(MarkerType.DOOR, "door", Map.of());
    private static final MarkerInfo OTHER_DOOR = new MarkerInfo(MarkerType.DOOR, "other", Map.of());
    private static final MarkerInfo ARRIVAL = new MarkerInfo(MarkerType.ARRIVAL, "arrival", Map.of());

    private MarkerBehaviourFactory factory;

    @BeforeEach
    void setUp() {
        factory = new MarkerBehaviourFactory();
        factory.register(MarkerType.DOOR, TestControl::new);
    }

    @Test
    @DisplayName("TC01 - the control registered for the type is attached to the object")
    void tc01_attach_addsRegisteredControl() {
        // arrange
        Node object = new Node("object");

        // act
        factory.attach(DOOR, object);

        // assert
        TestControl control = object.getControl(TestControl.class);
        assertNotNull(control);
        assertEquals(DOOR, control.marker);
    }

    @Test
    @DisplayName("TC02 - every object has its own control")
    void tc02_attach_createsNewControls() {
        // arrange
        Node first = new Node("first");
        Node second = new Node("second");

        // act
        factory.attach(DOOR, first);
        factory.attach(OTHER_DOOR, second);

        // assert
        assertNotNull(first.getControl(TestControl.class));
        assertNotNull(second.getControl(TestControl.class));
        assertNotSame(first.getControl(TestControl.class), second.getControl(TestControl.class));
    }

    @Test
    @DisplayName("TC03 - a type without behaviour adds no control and no warning")
    void tc03_attach_ignoresTypeWithoutBehaviour() {
        // arrange
        Node object = new Node("object");
        RecordingLog log = new RecordingLog(MarkerBehaviourFactory.class);

        // act
        try {
            factory.attach(ARRIVAL, object);
        } finally {
            log.close();
        }

        // assert
        assertEquals(0, object.getNumControls());
        assertTrue(log.warnings.isEmpty());
    }

    @Test
    @DisplayName("TC04 - wrong parameters add no control and log a warning")
    void tc04_attach_warnsAboutWrongParameters() {
        // arrange
        factory.register(MarkerType.DOOR, marker -> {
            throw new IllegalArgumentException("wrong parameters");
        });
        Node object = new Node("object");
        RecordingLog log = new RecordingLog(MarkerBehaviourFactory.class);

        // act
        try {
            assertDoesNotThrow(() -> factory.attach(DOOR, object));
        } finally {
            log.close();
        }

        // assert
        assertEquals(0, object.getNumControls());
        assertEquals(1, log.warnings.size());
    }
}
