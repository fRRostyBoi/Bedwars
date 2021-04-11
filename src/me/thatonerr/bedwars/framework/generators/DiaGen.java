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

public class DiaGen extends Generator{

    public DiaGen(Location genLoc) {
        super("&bDiamond", 45 * 20, 2, 4, true, genLoc);
    }

    @Override
    public void upgrade() {
        level++;
        switch (level) {
            case 1:
                maxTime = 30 * 20;
                maxAmount = 6;
                break;
            case 2:
                maxTime = 15 * 20;
                maxAmount = 8;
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
            Item item = genLoc.getWorld().dropItem(genLoc.clone().add(0, 2, 0), new ItemStack(Material.DIAMOND));
            item.setVelocity(new Vector(0, 0, 0));
            amount.add(item);
        }
    }

}
