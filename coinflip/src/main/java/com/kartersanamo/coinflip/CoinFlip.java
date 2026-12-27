package com.kartersanamo.coinflip;

import com.kartersanamo.core.util.RandomUtil;
import com.kartersanamo.core.util.SoundUtil;
import com.kartersanamo.economy.Economy;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

@Getter
@Setter
public class CoinFlip {
    private final Player creator;
    private final int wager;
    private final CoinFlipSide coinFlipSide;
    private Player opponent;
    private CoinFlipStatus coinFlipStatus;
    private Player winner;

    public CoinFlip(Player creator, int wager, CoinFlipSide coinFlipSide) {
        this.creator = creator;
        this.wager = wager;
        this.coinFlipSide = coinFlipSide;

        Economy.remove(creator, wager, "coinflip wager");
    }

    // once we get here, the opponent has passed all checks (handled by manager)
    public void accept(Player opponent) {
        this.opponent = opponent;
        Economy.remove(opponent, this.wager, "coinflip wager");
        creator.sendMessage(CoinFlipPlugin.prefix("&f%s &7has accepted your coinflip of &a%s&7.", opponent.getDisguisedName(), Economy.format(this.wager)));
        RollingCoinFlipMenu menu = new RollingCoinFlipMenu(this);
        menu.open(creator);
        menu.open(opponent);
        chooseWinner(); // this just chooses the winner beforehand, does nothing
    }

    private void chooseWinner() {
        this.winner = (Player) RandomUtil.chooseRandom(this.creator, this.opponent);
    }

    public void doPayout() {
        int winnings = this.wager * 2;
        Economy.add(this.winner, winnings, "coinflip win");
        if (this.winner.getUniqueId().equals(this.creator.getUniqueId())) {
            this.creator.sendMessage(CoinFlipPlugin.prefix("Congratulations you beat &f%s&7 in a coin flip for a total of &a%s&7!", this.opponent.getDisguisedName(), Economy.format(winnings)));
            SoundUtil.play(this.creator, Sound.LEVEL_UP);
            this.opponent.sendMessage(CoinFlipPlugin.prefix("Sorry you have lost the coin flip against &f%s&7 for a total of &c%s&7.", this.creator.getDisguisedName(), Economy.format(winnings)));
            SoundUtil.play(this.opponent, Sound.VILLAGER_NO);
        } else {
            this.opponent.sendMessage(CoinFlipPlugin.prefix("Congratulations you beat &f%s&7 in a coin flip for a total of &a%s&7!", this.creator.getDisguisedName(), Economy.format(winnings)));
            SoundUtil.play(this.opponent, Sound.LEVEL_UP);
            this.creator.sendMessage(CoinFlipPlugin.prefix("Sorry you have lost the coin flip against &f%s&7. for a total of &c%s&7.", this.opponent.getDisguisedName(), Economy.format(winnings)));
            SoundUtil.play(this.creator, Sound.VILLAGER_NO);
        }
        CoinFlipPlugin.getInstance().getStatsStore().record(this);
    }

    public boolean isAccepted() {
        return this.opponent != null;
    }
}
