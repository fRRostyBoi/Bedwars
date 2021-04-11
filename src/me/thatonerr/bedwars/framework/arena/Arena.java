package me.thatonerr.bedwars.framework.arena;

import com.boydti.fawe.bukkit.wrapper.AsyncWorld;
import com.boydti.fawe.util.TaskManager;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Arena {

    private String name;
    private ArenaState state;
    private World world;
    private ArenaInfo arenaInfo;
    private Map<Team, TeamInfo> teamInfos = new HashMap<>();

    public Arena(String name, World world) {
        state = ArenaState.DISABLED;
        this.name = name;
        this.world = world;
        arenaInfo = new ArenaInfo();
        for (Team team : Team.values()) {
            teamInfos.put(team, new TeamInfo(team));
        }
    }

    public Arena(String name, World world, ArenaInfo arenaInfo, Map<Team, TeamInfo> teamInfos) {
        this.name = name;
        this.world = world;
        this.arenaInfo = arenaInfo;
        this.teamInfos = teamInfos;
        state = ArenaState.WAITING;
        world.setAutoSave(false);
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setGameRuleValue("doFireTick", "false");
        world.setGameRuleValue("doMobSpawning", "false");
        world.setGameRuleValue("randomTickSpeed", "0");
        for (Entity entity : world.getEntities()) {
            if (entity instanceof Player) continue;
            if (entity instanceof LivingEntity || entity instanceof Item) {
                entity.remove();
            }
        }
    }

    public void resetWorld() {
        String name = world.getName();
        world.setAutoSave(false);
        Bukkit.unloadWorld(world, false);
        TaskManager.IMP.async(() -> {
            AsyncWorld world = AsyncWorld.create(new WorldCreator(name));
            world.setGameRuleValue("doDaylightCycle", "false");
            world.setGameRuleValue("doFireTick", "false");
            world.setGameRuleValue("doMobSpawning", "false");
            world.setGameRuleValue("randomTickSpeed", "0");
            this.world = world.getBukkitWorld();
            arenaInfo.getArenaBound().getMin().setWorld(this.world);
            arenaInfo.getArenaBound().getMax().setWorld(this.world);
            arenaInfo.getSpec().setWorld(this.world);
            arenaInfo.getLobby().setWorld(this.world);
            for (Location loc : arenaInfo.getDiaGens()) {
                loc.setWorld(this.world);
            }
            for (Location loc : arenaInfo.getEmGens()) {
                loc.setWorld(this.world);
            }
            for (TeamInfo teamInfo : teamInfos.values()) {
                teamInfo.getBedTop().setWorld(this.world);
                teamInfo.getBedBottom().setWorld(this.world);
                teamInfo.getGen().setWorld(this.world);
                teamInfo.getShop().setWorld(this.world);
                teamInfo.getUpgrade().setWorld(this.world);
                teamInfo.getSpawn().setWorld(this.world);
                teamInfo.getEffectBound().getMin().setWorld(this.world);
                teamInfo.getEffectBound().getMax().setWorld(this.world);
                teamInfo.getSafeBound().getMin().setWorld(this.world);
                teamInfo.getSafeBound().getMax().setWorld(this.world);
            }
            state = ArenaState.WAITING;
        });
    }

    public void confirm() {
        arenaInfo.getArenaBound().confirmBound();
        for (TeamInfo teamInfo : teamInfos.values()) {
            teamInfo.getSafeBound().confirmBound();
            teamInfo.getEffectBound().confirmBound();
        }
        state = ArenaState.WAITING;
    }

    public String getName() {
        return name;
    }

    public World getWorld() {
        return world;
    }

    public ArenaState getState() {
        return state;
    }

    public void setState(ArenaState state) {
        this.state = state;
    }

    public ArenaInfo getArenaInfo() {
        return arenaInfo;
    }

    public Map<Team, TeamInfo> getTeamInfos() {
        return teamInfos;
    }

}
