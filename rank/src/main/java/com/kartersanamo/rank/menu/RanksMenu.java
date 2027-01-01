package com.kartersanamo.rank.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.Brand;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class RanksMenu extends Menu {

    private static final int[] PLAYER_SLOTS = {10, 11, 12, 13, 14, 15, 16, 31};
    private static final short[] GLASS = {7, 5, 6, 13, 1, 14, 14, 10};

    public RanksMenu(Player viewer) {
        super("ranks_menu", ColorUtil.translate("&8" + Brand.getServerName() + " &aPlayer Ranks"), 54);
        build(viewer);
    }

    private static ItemBuilder pane(short data) {
        return new ItemBuilder(Material.STAINED_GLASS_PANE).data(data).name("&8");
    }

    private void build(Player viewer) {
        Rank current = RankAPI.rankOf(viewer);
        List<Rank> ranks = RankAPI.getPlayerRanks();
        fillFrame();
        setItem(4, header(current));
        setClickHandler(4, event -> event.setCancelled(true));

        for (int i = 0; i < ranks.size() && i < PLAYER_SLOTS.length; i++) {
            Rank rank = ranks.get(i);
            boolean owned = current != null && current.id().equals(rank.id());
            boolean unlocked = current != null && (current.staff() || current.weight() >= rank.weight());
            int slot = PLAYER_SLOTS[i];
            setItem(slot, rankIcon(rank, i + 1, owned, unlocked));
            setClickHandler(slot, event -> event.setCancelled(true));
            paintAccent(slot, GLASS[Math.min(i, GLASS.length - 1)]);
        }

        setItem(49, new ItemBuilder(Material.BOOK)
                .name("&e&lHover a rank")
                .lore(
                        "&7Each icon lists that rank's perks.",
                        "&7Higher ranks keep every perk below them.",
                        "",
                        "&8Player ranks only."
                )
                .build());
        setClickHandler(49, event -> event.setCancelled(true));
    }

    private ItemStack header(Rank current) {
        String rankLine = current == null ? "&fMember" : current.coloredName();
        String group = "&aPlayer";
        if (current != null && current.staff()) {
            group = "&cStaff";
        } else if (current != null && current.cosmetic()) {
            group = "&5Cosmetic";
        }
        return new ItemBuilder(Material.NETHER_STAR)
                .name("&a&l" + Brand.getServerName() + " Ranks")
                .lore(
                        "&8&m----------------------",
                        "&7Your rank: " + rankLine,
                        "&7Group: " + group,
                        "&8&m----------------------",
                        "&7Hover a player rank to see",
                        "&7its perks, commands, and extras.",
                        "",
                        "&eHighest player rank: &5Elder"
                )
                .glow()
                .build();
    }

    private ItemStack rankIcon(Rank rank, int number, boolean owned, boolean unlocked) {
        ItemBuilder builder = new ItemBuilder(rank.material())
                .name(rank.color() + "&l" + rank.displayName().toUpperCase() + " &8#" + number)
                .lore(lore(rank, owned, unlocked));
        if (owned) {
            builder.glow();
        }
        return builder.build();
    }

    private List<String> lore(Rank rank, boolean owned, boolean unlocked) {
        List<String> lore = new ArrayList<>();
        lore.add("&8&m----------------------");
        lore.add(rank.color() + "&lPERKS");
        if (rank.perks().isEmpty()) {
            lore.add("&8▸ &7No extra perks.");
        } else {
            for (String perk : rank.perks()) {
                lore.add("&8▸ " + perk);
            }
        }
        if (!rank.commands().isEmpty()) {
            lore.add("");
            lore.add(rank.color() + "&lCOMMANDS");
            for (String command : rank.commands()) {
                lore.add("&8▸ " + command);
            }
        }
        lore.add("&8&m----------------------");
        if (rank.inherit() != null) {
            Rank parent = RankAPI.getRankData(rank.inherit());
            String parentName = parent == null ? rank.inherit() : parent.coloredName();
            lore.add("&fIncludes every perk from " + parentName + "&f.");
        } else {
            lore.add("&7The starting rank for every player.");
        }
        lore.add("");
        if (owned) {
            lore.add("&a✦ This is your current rank.");
        } else if (unlocked) {
            lore.add("&aUnlocked.");
        } else {
            lore.add("&eLocked. &7Keep climbing the ladder.");
        }
        return lore;
    }

    private void fillFrame() {
        ItemBuilder dark = pane((short) 15);
        ItemBuilder inner = pane((short) 7);
        for (int slot = 0; slot < 54; slot++) {
            int column = slot % 9;
            int row = slot / 9;
            boolean border = row == 0 || row == 5 || column == 0 || column == 8;
            setItem(slot, (border ? dark : inner).build());
            setClickHandler(slot, event -> event.setCancelled(true));
        }
    }

    private void paintAccent(int rankSlot, short color) {
        int below = rankSlot + 9;
        if (below > 8 && below < 45 && below != 49) {
            setItem(below, pane(color).build());
            setClickHandler(below, event -> event.setCancelled(true));
        }
    }
}
