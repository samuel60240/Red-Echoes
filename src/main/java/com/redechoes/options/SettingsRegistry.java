package com.redechoes.options;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class SettingsRegistry {
    private Map<String, Setting<?>> settings = new LinkedHashMap<>();

    public SettingsRegistry(Collection<? extends Setting<?>> list) {
        for (Setting<?> s : list) {
            settings.put(s.getKey(), s);
        }
    }


    public SettingsMemento createMemento() {
        Map<String, Object> mementoMap = new LinkedHashMap<>();
        for (var entry : settings.entrySet()) {
            mementoMap.put(entry.getKey(), entry.getValue().getValue());
        }
        return new SettingsMemento(mementoMap);
    }
}
