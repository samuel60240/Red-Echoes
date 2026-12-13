package com.redechoes.options;
import com.jme3.app.SimpleApplication;
import com.jme3.system.AppSettings;
import com.redechoes.menu.function.options.*;

import java.nio.file.Path;
import java.sql.Array;
import java.util.List;

public class SettingsInit {
    private AppSettings settings;
    private static SettingsRegistry registry;
    public static WindowSizeOption windowSizeOption;
    public static OptionsFacade facade;

    private static Setting<Integer> windowWidthSetting = new Setting<>("windowWidthSetting", 960, v ->
        v >= 200 && v <= 1920
    );
    private static Setting<Integer> windowHeightSetting = new Setting<>("windowHeightSetting", 540, v ->
        v >= 200 && v <= 1080
    );

    public SettingsInit(SimpleApplication app, AppSettings settings) {
        this.settings = settings;
        registry = new SettingsRegistry(List.of(
                windowWidthSetting,
                windowHeightSetting
        ));
        facade = new OptionsFacade(new SettingsStorage(Path.of("options/savefile.json")), registry);
        windowSizeOption = new WindowSizeOption(app, settings, "windowWidthSetting", "windowHeightSetting", 960, 540);
        registry.subscribe(windowSizeOption);
    }

}
