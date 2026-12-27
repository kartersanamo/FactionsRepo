package com.kartersanamo.rank.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.rank.Rank;
import com.kartersanamo.rank.RankAPI;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class RanksMenu extends Menu {

    private static final int[] PLAYER_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25
    };
    private static final int[] STAFF_SLOTS = {
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    public RanksMenu(Player viewer) {
        super("ranks_menu", "Ranks", 54);
        build(viewer);
    }

    private void build(Player viewer) {
        Rank current = RankAPI.rankOf(viewer);
        fillBorder();
        placeRanks(viewer, RankAPI.getRanks().stream().filter(Rank::playerRank).toList(), PLAYER_SLOTS, current);
        placeRanks(viewer, RankAPI.getRanks().stream().filter(Rank::staff).toList(), STAFF_SLOTS, current);
        setItem(4, new ItemBuilder(Material.NETHER_STAR)
                .name("&a&lServer Ranks")
                .lore(
                        "&7Your rank: " + (current == null ? "&fMember" : current.coloredName()),
                        "&7Player ranks inherit upward.",
                        "&7Staff ranks sit above Elder."
                )
                .build());
    }

    private void placeRanks(Player viewer, List<Rank> ranks, int[] slots, Rank current) {
        for (int i = 0; i < ranks.size() && i < slots.length; i++) {
            Rank rank = ranks.get(i);
            boolean owned = current != null && current.id().equals(rank.id());
            ItemBuilder builder = new ItemBuilder(rank.material())
                    .name(rank.coloredName())
                    .lore(lore(rank, owned));
            if (owned) {
                builder.glow();
            }
            setItem(slots[i], builder.build());
            setClickHandler(slots[i], event -> event.setCancelled(true));
        }
    }

    private List<String> lore(Rank rank, boolean owned) {
        List<String> lore = new ArrayList<>();
        lore.add("&7ID: &f" + rank.id());
        lore.add("&7Weight: &f" + rank.weight());
        lore.add("&7Inherits: &f" + (rank.inherit() == null ? "none" : rank.inherit()));
        lore.add("&7Group: &f" + rank.group());
        lore.add("");
        lore.add(owned ? "&aThis is your current rank." : "&8Preview only.");
        return lore;
    }

    private void fillBorder() {
        ItemBuilder pane = new ItemBuilder(Material.STAINED_GLASS_PANE).data((short) 15).name("&8");
        for (int slot = 0; slot < 54; slot++) {
            int column = slot % 9;
            int row = slot / 9;
            if (row == 0 || row == 5 || column == 0 || column == 8) {
                setItem(slot, pane.build());
                setClickHandler(slot, event -> event.setCancelled(true));
            }
        }
    }
}
