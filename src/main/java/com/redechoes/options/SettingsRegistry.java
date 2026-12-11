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
}
