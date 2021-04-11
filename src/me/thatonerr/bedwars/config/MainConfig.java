package me.thatonerr.bedwars.config;

import me.thatonerr.bedwars.Main;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import java.util.ArrayList;
import java.util.List;

public class MainConfig extends Config {

    private List<String> worlds = new ArrayList<>();

    public MainConfig(Main main) {
        super(main, "config.yml");
    }

    @Override
    public void loadFile() {
        super.loadFile();
        loadWorlds();
    }

    public void loadWorlds() {
        worlds.addAll(getStringList("worlds"));
        for (String name : worlds) {
            World world = Bukkit.createWorld(new WorldCreator(name));
            world.setGameRuleValue("doDaylightCycle", "false");
            world.setGameRuleValue("doFireTick", "false");
            world.setGameRuleValue("doMobSpawning", "false");
            world.setGameRuleValue("randomTickSpeed", "0");
        }
    }

    public void saveWorlds() {
        set("worlds", worlds);
    }

    public List<String> getWorlds() {
        return worlds;
    }

}
