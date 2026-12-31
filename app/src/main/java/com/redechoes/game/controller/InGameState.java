package com.redechoes.game.controller;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.control.BetterCharacterControl;
import com.jme3.input.InputManager;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.InputListener;
import com.jme3.scene.Node;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.view.MouseCursor;
import com.redechoes.game.view.PlayerCamera;
import com.redechoes.game.view.WorldView;

/** Active while a game is being played. It starts disabled and is enabled by {@link #startGame}. */
public class InGameState extends BaseAppState {

    // Size and mass of the player, in metres and kilograms
    private static final float PLAYER_RADIUS = 0.4f;
    private static final float PLAYER_HEIGHT = 1.8f;
    private static final float PLAYER_MASS = 80f;

    private final AreaController areas;
    private final InteractionState interaction;
    private final WorldView worldView;
    private final BulletAppState physics;
    private final PlayerCamera camera;
    private final MouseCursor cursor;
    private final KeyBindings keys;
    private final ActionListener pauseListener = (name, pressed, tpf) -> {
        if (pressed) {
            this.pauseAction.run();
        }
    };

    private Runnable pauseAction = () -> { };
    private GameSession session;
    private BetterCharacterControl character;
    private PlayerControl playerControl;

    /** The interaction and physics states must be attached to the same state manager. */
    public InGameState(AreaController areas, InteractionState interaction, WorldView worldView,
            BulletAppState physics, PlayerCamera camera, MouseCursor cursor, KeyBindings keys) {
        this.areas = areas;
        this.interaction = interaction;
        this.worldView = worldView;
        this.physics = physics;
        this.camera = camera;
        this.cursor = cursor;
        this.keys = keys;
        setEnabled(false);
    }

    public void startGame(GameSession newSession) {
        character = new BetterCharacterControl(PLAYER_RADIUS, PLAYER_HEIGHT, PLAYER_MASS);
        playerControl = new PlayerControl(character, camera, newSession);
        areas.enterArea(newSession, playerControl);
        session = newSession;
        setEnabled(true);
    }

    public GameSession getSession() {
        return session;
    }

    /** Sets what happens when the player presses the pause key. */
    public void setPauseAction(Runnable action) {
        pauseAction = action;
    }

    /** Stops or resumes the current game, without removing the area. */
    public void setPaused(boolean paused) {
        physics.setEnabled(!paused);
        playerControl.stop();
        playerControl.setEnabled(!paused);
        interaction.setEnabled(!paused);
        if (paused) {
            cursor.show();
        } else {
            cursor.hide();
        }
    }

    @Override
    protected void initialize(Application app) {
        // Nothing to prepare: the area and the player are built when a game starts
    }

    @Override
    protected void cleanup(Application app) {
        // Nothing to release: onDisable() already removes everything
    }

    @Override
    protected void onEnable() {
        physics.setEnabled(true);
        addPlayer();
        enableInput();
        interaction.start(session);
        cursor.hide();
    }

    @Override
    protected void onDisable() {
        interaction.setEnabled(false);
        physics.getPhysicsSpace().remove(character);
        areas.leaveArea();
        physics.setEnabled(false);
        keys.disable(getApplication().getInputManager());
        cursor.show();
    }

    private void addPlayer() {
        Node player = new Node("Player");
        player.addControl(character);
        player.addControl(playerControl);
        worldView.addPlayer(player);
        physics.getPhysicsSpace().add(character);
        playerControl.moveTo(session.getPosition());
        // At once, otherwise the first search of an object would start from the previous game
        camera.place(session.getPosition(), 0f, 0f);
    }

    private void enableInput() {
        InputManager input = getApplication().getInputManager();
        keys.enable(input);
        ActionListener interactListener = (name, pressed, tpf) -> {
            if (pressed) {
                interaction.interact();
            }
        };
        for (GameAction action : GameAction.values()) {
            InputListener listener = switch (action) {
                case INTERACT -> interactListener;
                case PAUSE -> pauseListener;
                default -> playerControl;
            };
            input.addListener(listener, action.name());
        }
    }
}
