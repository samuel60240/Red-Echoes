package com.redechoes.options;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.rmi.registry.Registry;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SettingsRegistryTest {

    static Setting<Integer> aIntegerSetting = new Setting<Integer>("aIntegerSetting", 50, v -> v >= 0 && v <= 100 );
    static Setting<Boolean> aBooleanSetting = new Setting<Boolean>("aBooleanSetting", true, v -> ! (v==null));
    static Setting<String> aStringSetting = new Setting<String>("aStringSetting", "default", v -> v.length() < 10);
    static SettingsRegistry registry;

     @BeforeAll
     static void setUp(){
         registry = new SettingsRegistry(List.of(aIntegerSetting, aBooleanSetting, aStringSetting));
     }

    @Test
    void constructor_null_argument_throwsNullPointerException(){
        assertThrows(NullPointerException.class, () -> new SettingsRegistry(null));
    }

    @Test
    void createMementoTest(){
        SettingsMemento memento = registry.createMemento();
        assertEquals(aIntegerSetting.getValue(), memento.values().get(aIntegerSetting.getKey()));
        assertEquals(aBooleanSetting.getValue(), memento.values().get(aBooleanSetting.getKey()));
        assertEquals(aStringSetting.getValue(), memento.values().get(aStringSetting.getKey()));
    }

    /*
      + createMemento() : SettingsMemento
      + restore(m : SettingsMemento) : void
      + applyChanges(since : SettingsMemento) : List<Setting<?>>
      + resetToDefaults() : void
    * */
}
