package com.kartersanamo.faction.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.systems.FactionSystem;
import com.kartersanamo.faction.systems.PointAwardService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class BasePointsMenu extends Menu {
    private static final int[] AWARD_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final FactionSystem factionSystem;

    public BasePointsMenu(FactionSystem factionSystem) {
        super("base_points", ColorUtil.translate("&bBase Points"), 54);
        this.factionSystem = factionSystem;
        build();
    }

    private static String intervalLabel(int minutes) {
        if (minutes <= 0) {
            return "";
        }
        return "(" + minutes + " Minutes)";
    }

    private void build() {
        ItemStack filler = new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data((short) 15)
                .name("&8")
                .build();
        for (int slot = 0; slot < 54; slot++) {
            setItem(slot, filler);
        }

        PointAwardService points = factionSystem.getPoints();
        int valueTopInterval = points.valueTopIntervalMinutes();
        int index = 0;

        setAward(index++, Material.GOLD_INGOT, true, "Value Top #1", intervalLabel(valueTopInterval),
                points.valueTopPointsForRank(1));
        setAward(index++, Material.GOLD_INGOT, false, "Value Top #2", intervalLabel(valueTopInterval),
                points.valueTopPointsForRank(2));
        setAward(index++, Material.GOLD_NUGGET, false, "Value Top #3", intervalLabel(valueTopInterval),
                points.valueTopPointsForRank(3));
        setAward(index++, Material.GOLD_NUGGET, false, "Value Top #4-10", intervalLabel(valueTopInterval),
                points.valueTopPointsForRank(4));
        setAward(index++, Material.TNT, true, "Raid Riot Win", "", points.pointsFor(PointAwardService.RAID_RIOT));
        setAward(index++, Material.TNT, true, "Big Raid Event", "", points.pointsFor(PointAwardService.BIG_RAID_EVENT));
        setAward(index++, Material.TNT, false, "Small Raid Event", "", points.pointsFor(PointAwardService.SMALL_RAID_EVENT));
        setAward(index++, Material.NETHER_STAR, false, "Raid Outpost",
                intervalLabel(points.intervalMinutes(PointAwardService.RAID_OUTPOST)),
                points.pointsFor(PointAwardService.RAID_OUTPOST));
        setAward(index++, Material.BEACON, true, "Havoc Outpost",
                intervalLabel(points.intervalMinutes(PointAwardService.HAVOC_OUTPOST)),
                points.pointsFor(PointAwardService.HAVOC_OUTPOST));
        setAward(index++, Material.REDSTONE_TORCH_ON, false, "Havoc Breach", "",
                points.pointsFor(PointAwardService.HAVOC_BREACH));
        setAward(index++, Material.OBSIDIAN, false, "Raid Bash Side", "",
                points.pointsFor(PointAwardService.RAID_BASH_SIDE));
        setAward(index++, Material.OBSIDIAN, true, "Raid Bash Main", "",
                points.pointsFor(PointAwardService.RAID_BASH_MAIN));
        setAward(index++, Material.BOAT, false, "Sunken Outpost",
                intervalLabel(points.intervalMinutes(PointAwardService.SUNKEN_OUTPOST)),
                points.pointsFor(PointAwardService.SUNKEN_OUTPOST));
        setAward(index++, Material.WATER_BUCKET, false, "Strongholds",
                intervalLabel(points.intervalMinutes(PointAwardService.STRONGHOLDS)),
                points.pointsFor(PointAwardService.STRONGHOLDS));
        setAward(index++, Material.NETHER_STAR, false, "Outposts",
                intervalLabel(points.intervalMinutes(PointAwardService.OUTPOSTS)),
                points.pointsFor(PointAwardService.OUTPOSTS));
        setAward(index++, Material.PAPER, false, "Chat Games", "", points.pointsFor(PointAwardService.CHAT_GAMES));
        setAward(index++, Material.BOOK, false, "Challenges", "", points.pointsFor(PointAwardService.CHALLENGES));
        setAward(index++, Material.BOOK_AND_QUILL, false, "Quests", "", points.pointsFor(PointAwardService.QUESTS));
        setAward(index++, Material.DIAMOND_SWORD, false, "LMS",
                intervalLabel(points.intervalMinutes(PointAwardService.LMS)),
                points.pointsFor(PointAwardService.LMS));
        setAward(index++, Material.CHEST, false, "Dead Mans Chest", "",
                points.pointsFor(PointAwardService.DEAD_MANS_CHEST));
        setAward(index++, Material.SKULL_ITEM, false, "Bosses", "(Per Kill)",
                points.pointsFor(PointAwardService.BOSSES));
        setAward(index, Material.GOLD_SWORD, false, "Mini Games", "",
                points.pointsFor(PointAwardService.MINI_GAMES));

        setItem(4, new ItemBuilder(Material.BEACON)
                .name("&eFaction Core Required")
                .lore(
                        "&7Must place via /f setcore to earn Base Points.",
                        "&7Picking up your core resets Base Points to 0."
                )
                .build());
    }

    public void openFor(Player player) {
        Faction faction = factionSystem.getFaction(player.getUniqueId());
        if (faction != null) {
            setItem(49, new ItemBuilder(Material.SIGN)
                    .name("&a" + faction.getName())
                    .lore(
                            "&7Points: &f" + Faction.formatPoints(faction.getPoints()),
                            "&7Core: " + (faction.hasCorePlaced() ? "&aPlaced" : "&cNot placed")
                    )
                    .build());
        } else {
            setItem(49, new ItemBuilder(Material.SIGN)
                    .name("&aManual Edits")
                    .lore("&7Staff can set points with /f points <faction> <amt>.")
                    .build());
        }
        open(player);
    }

    private void setAward(int index, Material material, boolean glow, String name, String extra, double amount) {
        if (index < 0 || index >= AWARD_SLOTS.length) {
            return;
        }
        String displayName = (amount > 0D ? "&a" : "&c") + name;
        if (extra != null && !extra.isEmpty()) {
            displayName += " " + extra;
        }
        ItemBuilder builder = new ItemBuilder(material)
                .name(displayName)
                .lore("&f" + (amount > 0D ? "+" : "") + Faction.formatPoints(amount) + " &bBase Points");
        if (glow) {
            builder.glow();
        }
        setItem(AWARD_SLOTS[index], builder.build());
    }
}
