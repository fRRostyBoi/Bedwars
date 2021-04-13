package me.thatonerr.bedwars.cosmetics.projectile;

import me.thatonerr.bedwars.Main;
import org.bukkit.*;
import org.bukkit.entity.Projectile;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import static me.thatonerr.bedwars.Utils.*;

public class FlameHelixProjTrail extends ProjectileTrail {

    public FlameHelixProjTrail() {
        super("&cFlaming Helix", Material.BLAZE_POWDER, 0);
    }

    @Override
    public void doTrailTask(Main main, Projectile projectile) {
        World world = projectile.getWorld();
        new BukkitRunnable() {
            double distance = 1, rot = 0;
            @Override
            public void run() {
                if (projectile.isDead() || !projectile.isValid() || projectile.isOnGround()) {
                    cancel();
                    return;
                }

                Location center = projectile.getLocation();
                float yaw = -center.getYaw(), pitch = -center.getPitch();
                Vector part1Vec = new Vector(distance, 0, 0);
                Vector part2Vec = new Vector(-distance, 0, 0);

                // Rotate from top-down flat circle to perpendicular to pitch
                rotateAroundAxisX(part1Vec, 90 + pitch);
                // Rotate circle to face the yaw of the arrow too
                rotateAroundAxisY(part1Vec, yaw);
                // Now the axes are like local transform instead of global. Looking in the same direction as the arrow is now like looking top-down on the arrow. Rotate around Y to circle it!
                rotateAroundAxisY(part1Vec, rot);

                rotateAroundAxisX(part2Vec, 90 + pitch);
                rotateAroundAxisY(part2Vec, yaw);
                rotateAroundAxisY(part2Vec, rot);

                world.playEffect(center.clone().add(part1Vec), Effect.COLOURED_DUST, 0);
                world.playEffect(center.clone().add(part2Vec), Effect.COLOURED_DUST, 0);
                rot += 30;

                if (distance > 0.5) distance -= 0.01;
            }
        }.runTaskTimer(main, 0L, 1L);
    }

}
