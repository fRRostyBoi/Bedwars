package me.thatonerr.bedwars.config;

import me.thatonerr.bedwars.Main;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public abstract class Config extends YamlConfiguration {

    protected Main main;
    protected File file;
    protected String name;

    public Config(Main main, String name) {
        this.main = main;
        this.name = name;
        file = new File(main.getDataFolder(), name);
    }

    public Set<String> getSectionKeys(String path) {
        ConfigurationSection section = getConfigurationSection(path);
        if (section != null) return section.getKeys(false);
        return new HashSet<>();
    }

    private void checkFile() {
        if (file.exists()) return;
        file.getParentFile().mkdirs();
        main.saveResource(name, false);
    }

    public void loadFile() {
        checkFile();
        try {
            load(file);
        } catch (IOException | InvalidConfigurationException exception) {
            exception.printStackTrace();
        }
    }

    public void saveFile() {
        checkFile();
        try {
            save(file);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

}
