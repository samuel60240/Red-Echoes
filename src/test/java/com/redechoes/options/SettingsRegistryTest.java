package com.redechoes.options;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Objects;

public class SettingsRegistryTest {

    Setting<Integer> aIntegerSetting = new Setting<Integer>("aIntegerSetting", 50, v -> v >= 0 && v <= 100 );
    Setting<Boolean> aBooleanSetting = new Setting<Boolean>("aBooleanSetting", true, Objects::isNull);
    Setting<String> aStringSetting = new Setting<String>("aStringSetting", "default", v -> v.length() < 10);
    private Setting<Integer> setting;
    /*
      + createMemento() : SettingsMemento
      + restore(m : SettingsMemento) : void
      + applyChanges(since : SettingsMemento) : List<Setting<?>>
      + resetToDefaults() : void
    * */
}
