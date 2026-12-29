package com.redechoes.game.model;

import java.time.Instant;
import java.util.Optional;

/** A save as shown in a list. Saves created before dates existed have no date. */
public record SaveInfo(int id, Area area, Optional<Instant> savedAt) {
}
