package me.thatonerr.bedwars.framework.generators;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class IronGen extends Generator {

    public IronGen(Location genLoc) {
        super(null, 30, 5, 48, false, genLoc);
    }

    @Override
    public void upgrade() {
        level++;
        switch (level) {
            case 1:
                maxTime = 22;
                break;
            case 2:
                maxTime = 15;
                maxAmount = 64;
                break;
            case 3:
                maxTime = 15;
                maxAmount = 80;
                break;
            case 4:
                maxTime = 10;
                maxAmount = 96;
                break;
        }
        time = 30;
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
        if (size < maxAmount) amount.add(genLoc.getWorld().dropItem(genLoc.clone().add(0, 0.5, 0), new ItemStack(Material.IRON_INGOT)));
    }

}
