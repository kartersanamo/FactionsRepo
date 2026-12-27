package com.kartersanamo.coinflip;

import com.kartersanamo.core.menu.Menu;
import com.kartersanamo.core.util.*;
import com.kartersanamo.economy.Economy;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class RollingCoinFlipMenu extends Menu {
    private final CoinFlip coinFlip;
    private CoinFlipSide currentSide;
    private ItemStack headsItem;
    private ItemStack tailsItem;

    public RollingCoinFlipMenu(CoinFlip coinFlip) {
        super(
                "rolling_coinflip",
                "Wager for " + Economy.format(coinFlip.getWager()),
                9
        );
        this.coinFlip = coinFlip;
        build();
    }

    private static CoinFlipSide opposite(CoinFlipSide side) {
        return side == CoinFlipSide.HEADS ? CoinFlipSide.TAILS : CoinFlipSide.HEADS;
    }

    private void build() {
        createSideItems();
        CoinFlipSide side = coinFlip.getCoinFlipSide();
        CoinFlipSide opponentSide = opposite(side);
        Player creator = coinFlip.getCreator();
        Player opponent = coinFlip.getOpponent();

        ItemStack creatorItem = new ItemBuilder(Material.SKULL_ITEM)
                .texture(creator.getSkin())
                .name("&f" + creator.getDisguisedName())
                .lore("&f",
                        "&e&lWager Position",
                        " &7" + StringUtil.title(side.name()))
                .build();

        ItemStack opponentItem = new ItemBuilder(Material.SKULL_ITEM)
                .texture(opponent.getSkin())
                .name("&f" + opponent.getDisguisedName())
                .lore("&f",
                        "&e&lWager Position",
                        " &7" + StringUtil.title(opponentSide.name()))
                .build();

        setItem(0, creatorItem);
        setItem(1, itemFor(side));
        setItem(8, opponentItem);
        setItem(7, itemFor(opponentSide));

        startCountdown();
    }

    private void createSideItems() {
        if (this.headsItem == null) {
            this.headsItem = new ItemBuilder(Material.DIAMOND)
                    .name(Brand.getPrimaryColor() + "Heads")
                    .glow()
                    .build();
        }
        if (this.tailsItem == null) {
            this.tailsItem = new ItemBuilder(Material.EMERALD)
                    .name(Brand.getPrimaryColor() + "Tails")
                    .glow()
                    .build();
        }
    }

    private void startCountdown() {
        new BukkitRunnable() {
            int timeLeft = 5;

            @Override
            public void run() {
                if (timeLeft < 1) {
                    startRoll();
                    cancel();
                    return;
                }

                ItemStack countItem = new ItemBuilder(Material.STAINED_GLASS_PANE)
                        .data(DyeColor.LIME.getData())
                        .name("&a" + timeLeft)
                        .amount(timeLeft)
                        .build();

                setItem(4, countItem);
                refreshViewers();

                SoundUtil.play(coinFlip.getCreator(), Sound.NOTE_PLING);
                SoundUtil.play(coinFlip.getOpponent(), Sound.NOTE_PLING);
                timeLeft -= 1;
            }
        }.runTaskTimer(CoinFlipPlugin.getInstance(), 0L, 20L);
    }

    private void startRoll() {
        this.currentSide = CoinFlipSide.HEADS;
        setItem(4, this.headsItem);

        new BukkitRunnable() {
            int swapsLeft = RandomUtil.getRandInt(28, 36);
            int delayTicks = 2;
            int wait = 0;

            @Override
            public void run() {
                if (wait > 0) {
                    wait--;
                    return;
                }

                swapSide();
                refreshViewers();

                SoundUtil.play(coinFlip.getCreator(), Sound.NOTE_PLING);
                SoundUtil.play(coinFlip.getOpponent(), Sound.NOTE_PLING);
                swapsLeft--;

                if (swapsLeft <= 0) {
                    showWinner();
                    refreshViewers();
                    // do payout later to allow winner to correct if needed
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            coinFlip.doPayout();
                        }
                    }.runTaskLater(CoinFlipPlugin.getInstance(), 1L);
                    CoinFlipPlugin.getInstance().getCoinFlipManager().removeCoinFlip(coinFlip);
                    cancel();
                    return;
                }

                if (swapsLeft <= 8) {
                    delayTicks += 2;
                }
                wait = delayTicks;
            }
        }.runTaskTimer(CoinFlipPlugin.getInstance(), 1L, 1L);
    }

    private void swapSide() {
        this.currentSide = opposite(this.currentSide);
        setItem(4, itemFor(this.currentSide));
    }

    private void showWinner() {
        if (this.currentSide != winningSide()) {
            swapSide();
        }
    }

    private CoinFlipSide winningSide() {
        if (coinFlip.getWinner().getUniqueId().equals(coinFlip.getCreator().getUniqueId())) {
            return coinFlip.getCoinFlipSide();
        }
        return opposite(coinFlip.getCoinFlipSide());
    }

    private ItemStack itemFor(CoinFlipSide side) {
        return side == CoinFlipSide.HEADS ? this.headsItem : this.tailsItem;
    }

    private void refreshViewers() {
        coinFlip.getCreator().updateInventory();
        coinFlip.getOpponent().updateInventory();
    }
}
