package com.redechoes.ui.screen;

public interface Screen {
    void close();

    void show();

    /** Called by the stack when an overlay covers this screen (false) or goes away (true). */
    default void setInputEnabled(boolean enabled) {
    }
}