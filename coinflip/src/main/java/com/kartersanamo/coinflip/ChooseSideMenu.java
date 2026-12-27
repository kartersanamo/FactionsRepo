package com.kartersanamo.coinflip;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.Brand;
import com.kartersanamo.core.util.ItemBuilder;
import com.kartersanamo.core.util.SoundUtil;
import com.kartersanamo.economy.Economy;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ChooseSideMenu extends Menu {
    private final CoinFlipManager coinFlipManager;
    private final Player creator;
    private final int wager;

    public ChooseSideMenu(CoinFlipManager coinFlipManager, Player creator, int wager) {
        super(
                "coinflip_choose_side",
                "Choose a Coin Flip Side",
                9
        );
        this.coinFlipManager = coinFlipManager;
        this.creator = creator;
        this.wager = wager;
        build();
    }

    private void build() {
        ItemStack heads = new ItemBuilder(Material.DIAMOND)
                .name(Brand.getPrimaryColor() + "Heads")
                .lore("&7Click here to choose heads as your option",
                        "&7in the coinflip!")
                .glow()
                .build();
        ItemStack tails = new ItemBuilder(Material.EMERALD)
                .name(Brand.getPrimaryColor() + "Tails")
                .lore("&7Click here to choose tails as your option",
                        "&7in the coinflip!")
                .glow()
                .build();
        setItem(3, heads);
        setItem(5, tails);
        setClickHandler(3, _ -> {
            coinFlipManager.createNewCoinFlip(creator, wager, CoinFlipSide.HEADS);
            creator.closeInventory();
            creator.sendMessage(CoinFlipPlugin.prefix("You have successfully created a coinflip of &a%s&7 with the side of &aHeads&7.", Economy.format(wager)));
            SoundUtil.play(creator, Sound.NOTE_PLING);
        });
        setClickHandler(5, _ -> {
            coinFlipManager.createNewCoinFlip(creator, wager, CoinFlipSide.TAILS);
            creator.closeInventory();
            creator.sendMessage(CoinFlipPlugin.prefix("You have successfully created a coinflip of &a%s&7 with the side of &aTails&7.", Economy.format(wager)));
            SoundUtil.play(creator, Sound.NOTE_PLING);
        });
    }
}
