package com.keros.ffa;

import com.keros.ffa.altar.BossBarUpdater;
import com.keros.ffa.altar.arc1.Bone.BoneStun;
import com.keros.ffa.altar.arc1.Bone.SkeletalDash;
import com.keros.ffa.altar.arc1.blood.effects;
import com.keros.ffa.altar.arc1.blood.track;
import com.keros.ffa.altar.arc1.blood.upgrad;
import com.keros.ffa.altar.arc1.frost.Frost;
import com.keros.ffa.altar.arc1.frost.throwdatmf;
import com.keros.ffa.altar.arc1.illusion.abilitydaenderman;
import com.keros.ffa.altar.arc1.illusion.disguise;
import com.keros.ffa.altar.arc1.illusion.killmobandrelog;
import com.keros.ffa.altar.arc1.illusion.workwithlifesteal;
import com.keros.ffa.altar.arc1.vulcan.vulcan1;
import com.keros.ffa.altar.arc1.vulcan.vulcan2;
import com.keros.ffa.altar.arc2.hype.actuallydoessomething;
import com.keros.ffa.altar.arc2.hype.fuckyou;
import com.keros.ffa.altar.arc2.hype.holylacefromsilksong;
import com.keros.ffa.altar.arc2.hype.isthisareference;
import com.keros.ffa.altar.arc2.nightpiercer.batgobrrr;
import com.keros.ffa.altar.arc2.nightpiercer.biteme;
import com.keros.ffa.altar.arc2.slots.rclickdaslotmachine;
import com.keros.ffa.altar.arc3.copperpick.CopperPickaxe;
import com.keros.ffa.altar.arc3.windweaver.Fabricator;
import com.keros.ffa.altar.arc3.windweaver.WindWeaver;
import com.keros.ffa.altar.arc4.pure.PureBlade;
import com.keros.ffa.altar.fuckyou2;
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
import org.bukkit.plugin.PluginManager;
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

        registerAltarAbilities();

        getLogger().info("Kero's FFA enabled for " + ffaManager.serverName());
    }

    @Override
    public void onDisable() {
        if (ffaManager != null) {
            ffaManager.restoreAll();
        }
    }

    /** Registers the bundled Altar item ability listeners and timers. */
    private void registerAltarAbilities() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new upgrad(this), this);
        pm.registerEvents(new vulcan1(this), this);
        pm.registerEvents(new vulcan2(this), this);
        pm.registerEvents(new Frost(this), this);
        pm.registerEvents(new throwdatmf(this), this);
        pm.registerEvents(new Fabricator(), this);
        pm.registerEvents(new WindWeaver(this), this);
        pm.registerEvents(new fuckyou2(), this);
        pm.registerEvents(new CopperPickaxe(), this);
        pm.registerEvents(new SkeletalDash(this), this);
        pm.registerEvents(new BoneStun(this), this);
        pm.registerEvents(new rclickdaslotmachine(this), this);
        pm.registerEvents(new fuckyou(this), this);
        pm.registerEvents(new actuallydoessomething(this), this);
        pm.registerEvents(new holylacefromsilksong(this), this);
        pm.registerEvents(new isthisareference(), this);
        pm.registerEvents(new batgobrrr(this), this);
        pm.registerEvents(new PureBlade(this), this);
        pm.registerEvents(new biteme(this), this);

        boolean disguises = pm.getPlugin("LibsDisguises") != null;
        if (disguises) {
            pm.registerEvents(new killmobandrelog(this), this);
            pm.registerEvents(new disguise(this), this);
            pm.registerEvents(new abilitydaenderman(this), this);
        } else {
            getLogger().warning("LibsDisguises not found - Wand of Illusion abilities are disabled.");
        }

        new BossBarUpdater().runTaskTimer(this, 0L, 10L);
        new effects(this).start();
        new track(this).start();
        if (disguises) {
            new workwithlifesteal(this).start();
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
