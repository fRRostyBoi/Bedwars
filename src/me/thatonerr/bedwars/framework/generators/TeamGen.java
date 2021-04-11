package me.thatonerr.bedwars.framework.generators;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TeamGen extends Generator {

    private Generator ironGen, goldGen;

    public TeamGen(Location genLoc) {
        super(null, 0, 0, 0, false, genLoc);
        ironGen = new IronGen(genLoc);
        goldGen = new GoldGen(genLoc);
    }

    @Override
    public void upgrade() {
        ironGen.upgrade();
        goldGen.upgrade();
        level++;
        switch (level) {
            case 3:
                maxTime = 320;
                maxAmount = 2;
                break;
            case 4:
                maxTime = 160;
                maxAmount = 4;
                break;
        }
        time = 30;
    }

    @Override
    public void tick() {
        ironGen.tick();
        goldGen.tick();
        if (level < 3) return;
        time--;
        if (time == 0) {
            spawn();
            time = maxTime;
        }
    }

    @Override
    public void reset() {
        super.reset();
        ironGen.reset();
        goldGen.reset();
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
        if (size < maxAmount) amount.add(genLoc.getWorld().dropItem(genLoc.clone().add(0, 0.5, 0), new ItemStack(Material.EMERALD)));
    }

}
