package com.kartersanamo.core.util;

import org.bukkit.ChatColor;

public final class MessageUtil {

    private MessageUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static String prefix(String message) {
        return ServerBrandingUtil.getSecondaryColor() + "" + ChatColor.BOLD + "[!] " + ServerBrandingUtil.getPrimaryColor() + message;
    }
}
