package com.redechoes.game.view;

import com.jme3.scene.Node;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;

/** Pause screen, with the buttons to resume the game or go back to the main menu. */
public class PauseMenu {

    private final Node guiNode;
    private final Container container = new Container();
    private Runnable onResume = () -> { };
    private Runnable onMainMenu = () -> { };

    /** Uses the default Lemur style, so the style must already be set. */
    public PauseMenu(Node guiNode) {
        this.guiNode = guiNode;
        container.addChild(new Label("PAUSA"));
        container.addChild(new Button("Riprendi")).addClickCommands(source -> onResume.run());
        container.addChild(new Button("Torna al menu")).addClickCommands(source -> onMainMenu.run());
    }

    public void setActions(Runnable resumeAction, Runnable mainMenuAction) {
        onResume = resumeAction;
        onMainMenu = mainMenuAction;
    }

    public void setPosition(float x, float y) {
        container.setLocalTranslation(x, y, 0f);
    }

    public void show() {
        guiNode.attachChild(container);
    }

    public void hide() {
        container.removeFromParent();
    }
}
