package com.imxiaoanag.clienttranslationrestorer;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

final class DefaultMessageMatcher {
    private static final String JOIN_SUFFIX = " joined the game";
    private static final String RENAMED_JOIN_MIDDLE = " joined the game (formerly known as ";
    private static final String QUIT_SUFFIX = " left the game";

    private DefaultMessageMatcher() {
    }

    static boolean isDefaultJoin(Player player, String message) {
        return matches(player, message, JOIN_SUFFIX);
    }

    static boolean isDefaultQuit(Player player, String message) {
        return matches(player, message, QUIT_SUFFIX);
    }

    static String defaultRenamedJoinPreviousName(Player player, String message) {
        if (message == null || !message.endsWith(")")) {
            return null;
        }

        String previousName = previousName(message, ChatColor.YELLOW + player.getDisplayName());
        if (previousName == null) {
            previousName = previousName(message, ChatColor.YELLOW + player.getName());
        }
        return previousName != null && previousName.matches("[A-Za-z0-9_]{1,16}") ? previousName : null;
    }

    private static boolean matches(Player player, String message, String suffix) {
        if (message == null) {
            return false;
        }

        String displayName = player.getDisplayName();
        return message.equals(ChatColor.YELLOW + displayName + suffix)
                || message.equals(ChatColor.YELLOW + player.getName() + suffix);
    }

    private static String previousName(String message, String prefix) {
        String expectedPrefix = prefix + RENAMED_JOIN_MIDDLE;
        if (!message.startsWith(expectedPrefix)) {
            return null;
        }
        return message.substring(expectedPrefix.length(), message.length() - 1);
    }
}
