package com.keros.ffa;

import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;

public final class KerosFFA extends JavaPlugin {
    private FfaManager ffaManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ffaManager = new FfaManager(this);
        ffaManager.reloadSettings();

        Objects.requireNonNull(getCommand("ffa"), "FFA command is missing from plugin.yml")
                .setExecutor(new FfaCommand(this, ffaManager));
        Objects.requireNonNull(getCommand("lobby"), "Lobby command is missing from plugin.yml")
                .setExecutor(new LobbyCommand(ffaManager));
        getServer().getPluginManager().registerEvents(new FfaListener(ffaManager), this);

        getLogger().info("Kero's FFA enabled for " + ffaManager.serverName());
    }

    @Override
    public void onDisable() {
        if (ffaManager != null) {
            ffaManager.restoreAll();
        }
    }

    public FfaManager getFfaManager() {
        return ffaManager;
    }
}
