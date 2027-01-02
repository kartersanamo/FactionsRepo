package com.kartersanamo.rank;

import java.util.UUID;

/**
 * One stored player row from the Rank database.
 */
public record RankedPlayer(UUID uuid, String name, String rankId) {
}
