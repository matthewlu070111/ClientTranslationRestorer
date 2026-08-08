package com.imxiaoanag.clienttranslationrestorer;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class ClientTranslationRestorerPlugin extends JavaPlugin implements Listener {
    private NmsTranslationBroadcaster broadcaster;
    private boolean joinEnabled;
    private boolean quitEnabled;
    private boolean debug;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        String root = "restore-client-localization.";
        if (!getConfig().getBoolean(root + "enabled", true)) {
            getLogger().info("Client translation restoration is disabled in config.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        joinEnabled = getConfig().getBoolean(root + "join", true);
        quitEnabled = getConfig().getBoolean(root + "quit", true);
        debug = getConfig().getBoolean(root + "debug", false);

        try {
            broadcaster = new NmsTranslationBroadcaster();
        } catch (ReflectiveOperationException exception) {
            getLogger().log(Level.SEVERE,
                    "This build requires CraftBukkit/Paper v1_8_R3; no messages were changed.", exception);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Restoring client localization for join=" + joinEnabled + ", quit=" + quitEnabled + '.');
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        String message = event.getJoinMessage();
        if (!joinEnabled) {
            return;
        }

        if (DefaultMessageMatcher.isDefaultJoin(event.getPlayer(), message)) {
            if (broadcast("multiplayer.player.joined", event.getPlayer(), "JOIN")) {
                event.setJoinMessage(null);
            }
            return;
        }

        String previousName = DefaultMessageMatcher.defaultRenamedJoinPreviousName(event.getPlayer(), message);
        if (previousName != null) {
            if (broadcast("multiplayer.player.joined.renamed", event.getPlayer(), "JOIN_RENAMED", previousName)) {
                event.setJoinMessage(null);
            }
            return;
        }

        debug("JOIN", event.getPlayer().getName(), message == null ? "suppressed" : "custom-preserved");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        String message = event.getQuitMessage();
        if (!quitEnabled || !DefaultMessageMatcher.isDefaultQuit(event.getPlayer(), message)) {
            debug("QUIT", event.getPlayer().getName(), message == null ? "suppressed" : "custom-preserved");
            return;
        }

        if (broadcast("multiplayer.player.left", event.getPlayer(), "QUIT")) {
            event.setQuitMessage(null);
        }
    }

    private boolean broadcast(String key, org.bukkit.entity.Player player, String type, String... additionalArguments) {
        try {
            broadcaster.broadcast(key, player, additionalArguments);
            debug(type, player.getName(), "translated key=" + key);
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            getLogger().log(Level.SEVERE,
                    "Could not send " + key + "; preserving Bukkit's original message.", exception);
            return false;
        }
    }

    private void debug(String type, String player, String action) {
        if (debug) {
            getLogger().info("[LocalizationAudit] " + type + " player=" + player + " action=" + action);
        }
    }
}
