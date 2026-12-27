package com.kartersanamo.coinflip;

public record CoinFlipMatch(
        long id,
        String creatorUuid,
        String creatorName,
        String opponentUuid,
        String opponentName,
        int wager,
        String creatorSide,
        String winnerUuid,
        Object playedAt
) {

    public boolean involves(String uuid) {
        return uuid != null && (uuid.equals(creatorUuid) || uuid.equals(opponentUuid));
    }

    public boolean wonBy(String uuid) {
        return uuid != null && uuid.equals(winnerUuid);
    }

    public String winnerName() {
        return winnerUuid != null && winnerUuid.equals(creatorUuid) ? creatorName : opponentName;
    }

    public String loserName() {
        return winnerUuid != null && winnerUuid.equals(creatorUuid) ? opponentName : creatorName;
    }

    public String opponentNameFor(String uuid) {
        if (uuid != null && uuid.equals(creatorUuid)) {
            return opponentName;
        }
        return creatorName;
    }
}
