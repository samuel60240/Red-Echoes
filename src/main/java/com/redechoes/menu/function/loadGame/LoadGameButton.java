package com.redechoes.menu.function.loadGame;

public class LoadGameButton {

    private static final float ENABLED_OPACITY = 1.0f;
    private static final float DISABLED_OPACITY = 0.35f;

    private final LoadGameManager manager;
    private boolean isClickable;
    private float opacity;

    public LoadGameButton(LoadGameManager manager) {
        this.manager = manager;
        updateState(false);
    }

    public void updateState(boolean hasSaves) {
        this.isClickable = hasSaves;
        this.opacity = hasSaves ? ENABLED_OPACITY : DISABLED_OPACITY;
    }

    public void onClick() {
        if (!isClickable || manager == null) {
            return;
        }
        manager.printSaveSlotsPreview();
    }

    public boolean isClickable() {
        return isClickable;
    }

    public float getOpacity() {
        return opacity;
    }
}