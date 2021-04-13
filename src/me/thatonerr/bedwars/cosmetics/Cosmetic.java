package me.thatonerr.bedwars.cosmetics;

import me.thatonerr.bedwars.cosmetics.projectile.ProjectileTrail;
import me.thatonerr.bedwars.profile.Cosmetics;
import me.thatonerr.bedwars.profile.Profile;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.fakeEnchant;
import static me.thatonerr.bedwars.Utils.makeGUIItem;

public abstract class Cosmetic {

    private String name;
    private String type;
    private Material iconType;
    private int cost;

    public Cosmetic(String name, String type, Material iconType, int cost) {
        this.name = name;
        this.type = type;
        this.iconType = iconType;
        this.cost = cost;
    }

    public ItemStack getIcon(Profile profile) {
        Cosmetics cosmetics = profile.getCosmetics();
        ProjectileTrail trail = cosmetics.getCurProjTrail();
        if (trail == this) {
            return fakeEnchant(makeGUIItem(iconType, 1, name, type, "&7", "&aSELECTED"));
        } else if (cosmetics.getUnlocked().contains(this)) {
            return makeGUIItem(iconType, 1, name, type, "&7", "&e>> Click to select <<");
        } else if (profile.getStat().getCoins() >= cost) {
            return makeGUIItem(iconType, 1, name, type, "&7", "&fCost: &6" + cost + " &fcoins", "&7", "&e>> Click to purchase this cosmetic <<");
        } else {
            return makeGUIItem(iconType, 1, name, type, "&7", "&fCost: &6" + cost + " &fcoins", "&7", "&cYou cannot afford this cosmetic");
        }
    }

    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

}
