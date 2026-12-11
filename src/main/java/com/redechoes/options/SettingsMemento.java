package com.redechoes.options;

import java.util.HashMap;
import java.util.Map;

public final class SettingsMemento {
    private final Map<String, Object> values;

    SettingsMemento (Map<String, Object> values){
        this.values = values;
    }

    Map<String, Object> values() {
        return values;
    }
}
