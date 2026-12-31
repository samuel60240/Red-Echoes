package com.redechoes.game.view;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.collision.CollisionResults;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Box;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
        worldView = new WorldView(rootNode, new DesktopAssetManager(true), marker -> Map.of());
    }

    private Node show(Area area) {
        Node scene = worldView.loadArea(area);
        worldView.showArea(scene);
        return scene;
    }

    @ParameterizedTest
    @EnumSource(Area.class)
    @DisplayName("TC01 - showArea adds a non-empty scene for every area")
    void tc01_showArea_addsScene(Area area) {
        // act
        Node scene = show(area);

        // assert
        assertSame(rootNode, scene.getParent());
        assertTrue(scene.getTriangleCount() > 0);
    }

    @Test
    @DisplayName("TC02 - showing another area replaces the previous one")
    void tc02_showArea_replacesPreviousArea() {
        // arrange
        Node first = show(Area.OPEN_WORLD);

        // act
        Node second = show(Area.LABORATORY);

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
        Node scene = show(Area.OPEN_WORLD);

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
        Node area = show(Area.OPEN_WORLD);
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
        show(Area.OPEN_WORLD);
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
        Node scene = show(area);

        // assert
        List<Geometry> invisible = scene.descendantMatches(Geometry.class).stream()
                .filter(geometry -> geometry.getCullHint() == Spatial.CullHint.Always)
                .toList();
        assertEquals(4, invisible.size());
    }

    @Test
    @DisplayName("TC07 - loadArea does not change what is shown")
    void tc07_loadArea_doesNotShowTheArea() {
        // arrange
        Node shown = show(Area.OPEN_WORLD);

        // act
        Node loaded = worldView.loadArea(Area.LABORATORY);

        // assert
        assertNull(loaded.getParent());
        assertTrue(loaded.getTriangleCount() > 0);
        assertEquals(List.of(shown), rootNode.getChildren());
    }

    // ---------- Objects of the area ----------

    /** Box of 1 metre in front of the ray, at the given distance from its centre. */
    private static Geometry addBox(Node parent, String name, float distance) {
        Geometry box = new Geometry(name, new Box(0.5f, 0.5f, 0.5f));
        box.setLocalTranslation(0f, 0f, -distance);
        parent.attachChild(box);
        return box;
    }

    private static Ray forwardRay(float limit) {
        Ray ray = new Ray(new Vector3f(), new Vector3f(0f, 0f, -1f));
        ray.setLimit(limit);
        return ray;
    }

    @Test
    @DisplayName("TC08 - findObject returns the closest object on the ray")
    void tc08_findObject_returnsTheClosest() {
        // arrange
        Node area = new Node("area");
        addBox(area, "far", 6f);
        Geometry near = addBox(area, "near", 3f);
        worldView.showArea(area);

        // act + assert
        assertEquals(Optional.of(near), worldView.findObject(forwardRay(10f)));
    }

    @Test
    @DisplayName("TC09 - findObject finds nothing beyond the limit or without an area")
    void tc09_findObject_findsNothing() {
        // without an area
        assertTrue(worldView.findObject(forwardRay(10f)).isEmpty());

        // arrange: the near side of the box is at 2.5 metres
        Node area = new Node("area");
        Geometry box = addBox(area, "box", 3f);
        worldView.showArea(area);

        // act + assert
        assertTrue(worldView.findObject(forwardRay(2.4f)).isEmpty());
        assertEquals(Optional.of(box), worldView.findObject(forwardRay(2.6f)));

        worldView.clear();
        assertTrue(worldView.findObject(forwardRay(10f)).isEmpty());
    }

    @Test
    @DisplayName("TC10 - findObject ignores the player")
    void tc10_findObject_ignoresThePlayer() {
        // arrange
        Node area = new Node("area");
        Geometry box = addBox(area, "box", 3f);
        worldView.showArea(area);
        Node player = new Node("player");
        addBox(player, "body", 1f);
        worldView.addPlayer(player);

        // act + assert
        assertEquals(Optional.of(box), worldView.findObject(forwardRay(10f)));
    }

    @Test
    @DisplayName("TC11 - removeObject removes only that object")
    void tc11_removeObject_removesTheObject() {
        // arrange
        Node area = new Node("area");
        Geometry near = addBox(area, "near", 3f);
        Geometry far = addBox(area, "far", 6f);
        worldView.showArea(area);

        // act
        worldView.removeObject(near);

        // assert
        assertNull(near.getParent());
        assertEquals(List.of(far), area.getChildren());
        assertEquals(Optional.of(far), worldView.findObject(forwardRay(10f)));
    }

    @ParameterizedTest
    @EnumSource(Area.class)
    @DisplayName("TC12 - loadArea prepares the collision data of every mesh")
    void tc12_loadArea_preparesCollisions(Area area) {
        // act
        Node scene = worldView.loadArea(area);

        // assert: with the vertices erased, a ray only hits data that was already prepared
        List<Geometry> objects = scene.descendantMatches(Geometry.class);
        assertFalse(objects.isEmpty());
        for (Geometry object : objects) {
            Vector3f above = object.getWorldBound().getCenter().add(0.01f, 100f, 0.02f);
            FloatBuffer vertices = object.getMesh().getFloatBuffer(VertexBuffer.Type.Position);
            for (int i = 0; i < vertices.limit(); i++) {
                vertices.put(i, 0f);
            }
            CollisionResults hits = new CollisionResults();
            object.collideWith(new Ray(above, new Vector3f(0f, -1f, 0f)), hits);
            assertTrue(hits.size() > 0, object.getName() + " is not prepared");
        }
    }

    @Test
    @DisplayName("TC13 - equipment in the open world and a clue in the laboratory")
    void tc13_placeholderAreas_containCollectibles() {
        // arrange
        List<MarkerInfo> markers = new ArrayList<>();
        WorldView recordingView = new WorldView(rootNode, new DesktopAssetManager(true), marker -> {
            markers.add(marker);
            return Map.of();
        });

        for (Map.Entry<Area, MarkerType> expected : Map.of(
                Area.OPEN_WORLD, MarkerType.EQUIPMENT, Area.LABORATORY, MarkerType.CLUE).entrySet()) {
            markers.clear();

            // act
            recordingView.loadArea(expected.getKey());

            // assert
            List<MarkerInfo> collectibles = markers.stream()
                    .filter(marker -> marker.type() == MarkerType.EQUIPMENT || marker.type() == MarkerType.CLUE)
                    .toList();
            assertEquals(1, collectibles.size(), expected.getKey().toString());
            assertEquals(expected.getValue(), collectibles.get(0).type());
            assertFalse(collectibles.get(0).params().getOrDefault("item", "").isBlank());
        }
    }
}
