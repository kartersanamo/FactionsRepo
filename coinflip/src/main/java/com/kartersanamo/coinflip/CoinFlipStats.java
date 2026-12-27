package com.kartersanamo.coinflip;

import java.util.Locale;

public record CoinFlipStats(int wins, int losses, int wonAmount, int lostAmount) {

    public static final CoinFlipStats EMPTY = new CoinFlipStats(0, 0, 0, 0);

    public double ratio() {
        if (losses == 0) {
            return wins;
        }
        return (double) wins / losses;
    }

    public String formattedRatio() {
        return String.format(Locale.US, "%.2f", ratio());
    }
}
