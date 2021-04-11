package me.thatonerr.bedwars.managers;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.config.Config;
import me.thatonerr.bedwars.config.ArenaConfig;
import me.thatonerr.bedwars.config.MainConfig;
import me.thatonerr.bedwars.config.PlayerConfig;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private Main main;
    private List<Config> configs = new ArrayList<>();
    private MainConfig mainConfig;
    private ArenaConfig arenaConfig;
    private PlayerConfig playerConfig;

    public ConfigManager(Main main) {
        this.main = main;
        configs.add(mainConfig = new MainConfig(main));
        configs.add(arenaConfig = new ArenaConfig(main));
        configs.add(playerConfig = new PlayerConfig(main));
    }

    public void loadConfigs() {
        for (Config config : configs) {
            config.loadFile();
        }
    }

    public void saveConfigs() {
        for (Config config : configs) {
            config.saveFile();
        }
    }

    public MainConfig getMainConfig() {
        return mainConfig;
    }

    public ArenaConfig getArenaConfig() {
        return arenaConfig;
    }

    public PlayerConfig getPlayerConfig() {
        return playerConfig;
    }

}
