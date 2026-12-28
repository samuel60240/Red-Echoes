package com.redechoes.ui.dialog;

import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.redechoes.ui.menu.controller.commands.Command;
import com.redechoes.ui.screen.Screen;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;

/**
 * Yes/no question shown on top of another screen.
 */
public class ConfirmDialog implements Screen {

    private final Node guiNode;
    private final Container root = new Container();

    public ConfirmDialog(String question, Node guiNode, Command onYes, Command onNo) {
        this.guiNode = guiNode;
        root.addChild(new Label(question));

        Button yes = root.addChild(new Button("Si"));
        yes.addClickCommands(source -> onYes.execute());

        Button no = root.addChild(new Button("No"));
        no.addClickCommands(source -> onNo.execute());
    }

    /** Preferred size of the window, used to center it on screen. */
    public Vector3f getSize() {
        return root == null ? Vector3f.ZERO : root.getPreferredSize();
    }

    public void setPosition(float x, float y) {
        root.setLocalTranslation(x, y, 1);
    }

    @Override
    public void show() {
        guiNode.attachChild(root);
    }

    @Override
    public void close() {
        root.removeFromParent();
    }
}