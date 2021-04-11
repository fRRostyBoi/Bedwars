package me.thatonerr.bedwars.framework;

import me.thatonerr.bedwars.config.Config;
import org.bukkit.Location;

public class Bound {

    private Location min, max;

    public Bound() {
    }

    public Bound(Location min, Location max) {
        this.min = min;
        this.max = max;
    }

    // Assigns minimum coordinates values to min variable and maximum values to max variable
    // Allows for easier looping and calculations later.
    public void confirmBound() {
        double minX = min.getBlockX(), minY = min.getBlockY(), minZ = min.getBlockZ();
        double maxX = max.getBlockX(), maxY = max.getBlockY(), maxZ = max.getBlockZ();
        if (minX > maxX) {
            double temp = minX;
            minX = maxX;
            maxX = temp;
        }
        if (minY > maxY) {
            double temp = minY;
            minY = maxY;
            maxY = temp;
        }
        if (minZ > maxZ) {
            double temp = minZ;
            minZ = maxZ;
            maxZ = temp;
        }
        min = new Location(min.getWorld(), minX, minY, minZ);
        max = new Location(max.getWorld(), maxX, maxY, maxZ);
    }

    public boolean isComplete() {
        return min != null && max != null;
    }

    public static Bound getBound(String path, Config config) {
        return new Bound((Location) config.get(path + ".min"), (Location) config.get(path + ".max"));
    }

    public void saveBound(String path, Config config) {
        config.set(path + ".min", min);
        config.set(path + ".max", max);
    }

    // Checks that a location is "inside" the 2 locations
    public boolean isWithinBound(Location loc) {
        double x = loc.getX(), y = loc.getY(), z = loc.getZ();
        double minX = min.getBlockX(), minY = min.getBlockY(), minZ = min.getBlockZ();
        double maxX = max.getBlockX(), maxY = max.getBlockY(), maxZ = max.getBlockZ();
        return x >= minX && y >= minY && z >= minZ && x <= maxX && y <= maxY && z <= maxZ;
    }

    public Location getMin() {
        return min;
    }

    public boolean setMin(Location min) {
        // Disallow setting of bound in different worlds
        if (min != null && max != null && max.getWorld() != min.getWorld()) return false;
        this.min = min;
        return true;
    }

    public Location getMax() {
        return max;
    }

    public boolean setMax(Location max) {
        // Disallow setting of bound in different worlds
        if (max != null && min != null && min.getWorld() != max.getWorld()) return false;
        this.max = max;
        return true;
    }

}
