package me.thatonerr.bedwars.managers;

import me.thatonerr.bedwars.cosmetics.projectile.FlameHelixProjTrail;
import me.thatonerr.bedwars.cosmetics.projectile.ProjectileTrail;

import java.util.ArrayList;
import java.util.List;

import static me.thatonerr.bedwars.Utils.decolor;

public class CosmeticManager {

    private List<ProjectileTrail> projectileTrails = new ArrayList<>();

    public CosmeticManager() {
        projectileTrails.add(new FlameHelixProjTrail());
    }

    public ProjectileTrail getProjectileTrail(String name) {
        name = decolor(name);
        for (ProjectileTrail trail : projectileTrails) {
            if (decolor(trail.getName()).equals(name)) {
                return trail;
            }
        }
        return null;
    }

    public List<ProjectileTrail> getProjectileTrails() {
        return projectileTrails;
    }

}
