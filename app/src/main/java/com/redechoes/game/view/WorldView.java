package com.redechoes.game.view;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.redechoes.game.model.Area;

/** Shows one area at a time. The areas are placeholders until the real assets arrive. 1 unit = 1 metre. */
public class WorldView {

    private final Node rootNode;
    private final AssetManager assetManager;
    private Node currentArea;

    public WorldView(Node rootNode, AssetManager assetManager) {
        this.rootNode = rootNode;
        this.assetManager = assetManager;
    }

    /** Shows the area in place of the current one and returns its node. */
    public Node showArea(Area area) {
        Node scene = switch (area) {
            case OPEN_WORLD -> buildOpenWorld();
            case LABORATORY -> buildLaboratory();
        };
        clear();
        rootNode.attachChild(scene);
        currentArea = scene;
        return scene;
    }

    /** Removes the current area, if any. */
    public void clear() {
        if (currentArea != null) {
            currentArea.removeFromParent();
            currentArea = null;
        }
    }

    private Node buildOpenWorld() {
        Node scene = new Node("OpenWorld");
        addBox(scene, "Floor", new Vector3f(0f, -0.1f, 0f), new Vector3f(50f, 0.1f, 50f), new ColorRGBA(0.45f, 0.20f, 0.12f, 1f));
        addBox(scene, "RockLeft", new Vector3f(-4f, 1f, -10f), new Vector3f(1f, 1f, 1f), new ColorRGBA(0.65f, 0.35f, 0.20f, 1f));
        addBox(scene, "RockCenter", new Vector3f(0f, 0.5f, -14f), new Vector3f(0.5f, 0.5f, 0.5f), new ColorRGBA(0.80f, 0.55f, 0.30f, 1f));
        addBox(scene, "RockRight", new Vector3f(5f, 1.5f, -12f), new Vector3f(1.5f, 1.5f, 1.5f), new ColorRGBA(0.55f, 0.28f, 0.18f, 1f));
        return scene;
    }

    private Node buildLaboratory() {
        Node scene = new Node("Laboratory");
        addBox(scene, "Floor", new Vector3f(0f, -0.1f, 0f), new Vector3f(10f, 0.1f, 10f), new ColorRGBA(0.35f, 0.38f, 0.42f, 1f));
        addBox(scene, "Table", new Vector3f(-2f, 0.5f, -5f), new Vector3f(1f, 0.5f, 0.5f), new ColorRGBA(0.75f, 0.78f, 0.80f, 1f));
        addBox(scene, "Cabinet", new Vector3f(3f, 1f, -6f), new Vector3f(0.5f, 1f, 0.5f), new ColorRGBA(0.20f, 0.45f, 0.55f, 1f));
        return scene;
    }

    private void addBox(Node parent, String name, Vector3f center, Vector3f halfExtents, ColorRGBA color) {
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", color);
        Geometry geometry = new Geometry(name, new Box(halfExtents.x, halfExtents.y, halfExtents.z));
        geometry.setMaterial(material);
        geometry.setLocalTranslation(center);
        parent.attachChild(geometry);
    }
}
