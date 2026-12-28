package com.redechoes.game.view;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.redechoes.game.model.Area;

import java.util.List;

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

    @Test
    @DisplayName("TC04 - addPlayer adds the player to the scene, outside the area")
    void tc04_addPlayer_keepsPlayerOutsideTheArea() {
        // arrange
        Node area = worldView.showArea(Area.OPEN_WORLD);
        Node player = new Node("player");

        // act
        worldView.addPlayer(player);

        // assert
        assertTrue(player.hasAncestor(rootNode));
        assertFalse(player.hasAncestor(area));
    }

    @Test
    @DisplayName("TC05 - clear also removes the player")
    void tc05_clear_removesThePlayer() {
        // arrange
        worldView.showArea(Area.OPEN_WORLD);
        Node player = new Node("player");
        worldView.addPlayer(player);
        assertTrue(player.hasAncestor(rootNode));

        // act
        worldView.clear();

        // assert
        assertFalse(player.hasAncestor(rootNode));
        assertEquals(0, rootNode.getQuantity());
    }

    @ParameterizedTest
    @EnumSource(Area.class)
    @DisplayName("TC06 - every area has four invisible border walls")
    void tc06_showArea_addsInvisibleBorder(Area area) {
        // act
        Node scene = worldView.showArea(area);

        // assert
        List<Geometry> invisible = scene.descendantMatches(Geometry.class).stream()
                .filter(geometry -> geometry.getCullHint() == Spatial.CullHint.Always)
                .toList();
        assertEquals(4, invisible.size());
    }
}
