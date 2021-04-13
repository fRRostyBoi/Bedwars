package me.thatonerr.bedwars.profile;

import me.thatonerr.bedwars.cosmetics.Cosmetic;
import me.thatonerr.bedwars.cosmetics.projectile.ProjectileTrail;

import java.util.ArrayList;
import java.util.List;

public class Cosmetics {

    private ProjectileTrail curProjTrail;
    private List<Cosmetic> unlocked = new ArrayList<>();

    public Cosmetics() {
    }

    public Cosmetics(ProjectileTrail curProjTrail, List<Cosmetic> unlocked) {
        this.curProjTrail = curProjTrail;
        this.unlocked = unlocked;
    }

    public List<Cosmetic> getUnlocked() {
        return unlocked;
    }

    public void setUnlocked(List<Cosmetic> unlocked) {
        this.unlocked = unlocked;
    }

    public ProjectileTrail getCurProjTrail() {
        return curProjTrail;
    }

    public void setCurProjTrail(ProjectileTrail curProjTrail) {
        this.curProjTrail = curProjTrail;
    }

}
