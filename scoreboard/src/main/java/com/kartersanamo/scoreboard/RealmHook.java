package com.kartersanamo.scoreboard;

import com.kartersanamo.core.util.Brand;
import com.kartersanamo.factionsrealm.FactionsRealmPlugin;

final class RealmHook {

    private RealmHook() {
    }

    static String title() {
        FactionsRealmPlugin plugin = FactionsRealmPlugin.getInstance();
        if (plugin == null) {
            return "Factions: " + Brand.getServerName();
        }

        String game = plugin.getGame() == null || plugin.getGame().isBlank() ? "Factions" : plugin.getGame();
        String theme = plugin.getTheme() == null || plugin.getTheme().isBlank()
                ? Brand.getServerName()
                : plugin.getTheme();
        return game + ": " + theme;
    }
}
