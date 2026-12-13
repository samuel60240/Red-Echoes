package com.redechoes.options;

import java.util.*;

public class SettingsRegistry {
    private Map<String, Setting<?>> settings = new LinkedHashMap<>();
    private List<SettingsObserver> observers = new ArrayList<>();

    public SettingsRegistry(Collection<? extends Setting<?>> list) {
        for (Setting<?> s : list) {
            settings.put(s.getKey(), s);
        }
    }

    SettingsMemento createMemento() {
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
        for (Setting<?> s : settings.values()) {
            if (since.values().containsKey(s.getKey())) {
                notifyObservers();
                break;
            }
        }
    }

    public void resetToDefaults() {
        for (Setting<?> s : settings.values()) {
            s.resetToDefault();
        }
    }

    public void subscribe(SettingsObserver observer){
        observers.add(observer);
    }

    public void unsubscribe(SettingsObserver observer){
        observers.remove(observer);
    }

    public void notifyObservers(){
        List<Setting<?>> list =  List.copyOf(settings.values());
        for (var observer : observers){
            observer.update(list);
        }
    }

    public List<Setting<?>> all(){
        return List.copyOf(settings.values());
    }
}
