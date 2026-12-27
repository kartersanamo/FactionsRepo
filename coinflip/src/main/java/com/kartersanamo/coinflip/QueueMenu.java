package com.kartersanamo.coinflip;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.core.util.StringUtil;
import com.kartersanamo.economy.Economy;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class QueueMenu extends Menu {
    private final CoinFlipManager coinFlipManager;

    public QueueMenu(CoinFlipManager coinFlipManager) {
        super(
                "coinflip_queue",
                "Coinflip Queue",
                Math.max(1, (coinFlipManager.getAll().size() + 8) / 9) * 9
        );
        this.coinFlipManager = coinFlipManager;
        build();
    }

    private void build() {
        int slot = 0;
        for (CoinFlip coinFlip : coinFlipManager.getAll()) {
            if (coinFlip.isAccepted()) {
                return;
            }
            Player creator = coinFlip.getCreator();
            ItemStack item = new ItemBuilder(Material.SKULL_ITEM)
                    .name("&f" + creator.getDisguisedName())
                    .lore("&f",
                            "&e&lWager Amount",
                            " &7" + Economy.format(coinFlip.getWager()),
                            "&7",
                            "&e&lChosen Coin Flip Side",
                            " &7" + StringUtil.title(coinFlip.getCoinFlipSide().name()),
                            "&8",
                            "&e&lWin/Loss Ratio", // TODO: Implement W/L Ratio
                            " &70.00 (&a0&7:&c0&f)",
                            "&9",
                            "&e&lWin/Loss Amount",
                            " &a0&7/&c0",
                            "&7",
                            "&7Click me to accept this coin flip wager.")
                    .texture(creator.getSkin())
                    .build();
            setItem(slot, item);
            setClickHandler(slot, event -> coinFlipManager.tryAccept(coinFlip, event.getWhoClicked()));
            slot++;
        }
    }
}
