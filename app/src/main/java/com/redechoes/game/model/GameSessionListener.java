package com.redechoes.game.model;

/** Told when the game makes progress worth saving: an object collected or a change of area. */
@FunctionalInterface
public interface GameSessionListener {

    void onProgress();
}
