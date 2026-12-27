package com.kartersanamo.faction.model;

/**
 * Outcome of a faction action. The system returns this; commands map it to messages.
 */
public enum FactionResult {
    SUCCESS,
    NOT_IN_FACTION,
    ALREADY_IN_FACTION,
    NO_PERMISSION,
    NOT_LEADER,
    NOT_YOUR_CLAIM,
    ALREADY_CLAIMED,
    NOT_CLAIMED,
    OTHER_CLAIM,
    NOT_ENOUGH_POWER,
    NOT_ENOUGH,
    INVALID_AMOUNT,
    INVALID_NAME,
    INVALID_RANK,
    NAME_TAKEN,
    FACTION_NOT_FOUND,
    PLAYER_NOT_FOUND,
    NOT_MEMBER,
    ALREADY_MEMBER,
    BANNED,
    NO_INVITE,
    INVITE_MISSING,
    IS_LEADER,
    TARGET_IS_LEADER,
    PERMANENT,
    NO_HOME,
    WARP_MISSING,
    SELF,
    CORE_ALREADY_PLACED,
    CORE_NOT_PLACED,
    CORE_NOT_IN_BASE,
    CORE_COOLDOWN,
    CORE_SHIELDED,
    CORE_PEACEFUL,
    CORE_FRIENDLY,
    CORE_NEED_OWN,
    CORE_PLACED,
    INVALID_TIME,
    FAILED;

    public boolean ok() {
        return this == SUCCESS;
    }
}
