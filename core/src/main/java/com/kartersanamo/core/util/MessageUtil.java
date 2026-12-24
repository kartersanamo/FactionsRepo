package com.kartersanamo.core.util;

import org.bukkit.ChatColor;

public final class MessageUtil {

    private MessageUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static String prefix(String message, Object... args) {
        return ServerBrandingUtil.getSecondaryColor() + "" + ChatColor.BOLD + "[!] "
                + ServerBrandingUtil.getPrimaryColor() + String.format(message, args);
    }

    public static String error(String message, Object... args) {
        return ServerBrandingUtil.getErrorColor() + "" + ChatColor.BOLD + "[!] "
                + ServerBrandingUtil.getErrorColor() + String.format(message, args);
    }
}
