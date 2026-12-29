package com.redechoes.ui.menu.view;

import com.jme3.input.KeyInput;
import com.jme3.input.KeyNames;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.redechoes.ui.menu.controller.commands.Command;
import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.redechoes.ui.widget.IntSliderWidget;
import com.redechoes.ui.widget.KeyBindWidget;
import com.redechoes.ui.widget.KeyCapture;
import com.redechoes.ui.widget.SelectorWidget;
import com.redechoes.ui.widget.SwitchWidget;
import com.redechoes.ui.widget.TextFieldWidget;
import com.redechoes.options.OptionsFacade;
import com.redechoes.options.SettingsInit;
import com.simsilica.lemur.Axis;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.TabbedPanel;
import com.simsilica.lemur.component.SpringGridLayout;
import java.util.List;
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
    private final KeyCapture keyCapture;

    public OptionsMenu(Command back, OptionsFacade facade, Node guiNode, KeyCapture keyCapture) {
        this.facade = facade;
        this.guiNode = guiNode;
        this.back = back;
        this.keyCapture = keyCapture;
        initLemurComponents();
    }
    protected void initLemurComponents() {
        if (guiNode == null) {
            return;
        }

        rootContainer = new Container();

        rootContainer.addChild(new Label("OPTIONS", RedEchoesTheme.WINDOW_TITLE));

        TabbedPanel tabs = rootContainer.addChild(new TabbedPanel(RedEchoesTheme.STYLE));
        tabs.addTab("GRAPHICS", graphicsPage());
        tabs.addTab("AUDIO", audioPage());
        tabs.addTab("CONTROLS", controlsPage());
        tabs.addTab("GAME", gamePage());

        // Actions side by side at the bottom of the window
        Container actions = rootContainer.addChild(
                new Container(new SpringGridLayout(Axis.X, Axis.Y), RedEchoesTheme.BUTTON_ROW));

        Button setDefaultBtn = actions.addChild(new Button("DEFAULT"));
        setDefaultBtn.addClickCommands(source -> {
            facade.resetToDefaults();
        });

        Button exitBtn = actions.addChild(new Button("BACK", RedEchoesTheme.DANGER));
        exitBtn.addClickCommands(source -> back.execute());

        Button applyBtn = actions.addChild(new Button("APPLY", RedEchoesTheme.PRIMARY));
        applyBtn.addClickCommands(source -> {
            System.out.println(facade.hasPendingChanges());
            facade.apply();
        });

        statusLabel = rootContainer.addChild(new Label(""));
    }

    private static Container page() {
        return new Container(new SpringGridLayout(Axis.Y, Axis.X), RedEchoesTheme.TAB_PAGE);
    }

    /** Shows the change in the status line for settings that are not saved yet. */
    private void preview(String text) {
        statusLabel.setText(text + " (preview only)");
    }

    private Container graphicsPage() {
        Container page = page();

        SelectorWidget resolution = page.addChild(new SelectorWidget("Resolution",
                List.of("1280 x 720", "1600 x 900", "1920 x 1080", "2560 x 1440"), 0));
        resolution.setListener(v -> preview("Resolution: " + v));

        widthSlider = page.addChild(new IntSliderWidget("Width", 200, 1920, SettingsInit.windowSizeOption.getWidth()));
        heightSlider = page.addChild(new IntSliderWidget("Height", 200, 1080, SettingsInit.windowSizeOption.getHeight()));
        widthSlider.setListener(v -> {
            statusLabel.setText("Volume: " + v);
            facade.changeSetting("windowWidthSetting", v);
        });

        heightSlider.setListener(v -> {
            statusLabel.setText("Volume: " + v);
            facade.changeSetting("windowHeightSetting", v);
        });

        SelectorWidget quality = page.addChild(new SelectorWidget("Quality",
                List.of("LOW", "MEDIUM", "HIGH", "ULTRA"), 2));
        quality.setListener(v -> preview("Quality: " + v));

        SwitchWidget fullscreen = page.addChild(new SwitchWidget("Fullscreen", false));
        fullscreen.setListener(on -> preview("Fullscreen: " + (on ? "on" : "off")));

        SwitchWidget vsync = page.addChild(new SwitchWidget("VSync", true));
        vsync.setListener(on -> preview("VSync: " + (on ? "on" : "off")));
        return page;
    }

    private Container audioPage() {
        Container page = page();
        for (String channel : new String[] {"Master", "Music", "Effects"}) {
            IntSliderWidget volume = page.addChild(new IntSliderWidget(channel, 0, 100, 80));
            volume.setListener(v -> preview(channel + " volume: " + v));
        }

        musicSwitch = page.addChild(new SwitchWidget("Music", true));
        musicSwitch.setListener(on -> {
            statusLabel.setText("Music: " + (on ? "on" : "off"));
            // facade.setMusicEnabled(on);
        });
        return page;
    }

    private Container controlsPage() {
        Container page = page();
        Object[][] bindings = {
                {"Forward", KeyInput.KEY_W}, {"Back", KeyInput.KEY_S},
                {"Left", KeyInput.KEY_A}, {"Right", KeyInput.KEY_D},
                {"Jump", KeyInput.KEY_SPACE}, {"Interact", KeyInput.KEY_E}};
        for (Object[] binding : bindings) {
            String action = (String) binding[0];
            KeyBindWidget key = page.addChild(new KeyBindWidget(action, (Integer) binding[1], keyCapture));
            key.setListener(code -> preview(action + ": " + KeyNames.getName(code)));
        }

        IntSliderWidget sensitivity = page.addChild(new IntSliderWidget("Mouse", 1, 10, 5));
        sensitivity.setListener(v -> preview("Mouse sensitivity: " + v));
        return page;
    }

    private Container gamePage() {
        Container page = page();
        nameField = page.addChild(new TextFieldWidget("Player name", "Player", RedEchoesTheme.CONTROL_WIDTH));
        nameField.setListener(text -> {
            // facade.setPlayerName(text);
        });

        SelectorWidget language = page.addChild(new SelectorWidget("Language",
                List.of("ENGLISH", "ITALIANO", "ESPAÑOL"), 0));
        language.setListener(v -> preview("Language: " + v));
        return page;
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
        keyCapture.cancel();
        if (rootContainer != null) {
            // Hidden screens are detached, not just culled: Lemur also picks culled spatials,
        // so an invisible menu would still catch the mouse over other windows (e.g. the pause menu).
            rootContainer.removeFromParent();
        }
        if (confirmDialog != null) {
            confirmDialog.removeFromParent();
            confirmDialog = null;
        }
    }

    @Override
    public void show() {
        this.visible = true;
        if (rootContainer != null && rootContainer.getParent() == null) {
            guiNode.attachChild(rootContainer);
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