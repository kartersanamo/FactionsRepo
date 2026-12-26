package com.kartersanamo.hub.realm;

public record RealmStatus(String game, String theme, String version, long startedAt, long graceEndsAt) {

    public static RealmStatus unknown() {
        return new RealmStatus("Factions", "Nature", "1.8.9", 0L, 0L);
    }

    public boolean hasAge() {
        return startedAt > 0L;
    }
}
