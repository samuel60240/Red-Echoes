package com.redechoes.options;


import lombok.Getter;

import java.util.function.Predicate;

public class Setting<T> {
    @Getter
    private final String key;
    private T value;
    private final T DEFAULT;
    Predicate<T> condition;

    public Setting(String key, T value, Predicate<T> condition) {
        this.key = key;
        this.value = value;
        this.DEFAULT = value;
        this.condition = condition;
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
        this.value = this.DEFAULT;
    }
}
