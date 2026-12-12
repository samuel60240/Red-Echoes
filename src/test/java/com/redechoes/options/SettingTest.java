package com.redechoes.options;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.internal.matchers.Null;

import static org.junit.jupiter.api.Assertions.*;

public class SettingTest<T> {
    private static final int DEFAULT = 50;
    private static final String KEY = "volume";

    private Setting<Integer> setting;

    @BeforeEach
    void setUp() {
        setting = new Setting<>(KEY, DEFAULT, v -> v >= 0 && v <= 100);
    }

    @Test
    void get_afterCreation_returnsDefaultValue() {
        assertEquals(50, setting.getValue());
    }

    @Test
    void afterCreation_returnsKey() {
        assertEquals(KEY, setting.getKey());
    }

    @Test
    void constructor_invalidDefaultValue_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Setting<Integer>(KEY, -1, v -> v >= 0 && v <= 100), "Invalid default value " + -1 + " for setting '" + KEY + "'");
    }

    @Test
    void constructor_nullValue_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Setting<Integer>(KEY, null, v -> v >= 0 && v <= 100));
    }

    @Test
    void constructor_nullCondition_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Setting<Integer>(KEY, DEFAULT, null));
    }

    @Test
    void set_validValue_returnsTrueAndStoresValue() {
        assertTrue(setting.set(75));
        assertEquals(75, setting.getValue());
    }

    @Test
    void set_invalidValue_returnsFalseAndKeepsPreviousValue() {
        setting.set(75);
        assertFalse(setting.set(1000));
        assertEquals(75, setting.getValue());
    }

    @Test
    void set_invalidTypeValue_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> setting.set("56"));
    }

    @Test
    void set_invalidValueOnFreshSetting_keepsDefault() {
        assertFalse(setting.set(-1));
        assertEquals(DEFAULT, setting.getValue());
    }

    @Test
    void resetToDefault_afterChange_restoresDefaultValue() {
        setting.set(10);
        setting.resetToDefault();
        assertEquals(DEFAULT, setting.getValue());
    }

    @Test
    void resetToDefault_whenAlreadyDefault_doesNothingBad() {
        setting.resetToDefault();

        assertEquals(DEFAULT, setting.getValue());
    }

    @Test
    void set_afterReset_worksAgain() {
        setting.set(10);
        setting.resetToDefault();

        assertTrue(setting.set(20));
        assertEquals(20, setting.getValue());
    }
}
