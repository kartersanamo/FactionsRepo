package com.kartersanamo.faction.menu;

import com.kartersanamo.core.config.PluginConfig;
import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ExpeditionPointsMenu extends Menu {
    private static final int[] AWARD_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final FactionSystem factionSystem;
    private final PluginConfig config;

    public ExpeditionPointsMenu(FactionSystem factionSystem) {
        super("expedition_points", ColorUtil.translate("&3Expedition Points"), 54);
        this.factionSystem = factionSystem;
        this.config = new PluginConfig(factionSystem.getPlugin());
        build();
    }

    private double amount(String path, double fallback) {
        return config.getDouble("expedition-points." + path, fallback);
    }

    private void build() {
        ItemStack filler = new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data((short) 15)
                .name("&8")
                .build();
        for (int slot = 0; slot < 54; slot++) {
            setItem(slot, filler);
        }

        int index = 0;
        index = setAward(index, Material.GOLD_SWORD, (short) 0, "Player Kill in Expeditions", amount("player-kill", 1));
        index = setAward(index, Material.INK_SACK, (short) 1, "Player Death in Expeditions", amount("player-death", -1));
        index = setAward(index, Material.WOOL, (short) 14, "Expeditions KOTH Capture", amount("koth-capture", 300));
        index = setAward(index, Material.NETHER_STAR, (short) 0, "Expeditions Outpost", amount("outpost", 3));
        index = setAward(index, Material.BEACON, (short) 0, "Expeditions Boss Kill", amount("boss-kill", 50));
        setAward(index, Material.SLIME_BLOCK, (short) 0, "Most Damage at Boss Event", amount("boss-event-most-damage", 200));

        setItem(4, new ItemBuilder(Material.COMPASS)
                .name("&3Expedition Points")
                .lore(
                        "&7Expedition Points rank factions",
                        "&7by expedition activity."
                )
                .build());
    }

    public void openFor(Player player) {
        Faction faction = factionSystem.getFaction(player.getUniqueId());
        if (faction != null) {
            setItem(49, new ItemBuilder(Material.SIGN)
                    .name("&a" + faction.getName())
                    .lore("&7Expedition Points: &f" + Faction.formatPoints(faction.getExpeditionPoints()))
                    .build());
        } else {
            setItem(49, new ItemBuilder(Material.SIGN)
                    .name("&aManual Edits")
                    .lore("&7Expedition Points are stored per faction.")
                    .build());
        }
        open(player);
    }

    private int setAward(int index, Material material, short data, String name, double amount) {
        if (index < 0 || index >= AWARD_SLOTS.length) {
            return index;
        }
        String displayName = (amount > 0D ? "&a" : "&c") + name;
        setItem(AWARD_SLOTS[index], new ItemBuilder(material)
                .data(data)
                .name(displayName)
                .lore("&f" + (amount > 0D ? "+" : "") + Faction.formatPoints(amount) + " &3Expedition Points")
                .build());
        return index + 1;
    }
}
