package me.thatonerr.bedwars.framework.arena;

import me.thatonerr.bedwars.framework.Bound;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Location;

public class TeamInfo {

    private Team team;
    private Location gen, shop, upgrade, spawn, bedTop, bedBottom;
    private Bound safeBound = new Bound(), effectBound = new Bound();

    public TeamInfo(Team team) {
        this.team = team;
    }

    public TeamInfo(Team team, Location gen, Location shop, Location upgrade, Location spawn, Location bedTop, Location bedBottom, Bound safeBound, Bound effectBound) {
        this.team = team;
        this.gen = gen;
        this.shop = shop;
        this.upgrade = upgrade;
        this.spawn = spawn;
        this.bedTop = bedTop;
        this.bedBottom = bedBottom;
        this.safeBound = safeBound;
        this.effectBound = effectBound;
    }

    public Team getTeam() {
        return team;
    }

    public Location getGen() {
        return gen;
    }

    public void setGen(Location gen) {
        this.gen = gen;
    }

    public Location getShop() {
        return shop;
    }

    public void setShop(Location shop) {
        this.shop = shop;
    }

    public Location getUpgrade() {
        return upgrade;
    }

    public void setUpgrade(Location upgrade) {
        this.upgrade = upgrade;
    }

    public Location getSpawn() {
        return spawn;
    }

    public void setSpawn(Location spawn) {
        this.spawn = spawn;
    }

    public Location getBedTop() {
        return bedTop;
    }

    public void setBedTop(Location bedTop) {
        this.bedTop = bedTop;
    }

    public Location getBedBottom() {
        return bedBottom;
    }

    public void setBedBottom(Location bedBottom) {
        this.bedBottom = bedBottom;
    }

    public Bound getSafeBound() {
        return safeBound;
    }

    public Bound getEffectBound() {
        return effectBound;
    }

}
