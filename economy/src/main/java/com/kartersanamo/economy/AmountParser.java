package com.kartersanamo.economy;

public final class AmountParser {

    private AmountParser() {
    }

    public static long parse(String amountStr) {
        return parse(amountStr, false);
    }

    public static long parseAllowZero(String amountStr) {
        return parse(amountStr, true);
    }

    private static long parse(String amountStr, boolean allowZero) {
        if (amountStr == null || amountStr.isBlank()) {
            return -1L;
        }

        String input = amountStr.trim().toLowerCase().replace(",", "");
        double multiplier = 1D;
        if (input.endsWith("k")) {
            multiplier = 1_000D;
            input = input.substring(0, input.length() - 1);
        } else if (input.endsWith("m")) {
            multiplier = 1_000_000D;
            input = input.substring(0, input.length() - 1);
        }

        if (!input.matches("\\d+(\\.\\d+)?")) {
            return -1L;
        }

        try {
            double parsed = Double.parseDouble(input) * multiplier;
            long amount = Math.round(parsed);
            if (amount < 0L || (!allowZero && amount == 0L)) {
                return -1L;
            }
            return amount;
        } catch (NumberFormatException exception) {
            return -1L;
        }
    }
}
