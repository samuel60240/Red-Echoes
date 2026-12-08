package com.redechoes.options;

import lombok.Getter;

public class Setting<T> {
    private String key;
    private T value;
    public Setting(String key, T value) {
        this.key = key;
        this.value = value;
    }

    public T get(){
        return this.value;
    }
}
