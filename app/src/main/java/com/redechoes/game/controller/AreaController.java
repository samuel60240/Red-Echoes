package com.redechoes.game.controller;

import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.bullet.util.CollisionShapeFactory;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.UserData;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;
import com.redechoes.game.view.WorldView;

import java.util.Map;
import java.util.logging.Logger;

/**
 * Loads the areas and moves the player from one to another.
 * Call it from the game thread, never while the scene is being visited.
 */
public class AreaController {

    private static final Logger LOGGER = Logger.getLogger(AreaController.class.getName());

    private final WorldView worldView;
    private final BulletAppState physics;
    private final MapScanner scanner;
    private final MarkerBehaviourFactory behaviours;

    private GameSession session;
    private PlayerControl player;
    private RigidBodyControl areaBody;

    /** The physics state must already be attached when an area is entered. */
    public AreaController(WorldView worldView, BulletAppState physics, MapScanner scanner,
                          MarkerBehaviourFactory behaviours) {
        this.worldView = worldView;
        this.physics = physics;
        this.scanner = scanner;
        this.behaviours = behaviours;
    }

    /** Enters the area of the session when a game starts. It does not move the player. */
    public void enterArea(GameSession newSession, PlayerControl newPlayer) {
        Node area = worldView.loadArea(newSession.getArea());
        session = newSession;
        player = newPlayer;
        show(area, newSession.getArea(), scanner.scan(area));
    }

    /** Returns false, and changes nothing, if the new area does not have the arrival point. */
    public boolean changeArea(Area newArea, String arrivalId) {
        Node area = worldView.loadArea(newArea);
        Map<MarkerInfo, Spatial> markers = scanner.scan(area);
        for (Map.Entry<MarkerInfo, Spatial> entry : markers.entrySet()) {
            MarkerInfo marker = entry.getKey();
            if (marker.type() == MarkerType.ARRIVAL && marker.id().equals(arrivalId)) {
                show(area, newArea, markers);
                movePlayer(newArea, marker, entry.getValue().getWorldTranslation());
                return true;
            }
        }
        LOGGER.warning("Area not changed, missing arrival point: " + newArea + "/" + arrivalId);
        return false;
    }

    public void leaveArea() {
        removeBody();
        worldView.clear();
    }

    private void show(Node area, Area shownArea, Map<MarkerInfo, Spatial> markers) {
        markers.forEach((marker, object) -> prepareCollectible(marker, object, shownArea));
        removeBody();
        worldView.showArea(area);
        areaBody = new RigidBodyControl(CollisionShapeFactory.createMeshShape(area), 0f);
        area.addControl(areaBody);
        physics.getPhysicsSpace().add(areaBody);
        markers.forEach(behaviours::attach);
    }

    /**
     * Removes an object that is already collected. The others stay out of the body of the area,
     * otherwise an invisible obstacle would remain after collecting them.
     */
    private void prepareCollectible(MarkerInfo marker, Spatial object, Area area) {
        if (!marker.type().isCollectible()) {
            return;
        }
        if (session.isCollected(marker.key(area))) {
            object.removeFromParent();
        } else {
            // jME reads this flag only on the geometries, not on their parent nodes
            object.depthFirstTraversal(part -> part.setUserData(UserData.JME_PHYSICSIGNORE, true));
        }
    }

    /** Detaching the area from the scene does not remove its body from the physics. */
    private void removeBody() {
        if (areaBody != null) {
            physics.getPhysicsSpace().remove(areaBody);
            areaBody = null;
        }
    }

    private void movePlayer(Area newArea, MarkerInfo arrival, Vector3f position) {
        session.enterArea(newArea, position);
        player.moveTo(position);
        String yaw = arrival.params().get("yaw");
        if (yaw != null) {
            turnPlayer(arrival, yaw);
        }
    }

    /** The marker is in degrees, the player in radians. */
    private void turnPlayer(MarkerInfo arrival, String yaw) {
        float degrees;
        try {
            degrees = Float.parseFloat(yaw);
        } catch (NumberFormatException e) {
            degrees = Float.NaN;
        }
        if (Float.isFinite(degrees)) {
            player.turnTo(degrees * FastMath.DEG_TO_RAD);
        } else {
            LOGGER.warning("Direction ignored, wrong yaw \"" + yaw + "\" on marker: " + arrival.id());
        }
    }
}
