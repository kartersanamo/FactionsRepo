package com.kartersanamo.faction.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.core.util.TimeUtil;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class FactionCoreMenu extends Menu {
    private final FactionSystem factionSystem;
    private final Faction faction;

    public FactionCoreMenu(FactionSystem factionSystem, Faction faction) {
        super("faction_core", ColorUtil.translate("&bYour Faction Core"), 27);
        this.factionSystem = factionSystem;
        this.faction = faction;
        build();
    }

    private void build() {
        setItem(10, new ItemBuilder(Material.WATCH)
                .name("&6&lCore Statistics")
                .lore(
                        "&7Placed: &f" + TimeUtil.formatUnix(faction.getCorePlacedAt()),
                        "&7Points: &f" + Faction.formatPoints(faction.getPoints())
                )
                .build());
        setItem(13, new ItemBuilder(Material.BEACON)
                .name("&b&lFaction Core")
                .lore(
                        "&7This is the core of your faction.",
                        "&7Protect it at all costs. It holds",
                        "&7all of your &bpoints&7.",
                        "&8",
                        "&7The core's &6location &7is marked on /f map."
                )
                .glow()
                .build());
        setItem(16, new ItemBuilder(Material.BARRIER)
                .name("&c&lPick up Core")
                .lore(
                        "&4&lWarning: &7This will RESET all of your",
                        "&bpoints &7and will make it impossible",
                        "&7to gain them until your core is replaced."
                )
                .build());
        setClickHandler(16, event -> {
            Player player = (Player) event.getWhoClicked();
            player.closeInventory();
            FactionResult result = factionSystem.pickupCore(player, faction);
            switch (result) {
                case SUCCESS -> factionSystem.getMessages().send(player, "core.picked-up");
                case NOT_LEADER -> factionSystem.getMessages().send(player, "core.leader-only");
                case CORE_NOT_PLACED -> factionSystem.getMessages().send(player, "core.not-placed");
                default -> factionSystem.getMessages().send(player, "general.could-not");
            }
        });
    }
}
