package com.redechoes.options;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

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
        assertEquals(50, memento.values().get("aIntegerSetting"));
        assertEquals(true, memento.values().get("aBooleanSetting"));
        assertEquals("default", memento.values().get("aStringSetting"));
    }

    @Test
    void after_change_newMementoDiffersFromOld(){
        SettingsMemento memento1 = registry.createMemento();
        Setting<Integer> setting = (Setting<Integer>) registry.getSetting("aIntegerSetting");
        setting.set(10);
        SettingsMemento memento2 = registry.createMemento();
        assertNotEquals(memento1.values().get("aIntegerSetting"), memento2.values().get("aIntegerSetting"));
        assertEquals(10, memento2.values().get("aIntegerSetting"));
    }

    @Test
    void after_change_newMementoStoresCorrectValues(){
        Setting<Integer> integerSetting = (Setting<Integer>) registry.getSetting("aIntegerSetting");
        Setting<Boolean> booleanSetting = (Setting<Boolean>) registry.getSetting("aBooleanSetting");
        Setting<String> stringSetting = (Setting<String>) registry.getSetting("aStringSetting");
        integerSetting.set(10);
        booleanSetting.set(false);
        stringSetting.set("new");
        SettingsMemento memento2 = registry.createMemento();
        assertEquals(10, memento2.values().get("aIntegerSetting"));
        assertEquals(false, memento2.values().get("aBooleanSetting"));
        assertEquals("new", memento2.values().get("aStringSetting"));
    }


    @Test
    void restoreTest(){
        SettingsMemento memento1 = registry.createMemento();
        Setting<Integer> setting = (Setting<Integer>) registry.getSetting("aIntegerSetting");
        setting.set(10);
        registry.restore(memento1);
        SettingsMemento memento2 = registry.createMemento();
        for (var entry : memento1.values().entrySet()){
            assertEquals(entry.getValue(), memento2.values().get(entry.getKey()));
        }
    }

    @Test
    void applyChanges_null_argument_throwsNullPointerException(){
         assertThrows(NullPointerException.class, () -> registry.applyChanges(null));
    }

    @Test
    void resetToDefaultsTest(){
        Setting<Integer> integerSetting = (Setting<Integer>) registry.getSetting("aIntegerSetting");
        Setting<Boolean> booleanSetting = (Setting<Boolean>) registry.getSetting("aBooleanSetting");
        Setting<String> stringSetting = (Setting<String>) registry.getSetting("aStringSetting");
        integerSetting.set(10);
        booleanSetting.set(false);
        stringSetting.set("new");
        registry.resetToDefaults();
        SettingsMemento memento1 = registry.createMemento();
        assertEquals(50, memento1.values().get("aIntegerSetting"));
        assertEquals(true, memento1.values().get("aBooleanSetting"));
        assertEquals("default", memento1.values().get("aStringSetting"));
    }


    /*
      + resetToDefaults() : void
      + subscribe(SettingsObserver): void
      + unsubscribe(SettingsObserver) : void
      + notifyObservers(List<SettingsObserver>) : void
    * */
}
