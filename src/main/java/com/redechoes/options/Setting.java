package com.redechoes.options;

import lombok.Getter;

import java.util.Objects;
import java.util.function.Predicate;

public class Setting<T> {
    @Getter
    private final String key;
    @Getter
    private T value;
    private final T defaultValue;
    Predicate<T> condition;

    public Setting(String key, T value, Predicate<T> condition) {
        Objects.requireNonNull(condition);
        if(!condition.test(value)) throw new IllegalArgumentException();
        this.key = key;
        this.condition = condition;
        this.value = value;
        this.defaultValue = value;
    }

    public T get(){
        return this.value;
    }

    public boolean set(T value){
        if(condition.test(value)) {
            this.value = value;
            return true;
        }
        else return false;
    }

    public void resetToDefault() {
        this.value = this.defaultValue;
    }
}
