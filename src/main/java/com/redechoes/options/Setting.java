package com.redechoes.options;

import lombok.Getter;

public class Setting<T> {
    @Getter
    private String key;
    @Getter
    private T value;
    public Setting(String key, T value) {

    }
}
