package me.thatonerr.bedwars;

import me.thatonerr.bedwars.commands.*;
import me.thatonerr.bedwars.listeners.*;
import me.thatonerr.bedwars.managers.ConfigManager;
import me.thatonerr.bedwars.managers.CosmeticManager;
import me.thatonerr.bedwars.managers.GameManager;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.shop.GameShop;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.logging.Logger;

public class Main extends JavaPlugin {

    private static Logger logger;

    private ConfigManager configManager = new ConfigManager(this);
    private ProfileManager profileManager = new ProfileManager(this);
    private GameManager gameManager = new GameManager(this);
    private CosmeticManager cosmeticManager = new CosmeticManager();

    @Override
    public void onEnable() {
        logger = getLogger();

        GameShop.init();

        configManager.loadConfigs();
        profileManager.loadProfiles();
        gameManager.loadArenas();
        gameManager.doStatusTask();

        new ShopCmd(this);
        new CosmeticsCmd(this);
        new LeaveCmd(this);
        new ArenaCmd(this);
        new TravelCmd(this);
        new BedwarsCmd(this);
        new RejoinCmd(this);
        new RichCmd(this);

        PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new JoinQuitListener(this), this);
        pluginManager.registerEvents(new InventoryListener(this), this);
        pluginManager.registerEvents(new ClickListener(this), this);
        pluginManager.registerEvents(new BlockListener(this), this);
        pluginManager.registerEvents(new DamageListener(this), this);
    }

    @Override
    public void onDisable() {
        configManager.getMainConfig().saveWorlds();
        profileManager.saveProfiles();
        configManager.saveConfigs();
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ProfileManager getProfileManager() {
        return profileManager;
    }

    public CosmeticManager getCosmeticManager() {
        return cosmeticManager;
    }

    public static Logger getPluginLogger() {
        return logger;
    }

}
