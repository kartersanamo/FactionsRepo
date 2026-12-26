package com.kartersanamo.core.util;

import org.bukkit.ChatColor;

public final class MessageUtil {

    private MessageUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static String prefix(String message, Object... args) {
        return Brand.getSecondaryColor() + "" + ChatColor.BOLD + "[!] "
                + Brand.getPrimaryColor() + String.format(ColorUtil.translate(message), args);
    }

    public static String error(String message, Object... args) {
        return Brand.getErrorColor() + "" + ChatColor.BOLD + "[!] "
                + Brand.getErrorColor() + String.format(ColorUtil.translate(message), args);
    }
}
