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
    private Player currentHead;
    private ItemStack creatorHead;
    private ItemStack opponentHead;

    public RollingCoinFlipMenu(CoinFlip coinFlip) {
        super(
                "rolling_coinflip",
                "Wager for " + Economy.format(coinFlip.getWager()),
                9
        );
        this.coinFlip = coinFlip;
        build();
    }

    private void build() {
        createHeads();
        CoinFlipSide side = coinFlip.getCoinFlipSide();
        CoinFlipSide opponentSide = side == CoinFlipSide.HEADS ? CoinFlipSide.TAILS : CoinFlipSide.HEADS;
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

        ItemStack headsItem = new ItemBuilder(Material.DIAMOND)
                .name(Brand.getPrimaryColor() + "Heads")
                .glow()
                .build();

        ItemStack tailsItem = new ItemBuilder(Material.EMERALD)
                .name(Brand.getPrimaryColor() + "Tails")
                .glow()
                .build();

        setItem(0, creatorItem);
        setItem(1, side == CoinFlipSide.HEADS ? headsItem : tailsItem);
        setItem(8, opponentItem);
        setItem(7, opponentSide == CoinFlipSide.HEADS ? headsItem : tailsItem);

        startCountdown();
    }

    private void createHeads() {
        if (this.creatorHead == null) {
            this.creatorHead = new ItemBuilder(Material.SKULL_ITEM)
                    .texture(this.coinFlip.getCreator().getSkin())
                    .name("&f" + this.coinFlip.getCreator().getDisguisedName())
                    .build();
        }
        if (this.opponentHead == null) {
            this.opponentHead = new ItemBuilder(Material.SKULL_ITEM)
                    .texture(this.coinFlip.getOpponent().getSkin())
                    .name("&f" + this.coinFlip.getOpponent().getDisguisedName())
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

                // This is needed to show updates to bypass Spigot's fastSync
                coinFlip.getCreator().updateInventory();
                coinFlip.getOpponent().updateInventory();

                SoundUtil.play(coinFlip.getCreator(), Sound.NOTE_PLING);
                SoundUtil.play(coinFlip.getOpponent(), Sound.NOTE_PLING);
                timeLeft -= 1;
            }
        }.runTaskTimer(CoinFlipPlugin.getInstance(), 0L, 20L);
    }

    private void startRoll() {
        this.currentHead = this.coinFlip.getCreator();
        setItem(4, this.creatorHead);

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

                swapHead();

                // This is needed to show updates to bypass Spigot's fastSync
                coinFlip.getCreator().updateInventory();
                coinFlip.getOpponent().updateInventory();

                SoundUtil.play(coinFlip.getCreator(), Sound.NOTE_PLING);
                SoundUtil.play(coinFlip.getOpponent(), Sound.NOTE_PLING);
                swapsLeft--;

                if (swapsLeft <= 0) {
                    showWinner();
                    // do payout later to allow winner to correct ^ if needed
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

    private void swapHead() {
        // Current head is creator, swap to opponent
        if (this.currentHead.getUniqueId().equals(this.coinFlip.getCreator().getUniqueId())) {
            this.currentHead = this.coinFlip.getOpponent();
            setItem(4, this.opponentHead);
            // Current head is opponent, swap to creator
        } else {
            this.currentHead = this.coinFlip.getCreator();
            setItem(4, this.creatorHead);
        }
    }

    private void showWinner() {
        // We need to check if the head currently there is the right head
        Player currentHead = this.currentHead;
        Player winner = this.coinFlip.getWinner();
        if (!(currentHead.getUniqueId().equals(winner.getUniqueId()))) {
            swapHead();
        }
    }
}
