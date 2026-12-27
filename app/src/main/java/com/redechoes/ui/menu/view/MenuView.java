package com.redechoes.ui.menu.view;

import java.util.function.Consumer;

/**
 * What the menu controller may ask the main menu view to display.
 */
public interface MenuView {
    void showWorkInProgress(String feature);

    void askConfirmation(String question, Consumer<Boolean> onAnswer);
}