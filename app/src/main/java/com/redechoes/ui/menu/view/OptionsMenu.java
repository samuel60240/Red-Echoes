package com.redechoes.ui.menu.view;

import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.redechoes.ui.menu.controller.commands.Command;
import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.redechoes.ui.widget.IntSliderWidget;
import com.redechoes.ui.widget.SwitchWidget;
import com.redechoes.ui.widget.TextFieldWidget;
import com.redechoes.options.OptionsFacade;
import com.redechoes.options.SettingsInit;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;
import lombok.Getter;

public class OptionsMenu implements Screen {
    private OptionsFacade facade;

    private IntSliderWidget widthSlider;
    private IntSliderWidget heightSlider;
    private SwitchWidget musicSwitch;
    private TextFieldWidget nameField;

    private Label statusLabel;
    private final Node guiNode;
    private Container rootContainer;
    private Container confirmDialog;
    @Getter
    private boolean visible = false;
    @Getter
    private String lastWorkInProgressFeature;
    private final Command back;

    public OptionsMenu(Command back, OptionsFacade facade, Node guiNode) {
        this.facade = facade;
        this.guiNode = guiNode;
        this.back = back;
        initLemurComponents();
    }
    protected void initLemurComponents() {
        if (guiNode == null) {
            return;
        }

        rootContainer = new Container();

        rootContainer.addChild(new Label("RED ECHOES", RedEchoesTheme.TITLE));

        widthSlider = rootContainer.addChild(new IntSliderWidget("Width", 200, 1920, SettingsInit.windowSizeOption.getWidth()));
        heightSlider = rootContainer.addChild(new IntSliderWidget("Height", 200, 1080, SettingsInit.windowSizeOption.getHeight()));
        widthSlider.setListener(v -> {
            statusLabel.setText("Volume: " + v);
            facade.changeSetting("windowWidthSetting", v);
        });

        heightSlider.setListener(v -> {
            statusLabel.setText("Volume: " + v);
            facade.changeSetting("windowHeightSetting", v);
        });

        musicSwitch = rootContainer.addChild(new SwitchWidget("Music", true));
        musicSwitch.setListener(on -> {
            statusLabel.setText("Music: " + (on ? "on" : "off"));
            // facade.setMusicEnabled(on);
        });

        nameField = rootContainer.addChild(new TextFieldWidget("Player name", "Player", 200));
        nameField.setListener(text -> {
            // facade.setPlayerName(text);
        });

        Button exitBtn = rootContainer.addChild(new Button("Exit", RedEchoesTheme.DANGER));
        exitBtn.addClickCommands(source -> back.execute());

        Button applyBtn = rootContainer.addChild(new Button("Apply"));
        applyBtn.addClickCommands(source -> {
            System.out.println(facade.hasPendingChanges());
            facade.apply();
        });

        Button setDefaultBtn = rootContainer.addChild(new Button("Set Default"));
        setDefaultBtn.addClickCommands(source -> {
            facade.resetToDefaults();
        });

        statusLabel = rootContainer.addChild(new Label(""));
        rootContainer.setCullHint(Node.CullHint.Always);
        guiNode.attachChild(rootContainer);
    }

    /** Preferred size of the window, used to center it on screen. */
    public Vector3f getSize() {
        return rootContainer == null ? Vector3f.ZERO : rootContainer.getPreferredSize();
    }

    public void setPosition(float x, float y) {
        if (rootContainer != null) {
            rootContainer.setLocalTranslation(x, y, 0);
        }
    }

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


    /*
    *
facade : OptionsFacade
widgets : List<Widget>
show() : void
close() : void
onApplyClick() : void
onCancelClick() : void
onResetClick() : void
showRestartNotice() :
    * */
}