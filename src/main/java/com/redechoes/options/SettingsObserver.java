package com.redechoes.options;

import java.util.List;

public interface SettingsObserver {
    void update(List<Setting<?>> changed);
}
