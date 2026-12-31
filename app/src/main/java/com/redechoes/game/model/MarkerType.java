package com.redechoes.game.model;

/** What a marked object of the map is. */
public enum MarkerType {
    /** Leads to another area. */
    DOOR,
    /** Where the player arrives when entering an area. */
    ARRIVAL,
    /** Goes into the inventory. */
    EQUIPMENT,
    /** Goes into the clues. */
    CLUE;

    public boolean isCollectible() {
        return this == EQUIPMENT || this == CLUE;
    }
}
