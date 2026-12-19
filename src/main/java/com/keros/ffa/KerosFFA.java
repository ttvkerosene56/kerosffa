package com.keros.ffa;

import com.keros.ffa.premium.CrateCommand;
import com.keros.ffa.premium.CrateManager;
import com.keros.ffa.premium.DailyCommand;
import com.keros.ffa.premium.DailyManager;
import com.keros.ffa.premium.KitCommand;
import com.keros.ffa.premium.KitManager;
import com.keros.ffa.premium.PlayerData;
import com.keros.ffa.premium.PremiumConfig;
import com.keros.ffa.premium.PremiumListener;
import com.keros.ffa.premium.RankCommand;
import com.keros.ffa.premium.RankManager;
import java.util.Objects;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

public final class KerosFFA extends JavaPlugin {
    private FfaManager ffaManager;
    private PremiumConfig premiumConfig;
    private PlayerData playerData;
    private RankManager rankManager;
    private KitManager kitManager;
    private CrateManager crateManager;
    private DailyManager dailyManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        premiumConfig = new PremiumConfig(this);
        premiumConfig.reload();
        playerData = new PlayerData(this);
        rankManager = new RankManager(premiumConfig, playerData);
        rankManager.reload();
        kitManager = new KitManager(this, premiumConfig, playerData, rankManager);
        kitManager.reload();
        crateManager = new CrateManager(this, premiumConfig, playerData, kitManager);
        crateManager.reload();
        dailyManager = new DailyManager(this, premiumConfig, playerData, rankManager, crateManager);
        dailyManager.reload();

        ffaManager = new FfaManager(this);
        ffaManager.setKitManager(kitManager);
        ffaManager.reloadSettings();

        Objects.requireNonNull(getCommand("ffa"), "FFA command is missing from plugin.yml")
                .setExecutor(new FfaCommand(this, ffaManager));
        Objects.requireNonNull(getCommand("lobby"), "Lobby command is missing from plugin.yml")
                .setExecutor(new LobbyCommand(ffaManager));
        register("kit", new KitCommand(premiumConfig, kitManager));
        register("rank", new RankCommand(premiumConfig, rankManager));
        register("crate", new CrateCommand(premiumConfig, crateManager));
        register("daily", new DailyCommand(premiumConfig, dailyManager));

        getServer().getPluginManager().registerEvents(new FfaListener(ffaManager), this);
        getServer().getPluginManager().registerEvents(new PremiumListener(kitManager, crateManager, dailyManager), this);

        // Once a minute, hand out daily rank rewards to online players who are due (if auto-claim is on).
        getServer().getScheduler().runTaskTimer(this, dailyManager::tick, 1200L, 1200L);

        getLogger().info("Kero's FFA enabled for " + ffaManager.serverName());
    }

    @Override
    public void onDisable() {
        if (ffaManager != null) {
            ffaManager.restoreAll();
        }
    }

    /** Reloads premium.yml (ranks, kits, crates, messages) and data.yml. */
    public void reloadPremium() {
        premiumConfig.reload();
        playerData.load();
        rankManager.reload();
        kitManager.reload();
        crateManager.reload();
        dailyManager.reload();
    }

    public FfaManager getFfaManager() {
        return ffaManager;
    }

    private void register(String name, TabExecutor executor) {
        PluginCommand command = Objects.requireNonNull(getCommand(name), name + " command is missing from plugin.yml");
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
