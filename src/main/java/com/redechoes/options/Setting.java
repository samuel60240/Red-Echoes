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
    private final Predicate<T> condition;

    public Setting(String key, T value, Predicate<T> condition) {
        Objects.requireNonNull(condition);
        if(!condition.test(value)) throw new IllegalArgumentException("Invalid default value " + value + " for setting '" + key + "'");
        this.key = key;
        this.condition = condition;
        this.value = value;
        this.defaultValue = value;
    }

    @SuppressWarnings("unchecked")
    public boolean set(Object value){
        T typedValue = (T) value;
        if(condition.test(typedValue)) {
            this.value = typedValue;
            return true;
        }
        else return false;
    }

    public void resetToDefault() {
        this.value = this.defaultValue;
    }
}
