package com.redechoes.view;

import com.redechoes.model.MenuOption;

import java.util.function.Consumer;

/**
 * Displays the main menu and forwards the player's choices to the controller.
 */
public class MainMenuView {

    private Consumer<MenuOption> onOptionSelected = option -> { };

    public void setOnOptionSelected(Consumer<MenuOption> listener) {
        this.onOptionSelected = listener;
    }

    public void show() {
        // TODO: draw the main menu
    }

    public void hide() {
        // TODO: remove the main menu from the screen
    }

    /** Called by the UI when the player selects an option. */
    protected void select(MenuOption option) {
        onOptionSelected.accept(option);
    }
}
