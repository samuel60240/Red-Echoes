package com.redechoes.options;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SettingTest<T> {
    private static final int DEFAULT = 50;

    private Setting<Integer> setting;

    @BeforeEach
    void setUp() {
        setting = new Setting<>("volume", DEFAULT);
    }

    @Test
    void get_afterCreation_returnsDefaultValue() {
        setting = new Setting<>("volume", 50);
        assertEquals(50, setting.get());
    }


}
