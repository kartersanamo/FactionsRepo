package com.kartersanamo.rank.event;

import lombok.Getter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

@Getter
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

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
