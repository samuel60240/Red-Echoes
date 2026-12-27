package com.redechoes.ui.menu.view;

import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.redechoes.ui.menu.controller.MenuActionTarget;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.screen.Screen;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.Insets3f;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.component.QuadBackgroundComponent;
import com.simsilica.lemur.style.BaseStyles;
import com.simsilica.lemur.style.Styles;
import java.util.function.Consumer;

public class Menu implements MenuActionTarget, Screen {

    private final MenuFacade facade;
    private final Node guiNode;
    private final Runnable onExit;
    private Container rootContainer;
    private Container confirmDialog;
    private Label statusLabel;
    private boolean visible = false;
    private String lastWorkInProgressFeature;
    //
    private OptionsMenu optionsMenu;

    public Menu(MenuFacade facade) {
        this(facade, null);
    }

    public Menu(MenuFacade facade, Node guiNode) {
        this.facade = facade;
        this.guiNode = guiNode;
        this.onExit = null;
        initLemurComponents();
    }

    public Menu(Node guiNode, Runnable onExit) {
        this.facade = new MenuFacade(this);
        this.guiNode = guiNode;
        this.onExit = onExit;
        applyStyle();
        initLemurComponents();
    }

    private void applyStyle() {
        BaseStyles.loadGlassStyle();
        Styles styles = GuiGlobals.getInstance().getStyles();

        // Red Echoes palette
        ColorRGBA panelBg = new ColorRGBA(0.06f, 0.06f, 0.08f, 0.82f);
        ColorRGBA buttonBg = new ColorRGBA(0.14f, 0.12f, 0.14f, 0.90f);
        ColorRGBA buttonAccent = new ColorRGBA(0.65f, 0.12f, 0.15f, 0.95f);
        ColorRGBA textLight = new ColorRGBA(0.93f, 0.91f, 0.90f, 1.0f);

        styles.getSelector("glass").set("fontSize", 18);

        var containerSelector = styles.getSelector(Container.ELEMENT_ID, "glass");
        containerSelector.set("background", new QuadBackgroundComponent(panelBg));
        containerSelector.set("insets", new Insets3f(18, 22, 18, 22));

        var labelSelector = styles.getSelector(Label.ELEMENT_ID, "glass");
        labelSelector.set("color", textLight);
        labelSelector.set("insets", new Insets3f(4, 4, 8, 4));

        var buttonSelector = styles.getSelector(Button.ELEMENT_ID, "glass");
        buttonSelector.set("color", textLight);
        buttonSelector.set("background", new QuadBackgroundComponent(buttonBg));
        buttonSelector.set("insets", new Insets3f(8, 16, 8, 16));
        buttonSelector.set("preferredSize", new Vector3f(220, 42, 0));

        // "danger" variant used by the Exit button
        var dangerSelector = styles.getSelector(Button.ELEMENT_ID, "danger");
        dangerSelector.set("color", textLight);
        dangerSelector.set("background", new QuadBackgroundComponent(buttonAccent));
        dangerSelector.set("insets", new Insets3f(8, 16, 8, 16));
        dangerSelector.set("preferredSize", new Vector3f(220, 42, 0));

        styles.setDefaultStyle("glass");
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
        if (guiNode == null || rootContainer == null) {
            showWorkInProgress("Options");
            return;
        }
        if (optionsMenu == null) {
            optionsMenu = new OptionsMenu(this, SettingsInit.facade, guiNode);
        }
        Vector3f pos = rootContainer.getLocalTranslation();
        optionsMenu.setPosition(pos.x + 300, pos.y);       // stessa posizione del menu principale
        rootContainer.setCullHint(Node.CullHint.Always);
        optionsMenu.show();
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