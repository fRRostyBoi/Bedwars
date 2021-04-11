package me.thatonerr.bedwars.framework.generators;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

import static me.thatonerr.bedwars.Utils.color;
import static me.thatonerr.bedwars.Utils.numToRom;

public class EmGen extends Generator {

    public EmGen(Location genLoc) {
        super("&aEmerald", 60 * 20, 2, 4, true, genLoc);
    }

    @Override
    public void upgrade() {
        level++;
        switch (level) {
            case 1:
                maxTime = 45 * 20;
                break;
            case 2:
                maxTime = 30 * 20;
                break;
        }
        time = 30;
        levelHolo.setCustomName(color("&fTier &e" + numToRom(level)));
    }

    @Override
    public void spawn() {
        List<Item> removal = new ArrayList<>();
        for (Item item : amount) {
            if (item.isDead() || !item.isValid()) removal.add(item);
        }
        amount.removeAll(removal);
        int size = 0;
        for (Item item : amount) {
            size += item.getItemStack().getAmount();
        }
        if (size < maxAmount) {
            Item item = genLoc.getWorld().dropItem(genLoc.clone().add(0, 2, 0), new ItemStack(Material.EMERALD));
            item.setVelocity(new Vector(0, 0, 0));
            amount.add(item);
        }
    }

}
