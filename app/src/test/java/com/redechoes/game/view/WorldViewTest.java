package com.redechoes.game.view;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.scene.Node;
import com.redechoes.game.model.Area;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

public class WorldViewTest {

    private Node rootNode;
    private WorldView worldView;

    @BeforeEach
    void setUp() {
        rootNode = new Node("root");
        worldView = new WorldView(rootNode, new DesktopAssetManager(true));
    }

    @ParameterizedTest
    @EnumSource(Area.class)
    @DisplayName("TC01 - showArea adds a non-empty scene for every area")
    void tc01_showArea_addsScene(Area area) {
        // act
        Node scene = worldView.showArea(area);

        // assert
        assertSame(rootNode, scene.getParent());
        assertTrue(scene.getTriangleCount() > 0);
    }

    @Test
    @DisplayName("TC02 - showing another area replaces the previous one")
    void tc02_showArea_replacesPreviousArea() {
        // arrange
        Node first = worldView.showArea(Area.OPEN_WORLD);

        // act
        Node second = worldView.showArea(Area.LABORATORY);

        // assert
        assertNull(first.getParent());
        assertSame(rootNode, second.getParent());
        assertEquals(1, rootNode.getQuantity());
    }

    @Test
    @DisplayName("TC03 - clear removes only the area")
    void tc03_clear_removesOnlyTheArea() {
        // arrange
        Node other = new Node("other");
        rootNode.attachChild(other);
        Node scene = worldView.showArea(Area.OPEN_WORLD);

        // act
        worldView.clear();

        // assert
        assertNull(scene.getParent());
        assertSame(rootNode, other.getParent());
        assertEquals(1, rootNode.getQuantity());
    }
}
