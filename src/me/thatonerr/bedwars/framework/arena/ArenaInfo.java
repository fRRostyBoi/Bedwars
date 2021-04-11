package me.thatonerr.bedwars.framework.arena;

import me.thatonerr.bedwars.framework.Bound;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public class ArenaInfo {

    private Location lobby, spec;
    private Bound arenaBound = new Bound();
    private List<Location> diaGens = new ArrayList<>();
    private List<Location> emGens = new ArrayList<>();

    public ArenaInfo() {
    }

    public ArenaInfo(Location lobby, Location spec, Bound arenaBound, List<Location> diaGens, List<Location> emGens) {
        this.lobby = lobby;
        this.spec = spec;
        this.arenaBound = arenaBound;
        this.diaGens = diaGens;
        this.emGens = emGens;
    }

    public Location getLobby() {
        return lobby;
    }

    public void setLobby(Location lobby) {
        this.lobby = lobby;
    }

    public Location getSpec() {
        return spec;
    }

    public void setSpec(Location spec) {
        this.spec = spec;
    }

    public Bound getArenaBound() {
        return arenaBound;
    }

    public void setArenaBound(Bound arenaBound) {
        this.arenaBound = arenaBound;
    }

    public List<Location> getDiaGens() {
        return diaGens;
    }

    public List<Location> getEmGens() {
        return emGens;
    }

}
