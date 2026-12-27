package com.kartersanamo.faction.menu;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ColorUtil;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import com.kartersanamo.faction.systems.ShieldService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ShieldMenu extends Menu {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39
    };

    private final FactionSystem factionSystem;

    public ShieldMenu(FactionSystem factionSystem) {
        super("faction_shield", ColorUtil.translate("&bFaction Shield"), 54);
        this.factionSystem = factionSystem;
    }

    public void openFor(Player player) {
        render(player);
        open(player);
    }

    private void render(Player player) {
        clear();
        ItemStack filler = new ItemBuilder(Material.STAINED_GLASS_PANE)
                .data((short) 15)
                .name("&8")
                .build();
        for (int slot = 0; slot < 54; slot++) {
            setItem(slot, filler);
        }

        ShieldService shields = factionSystem.getShields();
        Faction faction = factionSystem.getFaction(player.getUniqueId());
        setItem(4, new ItemBuilder(Material.WATCH)
                .name("&b&lShield Times")
                .lore(
                        "&7Pick a window for your faction shield.",
                        "&7Each option lasts &f" + shields.getDurationHours() + " hours&7.",
                        "&7Example: &f7am - 2pm",
                        "&7After setting, the shield waits &f" + shields.getDelayHours() + " hours",
                        "&7before it can activate for the first time.",
                        " ",
                        "&7Current: &f" + (faction == null ? "None" : shields.factionWindowLabel(faction)),
                        "&7Status: " + (faction == null ? "&cOff" : shields.statusLabel(faction))
                )
                .build());

        for (int hour = 0; hour < 24; hour++) {
            int slot = SLOTS[hour];
            boolean selected = faction != null && faction.getShieldStartHour() == hour;
            String window = shields.windowLabel(hour);
            ItemBuilder builder = new ItemBuilder(Material.WATCH)
                    .name((selected ? "&a" : "&e") + window)
                    .lore(
                            "&7Activation: &f" + ShieldService.formatHour(hour),
                            "&7Deactivation: &f" + ShieldService.formatHour(hour + shields.getDurationHours()),
                            " ",
                            selected ? "&aCurrently selected" : "&eClick to set this shield time."
                    );
            if (selected) {
                builder.glow();
            }
            setItem(slot, builder.build());
            int chosenHour = hour;
            setClickHandler(slot, event -> {
                if (!(event.getWhoClicked() instanceof Player clicker)) {
                    return;
                }
                FactionResult result = factionSystem.setShieldTime(clicker, String.valueOf(chosenHour));
                switch (result) {
                    case SUCCESS -> {
                        Faction updated = factionSystem.getFaction(clicker.getUniqueId());
                        factionSystem.getMessages().send(clicker, "shield.set",
                                "window", shields.windowLabel(chosenHour),
                                "delay", shields.getDelayHours(),
                                "remaining", shields.delayRemaining(updated));
                        if (updated != null && updated.getBaseClaimKey() == null) {
                            factionSystem.getMessages().send(clicker, "shield.need-base");
                        }
                        openFor(clicker);
                    }
                    case NOT_IN_FACTION -> factionSystem.getMessages().send(clicker, "general.not-in-faction");
                    case NO_PERMISSION -> factionSystem.getMessages().send(clicker, "general.no-permission");
                    default -> factionSystem.getMessages().send(clicker, "shield.invalid-time");
                }
            });
        }
    }
}
