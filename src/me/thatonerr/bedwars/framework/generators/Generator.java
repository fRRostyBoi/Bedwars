package me.thatonerr.bedwars.framework.generators;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;

import java.util.ArrayList;
import java.util.List;

import static me.thatonerr.bedwars.Utils.color;

public abstract class Generator {

    protected Location genLoc;
    protected ArmorStand titleHolo, levelHolo, timeHolo;
    protected int time, maxTime, level = 1, maxLevel, maxAmount;
    protected List<Item> amount = new ArrayList<>();

    public Generator(String name, int maxTime, int maxLevel, int maxAmount, boolean showHolo, Location genLoc) {
        this.genLoc = genLoc;
        World world = genLoc.getWorld();
        this.time = maxTime;
        this.maxTime = maxTime;
        this.maxAmount = maxAmount;
        this.maxLevel = maxLevel;
        if (showHolo) {
            titleHolo = (ArmorStand) world.spawnEntity(genLoc.clone().add(0, 3, 0), EntityType.ARMOR_STAND);
            levelHolo = (ArmorStand) world.spawnEntity(genLoc.clone().add(0, 2.75, 0), EntityType.ARMOR_STAND);
            timeHolo = (ArmorStand) world.spawnEntity(genLoc.clone().add(0, 2.4, 0), EntityType.ARMOR_STAND);
            titleHolo.setGravity(false);
            levelHolo.setGravity(false);
            timeHolo.setGravity(false);
            titleHolo.setSmall(true);
            titleHolo.setMarker(true);
            titleHolo.setMarker(false);
            titleHolo.setCustomNameVisible(true);
            titleHolo.setVisible(false);
            titleHolo.setCustomName(color(name + " Generator"));
            levelHolo.setSmall(true);
            levelHolo.setMarker(true);
            levelHolo.setMarker(false);
            levelHolo.setCustomNameVisible(true);
            levelHolo.setVisible(false);
            levelHolo.setCustomName(color("&fTier I"));
            timeHolo.setSmall(true);
            timeHolo.setMarker(true);
            timeHolo.setMarker(false);
            timeHolo.setCustomNameVisible(true);
            timeHolo.setVisible(false);
            timeHolo.setCustomName(color("&fSpawning in &e" + (time / 20) + "s"));
        }
    }

    public void reset() {
        if (titleHolo != null) titleHolo.remove();
        if (levelHolo != null) levelHolo.remove();
        if (timeHolo != null) timeHolo.remove();
        for (Item item : amount) {
            item.remove();
        }
    }

    public void tick() {
        time--;
        if (time == 0) {
            spawn();
            time = maxTime;
        }
        if (timeHolo != null && time % 20 == 0) timeHolo.setCustomName(color("&fSpawning in &e" + (time / 20) + "s"));
    }

    public abstract void upgrade();
    public abstract void spawn();


}
