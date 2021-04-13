package me.thatonerr.bedwars.cosmetics.projectile;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.cosmetics.Cosmetic;
import org.bukkit.Material;
import org.bukkit.entity.Projectile;

public abstract class ProjectileTrail extends Cosmetic {

    public ProjectileTrail(String name, Material iconType, int cost) {
        super(name, "&9Projectile Trail", iconType, cost);
    }

    public abstract void doTrailTask(Main main, Projectile projectile);

}
