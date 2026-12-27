package com.redechoes.ui.menu.view;

import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.redechoes.ui.menu.controller.BackCommand;
import com.redechoes.ui.menu.controller.MenuActionTarget;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.screen.ScreenStack;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;
import lombok.Getter;

import java.util.function.Consumer;

public class Menu implements MenuActionTarget, Screen {

    @Getter
    private final MenuFacade facade;
    private final Node guiNode;
    private final Runnable onExit;
    private Container rootContainer;
    private Container confirmDialog;
    private Label statusLabel;
    @Getter
    private boolean visible = false;
    @Getter
    private String lastWorkInProgressFeature;

    private final ScreenStack screens;
    private OptionsMenu optionsMenu;

    public Menu(MenuFacade facade) {
        this(facade, null);
    }

    public Menu(MenuFacade facade, Node guiNode) {
        this.facade = facade;
        this.guiNode = guiNode;
        this.onExit = null;
        this.screens = null;
        initLemurComponents();
    }

    public Menu(Node guiNode, ScreenStack screens, Runnable onExit) {
        this.facade = new MenuFacade(this);
        this.guiNode = guiNode;
        this.screens = screens;
        this.onExit = onExit;
        initLemurComponents();
    }


    @Override
    public void onNewGame() {
        showWorkInProgress("New Game");
    }

    @Override
    public void onLoadGame() {
        showWorkInProgress("Load Game");
    }

    @Override
    public void onContinueGame() {
        showWorkInProgress("Continue Game");
    }

    @Override
    public void onOption() {
        // Senza GUI (es. unit test con Menu(facade)) mantiene il vecchio comportamento
        if (guiNode == null || rootContainer == null || screens == null) {
            showWorkInProgress("Options");
            return;
        }
        if (optionsMenu == null) {
            optionsMenu = new OptionsMenu(new BackCommand(screens), SettingsInit.facade, guiNode);
        }
        Vector3f pos = rootContainer.getLocalTranslation();
        optionsMenu.setPosition(pos.x + 300, pos.y);       // stessa posizione del menu principale
        screens.push(optionsMenu);
    }

    @Override
    public void onExit() {
        askConfirmation("Vuoi uscire dal gioco?", confirmed -> {
            if (confirmed && onExit != null) {
                onExit.run();
            }
        });
    }
    protected void initLemurComponents() {
        if (guiNode == null) {
            return;
        }

        rootContainer = new Container();

        rootContainer.addChild(new Label("RED ECHOES", RedEchoesTheme.TITLE));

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

        Button exitBtn = rootContainer.addChild(new Button("Exit", RedEchoesTheme.DANGER));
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

    @Override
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

    @Override
    public void show() {
        this.visible = true;
        if (rootContainer != null) {
            rootContainer.setCullHint(Node.CullHint.Inherit);
        }
    }
}