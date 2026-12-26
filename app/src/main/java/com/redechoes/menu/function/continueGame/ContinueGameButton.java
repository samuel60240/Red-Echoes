package com.redechoes.menu.function.continueGame;

public class ContinueGameButton {

    private static final float ENABLED_OPACITY = 1.0f;
    private static final float DISABLED_OPACITY = 0.35f;

    private final ContinueGameManager manager;
    private boolean isClickable;
    private float opacity;

    public ContinueGameButton(ContinueGameManager manager) {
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
        int saveId = manager.loadMostRecentSave();
        manager.printSaveInfo(saveId);
    }

    public boolean isClickable() {
        return isClickable;
    }

    public float getOpacity() {
        return opacity;
    }
}