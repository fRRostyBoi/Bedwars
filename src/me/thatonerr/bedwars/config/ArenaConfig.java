package me.thatonerr.bedwars.config;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Bound;
import me.thatonerr.bedwars.framework.arena.Arena;
import me.thatonerr.bedwars.framework.arena.ArenaInfo;
import me.thatonerr.bedwars.framework.arena.TeamInfo;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.*;

import static me.thatonerr.bedwars.Utils.decolor;

public class ArenaConfig extends Config {

    public ArenaConfig(Main main) {
        super(main, "arena.yml");
    }

    public List<Arena> getArenas() {
        List<Arena> arenas = new ArrayList<>();
        for (String name : getSectionKeys("")) {
            World world = Bukkit.getWorld(getString(name + ".world"));
            Location spec = (Location) get(name + ".spec"), lobby = (Location) get(name + ".lobby");
            List<Location> diaGens = (List<Location>) get(name + ".generators.diamond"), emGens = (List<Location>) get(name + ".generators.emerald");
            Bound arenaBound = Bound.getBound(name + ".arenaBound", this);
            ArenaInfo info = new ArenaInfo(lobby, spec, arenaBound, diaGens, emGens);
            Map<Team, TeamInfo> teamInfos = new HashMap<>();
            for (String teamName : getSectionKeys(name + ".teamInfo")) {
                Location bedTop = (Location) get(name + ".teamInfo." + teamName + ".bed.top"), bedBottom = (Location) get(name + ".teamInfo." + teamName + ".bed.bottom"), generator = (Location) get(name + ".teamInfo." + teamName + ".generator"), spawn = (Location) get(name + ".teamInfo." + teamName + ".spawn"), shop = (Location) get(name + ".teamInfo." + teamName + ".shop"), upgrade = (Location) get(name + ".teamInfo." + teamName + ".upgrade");
                Bound effectBound = Bound.getBound(name + ".teamInfo." + teamName + ".effectBound", this), safeBound = Bound.getBound(name + ".teamInfo." + teamName + ".safeBound", this);
                Team team = Team.getTeamByName(teamName);
                teamInfos.put(team, new TeamInfo(team, generator, shop, upgrade, spawn, bedTop, bedBottom, safeBound, effectBound));
            }
            arenas.add(new Arena(name, world, info, teamInfos));
        }
        return arenas;
    }

    public void saveArenas(Collection<Arena> arenas) {
        for (Arena arena : arenas) {
            saveArena(arena);
        }
    }

    public void saveArena(Arena arena) {
        String name = arena.getName(), worldName = arena.getWorld().getName();
        ArenaInfo info = arena.getArenaInfo();
        set(name + ".world", worldName);
        info.getArenaBound().saveBound(name + ".arenaBound", this);
        set(name + ".spec", info.getSpec());
        set(name + ".lobby", info.getLobby());
        set(name + ".generators.diamond", info.getDiaGens());
        set(name + ".generators.emerald", info.getEmGens());
        for (TeamInfo teamInfo : arena.getTeamInfos().values()) {
            String teamName = decolor(teamInfo.getTeam().getName());
            set(name + ".teamInfo." + teamName + ".bed.top", teamInfo.getBedTop());
            set(name + ".teamInfo." + teamName + ".bed.bottom", teamInfo.getBedBottom());
            set(name + ".teamInfo." + teamName + ".generator", teamInfo.getGen());
            set(name + ".teamInfo." + teamName + ".spawn", teamInfo.getSpawn());
            set(name + ".teamInfo." + teamName + ".shop", teamInfo.getShop());
            set(name + ".teamInfo." + teamName + ".upgrade", teamInfo.getUpgrade());
            teamInfo.getEffectBound().saveBound(name + ".teamInfo." + teamName + ".effectBound", this);
            teamInfo.getSafeBound().saveBound(name + ".teamInfo." + teamName + ".safeBound", this);
        }
    }

}
