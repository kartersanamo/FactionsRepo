package com.kartersanamo.faction.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FactionEnemyCoreMenu extends Menu {
    private final FactionSystem factionSystem;
    private final Faction faction;

    public FactionEnemyCoreMenu(FactionSystem factionSystem, Faction faction) {
        super("faction_enemy_core", ColorUtil.translate("&c" + faction.getName() + "'s Faction Core"), 27);
        this.factionSystem = factionSystem;
        this.faction = faction;
        build();
    }

    private void build() {
        long remaining = faction.getCoreRaidCooldown() - System.currentTimeMillis();
        ItemStack pane = new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data((short) (remaining <= 0L ? 14 : 7))
                .name("&8")
                .build();
        for (int slot = 0; slot < 27; slot++) {
            setItem(slot, pane);
        }

        if (remaining <= 0L) {
            setItem(13, new ItemBuilder(Material.TNT)
                    .name("&c&lRAID!")
                    .lore(
                            "&7Click to officially raid &c" + faction.getName(),
                            "&8",
                            "&c • &fSteal 33% of &bpoints",
                            "&c • &f24 Hour Cooldown"
                    )
                    .build());
            setClickHandler(13, event -> {
                Player player = (Player) event.getWhoClicked();
                player.closeInventory();
                FactionResult result = factionSystem.raidCore(player, faction);
                switch (result) {
                    case SUCCESS -> {
                    }
                    case NOT_IN_FACTION -> factionSystem.getMessages().send(player, "general.not-in-faction");
                    case CORE_NEED_OWN -> factionSystem.getMessages().send(player, "core.need-own");
                    case CORE_NOT_PLACED -> factionSystem.getMessages().send(player, "core.target-not-placed");
                    case CORE_PEACEFUL -> factionSystem.getMessages().send(player, "core.peaceful");
                    case CORE_SHIELDED -> factionSystem.getMessages().send(player, "core.shielded");
                    case CORE_FRIENDLY -> factionSystem.getMessages().send(player, "core.friendly");
                    case CORE_COOLDOWN -> factionSystem.getMessages().send(player, "core.cooldown",
                            "time", factionSystem.formatCoreCooldown(faction));
                    default -> factionSystem.getMessages().send(player, "general.could-not");
                }
            });
        } else {
            setItem(13, new ItemBuilder(Material.WATCH)
                    .name("&4&lRaid Cooldown")
                    .lore(
                            "&c" + faction.getName() + " &7has recently been raided.",
                            "&7This core is on cooldown and cannot be raided.",
                            "&8",
                            "&fTime Remaining&7: &e" + factionSystem.formatCoreCooldown(faction)
                    )
                    .build());
        }
    }
}
