package com.kartersanamo.rank.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

public class PlayerRankChangeEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID uniqueId;
    private final String oldRank;
    private final String newRank;

    public PlayerRankChangeEvent(UUID uniqueId, String oldRank, String newRank) {
        this.uniqueId = uniqueId;
        this.oldRank = oldRank;
        this.newRank = newRank;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

    public String getOldRank() {
        return oldRank;
    }

    public String getNewRank() {
        return newRank;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
