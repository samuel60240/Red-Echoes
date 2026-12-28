package com.redechoes.ui.menu.view;

import com.jme3.scene.Node;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class Menu implements Screen, MenuView {

    private final MenuFacade facade;
    private final Node guiNode;
    private Container rootContainer;
    private Label statusLabel;
    private final List<Button> buttons = new ArrayList<>();
    @Getter
    private boolean visible = false;
    @Getter
    private String lastWorkInProgressFeature;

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

        rootContainer.addChild(new Label("RED ECHOES", RedEchoesTheme.TITLE));

        Button newGameBtn = rootContainer.addChild(new Button("New Game"));
        buttons.add(newGameBtn);
        newGameBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.NewGameButton();
            }
        });

        Button loadGameBtn = rootContainer.addChild(new Button("Load Game"));
        buttons.add(loadGameBtn);
        loadGameBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.LoadGameButton();
            }
        });

        Button continueBtn = rootContainer.addChild(new Button("Continue"));
        buttons.add(continueBtn);
        continueBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.ContinueGameButton();
            }
        });

        Button optionsBtn = rootContainer.addChild(new Button("Options"));
        buttons.add(optionsBtn);
        optionsBtn.addClickCommands(source -> {
            if (facade != null) {
                facade.OptionButton();
            }
        });

        Button exitBtn = rootContainer.addChild(new Button("Exit", RedEchoesTheme.DANGER));
        buttons.add(exitBtn);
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

    @Override
    public void showWorkInProgress(String feature) {
        this.lastWorkInProgressFeature = feature;
        if (statusLabel != null) {
            statusLabel.setText("Work in progress: " + feature);
        }
    }

    @Override
    public void close() {
        this.visible = false;
        if (rootContainer != null) {
            rootContainer.setCullHint(Node.CullHint.Always);
        }
    }

    @Override
    public void setInputEnabled(boolean enabled) {
        for (Button button : buttons) {
            button.setEnabled(enabled);
        }
    }

    @Override
    public void show() {
        this.visible = true;
        if (rootContainer != null) {
            rootContainer.setCullHint(Node.CullHint.Inherit);
        }
    }
}