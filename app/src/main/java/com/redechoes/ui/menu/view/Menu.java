package com.redechoes.ui.menu.view;

import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.Axis;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.FillMode;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.component.SpringGridLayout;
import java.util.ArrayList;
import java.util.List;

public class Menu implements Screen, MenuView {

    private final MenuFacade facade;
    private final Node guiNode;
    private Container rootContainer;
    private Label statusLabel;
    private final List<Button> buttons = new ArrayList<>();

    public Menu(MenuFacade facade, Node guiNode) {
        this.facade = facade;
        this.guiNode = guiNode;
        initLemurComponents();
    }

    protected void initLemurComponents() {
        if (guiNode == null) {
            return;
        }

        // Vertical side panel: the last row (status) takes the extra height, the buttons keep their size.
        rootContainer = new Container(
                new SpringGridLayout(Axis.Y, Axis.X, FillMode.Last, FillMode.Even),
                RedEchoesTheme.SIDE_PANEL);

        rootContainer.addChild(new Label("RED ECHOES", RedEchoesTheme.TITLE));

        Button newGameBtn = rootContainer.addChild(new Button("NEW GAME", RedEchoesTheme.MENU_BUTTON));
        buttons.add(newGameBtn);
        newGameBtn.addClickCommands(source -> facade.NewGameButton());

        Button loadGameBtn = rootContainer.addChild(new Button("LOAD GAME", RedEchoesTheme.MENU_BUTTON));
        buttons.add(loadGameBtn);
        loadGameBtn.addClickCommands(source -> facade.LoadGameButton());

        Button continueBtn = rootContainer.addChild(new Button("CONTINUE", RedEchoesTheme.MENU_BUTTON));
        buttons.add(continueBtn);
        continueBtn.addClickCommands(source -> facade.ContinueGameButton());

        Button optionsBtn = rootContainer.addChild(new Button("OPTIONS", RedEchoesTheme.MENU_BUTTON));
        buttons.add(optionsBtn);
        optionsBtn.addClickCommands(source -> facade.OptionButton());

        Button exitBtn = rootContainer.addChild(new Button("EXIT", RedEchoesTheme.MENU_EXIT));
        buttons.add(exitBtn);
        exitBtn.addClickCommands(source -> facade.ExitButton());

        statusLabel = rootContainer.addChild(new Label(""));
        rootContainer.setCullHint(Node.CullHint.Always);
        guiNode.attachChild(rootContainer);
    }

    /** Preferred size of the window, used to center it on screen. */
    public Vector3f getSize() {
        return rootContainer == null ? Vector3f.ZERO : rootContainer.getPreferredSize();
    }

    /** Stretches the side panel to the given height, e.g. the whole screen. */
    public void setHeight(float height) {
        if (rootContainer != null) {
            Vector3f size = rootContainer.getPreferredSize();
            rootContainer.setPreferredSize(new Vector3f(size.x, height, size.z));
        }
    }

    public void setPosition(float x, float y) {
        if (rootContainer != null) {
            rootContainer.setLocalTranslation(x, y, 0);
        }
    }

    @Override
    public void showWorkInProgress(String feature) {
        if (statusLabel != null) {
            statusLabel.setText("Work in progress: " + feature);
        }
    }

    @Override
    public void close() {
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
        if (rootContainer != null) {
            rootContainer.setCullHint(Node.CullHint.Inherit);
        }
    }
}