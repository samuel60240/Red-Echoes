package com.redechoes.options;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OptionsFacadeTest {
    static Setting<Integer> aIntegerSetting = new Setting<Integer>("aIntegerSetting", 50, v -> v >= 0 && v <= 100 );
    static Setting<Boolean> aBooleanSetting = new Setting<Boolean>("aBooleanSetting", true, v -> ! (v==null));
    static Setting<String> aStringSetting = new Setting<String>("aStringSetting", "default", v -> v.length() < 10);

    static SettingsStorage dataManager;
    static SettingsRegistry registry;

    static OptionsFacade facade;

    @BeforeAll
    static void setUp(){
        dataManager = new SettingsStorage();
        registry = new SettingsRegistry(List.of(aIntegerSetting, aBooleanSetting, aStringSetting));
        facade = new OptionsFacade(dataManager, registry);
    }

    @Test
    void constructor_null_argument_throwsNullPointerException(){
        assertThrows(NullPointerException.class, () -> new OptionsFacade(null, registry));
        assertThrows(NullPointerException.class, () -> new OptionsFacade(dataManager,null));
        assertThrows(NullPointerException.class, () -> new OptionsFacade(null, null));
    }

    @Test
    void changeSettingTest_wrongTypeArgument() {
        assertThrows(ClassCastException.class, () -> facade.changeSetting("aStringSetting", 75));
    }

    @Test
    void hasPendingChangesTest() {
        assertEquals(false, facade.hasPendingChanges());
        facade.changeSetting("aStringSetting", "new");
        assertEquals(true, facade.hasPendingChanges());
    }

    @Test
    void hasPendingChanges_afterApply_Test() {
        facade.changeSetting("aStringSetting", "new");
        facade.apply();
        assertFalse(facade.hasPendingChanges());
    }

    @Test
    void hasPendingChanges_afterCancel_Test() {
        facade.changeSetting("aStringSetting", "new");
        facade.cancel();
        assertFalse(facade.hasPendingChanges());
    }

    @AfterEach
    void reset(){
        dataManager = new SettingsStorage();
        registry = new SettingsRegistry(List.of(aIntegerSetting, aBooleanSetting, aStringSetting));
        facade = new OptionsFacade(dataManager, registry);
    }


}

/*subscribe(SettingsObserver)
+unsubscribe(SettingsObserver)
+notifyObservers(List)
* */
