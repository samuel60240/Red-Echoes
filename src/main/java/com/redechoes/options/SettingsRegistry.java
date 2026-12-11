package com.redechoes.options;

import java.util.Collection;
import java.util.HashMap;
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
        Map<String, Object> values = new HashMap<>();
        for (Setting<?> s : settings.values()) {
            values.put(s.getKey(), s.getValue());
        }
        return new SettingsMemento(values);
    }

    public Setting<?> getSetting(String key) {
        return settings.get(key);
    }

    public void restore(SettingsMemento memento) {
        for (Setting<?> s : settings.values()) {
            if (memento.values().containsKey(s.getKey())) {
                restoreOne(s, memento.values().get(s.getKey()));
            }
        }
    }
    @SuppressWarnings("unchecked")
    private <T> void restoreOne(Setting<T> setting, Object value) {
        setting.set((T) value);
    }

    public void applyChanges(SettingsMemento since) {
        boolean changed = false;
        for (Setting<?> s : settings.values()) {
            if (since.values().containsKey(s.getKey())) {
                changed = true;
            }
        }
    }

    public void resetToDefaults() {
        for (Setting<?> s : settings.values()) {
            s.resetToDefault();
        }
    }
}
