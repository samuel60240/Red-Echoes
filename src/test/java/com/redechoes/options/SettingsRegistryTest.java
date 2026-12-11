package com.redechoes.options;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

public class SettingsRegistryTest {

    Setting<Integer> aIntegerSetting = new Setting<Integer>("aIntegerSetting", 50, v -> v >= 0 && v <= 100 );
    Setting<Boolean> aBooleanSetting = new Setting<Boolean>("aBooleanSetting", true, v -> ! (v==null));
    Setting<String> aStringSetting = new Setting<String>("aStringSetting", "default", v -> v.length() < 10);

    @Test
    void constructor_null_argument_throwsNullPointerException(){
        assertThrows(NullPointerException.class, () -> new SettingsRegistry(null));
    }

    /*
      + createMemento() : SettingsMemento
      + restore(m : SettingsMemento) : void
      + applyChanges(since : SettingsMemento) : List<Setting<?>>
      + resetToDefaults() : void
    * */
}
