package com.kartersanamo.coinflip;

import com.kartersanamo.economy.Economy;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Getter
@Setter
public class CoinFlip {
    private final Player creator;
    private final int wager;
    private final CoinFlipSide coinFlipSide;
    private Player opponent;
    private CoinFlipStatus coinFlipStatus;

    public CoinFlip(Player creator, int wager, CoinFlipSide coinFlipSide) {
        this.creator = creator;
        this.wager = wager;
        this.coinFlipSide = coinFlipSide;

        Economy.remove(creator, wager);
    }

    public boolean hasAccepted() {
        return opponent != null;
    }

    public void accept(Player opponent) {
        this.opponent = opponent;
        creator.sendMessage(CoinFlipPlugin.prefix("&f%s &7has accepted your coinflip of &a%s&7.", opponent.getDisguisedName(), Economy.format(this.wager)));
        // start rolling
        // choose winner
        // give money
        // announce
    }
}
