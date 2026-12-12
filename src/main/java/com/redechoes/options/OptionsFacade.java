package com.redechoes.options;

import java.util.Objects;

public class OptionsFacade {
    private SettingsStorage dataManager;
    private SettingsRegistry registry;
    private final SettingsMemento snapshot;
    boolean changed = false;


    public OptionsFacade(SettingsStorage dataManager, SettingsRegistry registry) {
        Objects.requireNonNull(dataManager);
        Objects.requireNonNull(registry);
        this.dataManager = dataManager;
        this.registry = registry;

        snapshot = registry.createMemento();
    }

    public void changeSetting(String settingKey, Object value) {
        Setting<?> setting = registry.getSetting(settingKey);
        if(!setting.getValue().equals(value)){
            setting.set(value);
            changed = true;
        }
    }

    public void apply(){
        registry.applyChanges(snapshot);
        changed = false;
    }

    public void cancel(){
        registry.restore(snapshot);
        changed = false;
    }

    public boolean hasPendingChanges(){
        return changed;
    }

    public void resetToDefaults(){
        registry.resetToDefaults();
        registry.applyChanges(snapshot);
        changed = false;
    }
}
