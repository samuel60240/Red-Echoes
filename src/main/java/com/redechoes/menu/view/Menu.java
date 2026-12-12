package com.redechoes.menu.view;

import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;
import com.redechoes.menu.controller.MenuFacade;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;
import java.util.function.Consumer;

public class Menu {

    private final MenuFacade facade;
    private final Node guiNode;
    private Container rootContainer;
    private Container confirmDialog;
    private Label statusLabel;
    private boolean visible = false;
    private String lastWorkInProgressFeature;

    public Menu(MenuFacade facade) {
        this(facade, null);
    }

    public Menu(MenuFacade facade, Node guiNode) {
        this.facade = facade;
        this.guiNode = guiNode;
        initLemurComponents();
    }
    protected void initLemurComponents() {
        if (guiNode == null) {
            return;
        }

        rootContainer = new Container();

        Label titleLabel = rootContainer.addChild(new Label("RED ECHOES"));
        titleLabel.setFontSize(26);
        titleLabel.setColor(new ColorRGBA(0.85f, 0.18f, 0.20f, 1.0f));

        Button newGameBtn = rootContainer.addChild(new Button("New Game"));
        newGameBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.NewGameButton();
            }
        });

        Button loadGameBtn = rootContainer.addChild(new Button("Load Game"));
        loadGameBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.LoadGameButton();
            }
        });

        Button continueBtn = rootContainer.addChild(new Button("Continue"));
        continueBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.ContinueGameButton();
            }
        });

        Button optionsBtn = rootContainer.addChild(new Button("Options"));
        optionsBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.OptionButton();
            }
        });

        Button exitBtn = rootContainer.addChild(new Button("Exit", "danger"));
        exitBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.ExitButton();
            }
        });

        statusLabel = rootContainer.addChild(new Label(""));
        rootContainer.setCullHint(Node.CullHint.Always);
        guiNode.attachChild(rootContainer);
    }

    public void setPosition(float x, float y) {
        if (rootContainer != null) {
            rootContainer.setLocalTranslation(x, y, 0);
        }
    }

    public void showMenu() {
        this.visible = true;
        if (rootContainer != null) {
            rootContainer.setCullHint(Node.CullHint.Inherit);
        }
    }

    public void showWorkInProgress(String feature) {
        this.lastWorkInProgressFeature = feature;
        if (statusLabel != null) {
            statusLabel.setText("Work in progress: " + feature);
        }
    }

    public void askConfirmation(String question, Consumer<Boolean> onAnswer) {
        if (statusLabel != null) {
            statusLabel.setText(question);
        }

        if (guiNode == null) {
            return;
        }

        if (confirmDialog != null) {
            confirmDialog.removeFromParent();
        }

        confirmDialog = new Container();
        confirmDialog.addChild(new Label(question));

        Button yesBtn = confirmDialog.addChild(new Button("Si"));
        yesBtn.addClickCommands(source -> {
            confirmDialog.removeFromParent();
            confirmDialog = null;
            if (onAnswer != null) {
                onAnswer.accept(true);
            }
        });

        Button noBtn = confirmDialog.addChild(new Button("No"));
        noBtn.addClickCommands(source -> {
            confirmDialog.removeFromParent();
            confirmDialog = null;
            if (onAnswer != null) {
                onAnswer.accept(false);
            }
        });

        if (rootContainer != null) {
            var pos = rootContainer.getLocalTranslation();
            confirmDialog.setLocalTranslation(pos.x + 220, pos.y, 1);
        }
        guiNode.attachChild(confirmDialog);
    }

    public void close() {
        this.visible = false;
        if (rootContainer != null) {
            rootContainer.setCullHint(Node.CullHint.Always);
        }
        if (confirmDialog != null) {
            confirmDialog.removeFromParent();
            confirmDialog = null;
        }
    }

    public boolean isVisible() {
        return visible;
    }

    public String getLastWorkInProgressFeature() {
        return lastWorkInProgressFeature;
    }

    public MenuFacade getFacade() {
        return facade;
    }
}