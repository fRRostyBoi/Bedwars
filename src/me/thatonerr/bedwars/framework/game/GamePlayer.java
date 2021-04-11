package me.thatonerr.bedwars.framework.game;

import me.thatonerr.bedwars.profile.Profile;
import org.bukkit.entity.Player;

public class GamePlayer {

    private Profile profile;
    private Player player;
    private GameTeam team;
    private GameStats gameStats;

    private boolean shears, dead = false;
    private int pick = 0, axe = 0, armor = 1;

    public GamePlayer(GameTeam team, Profile profile, Player player) {
        this.team = team;
        this.profile = profile;
        this.player = player;
        gameStats = new GameStats();
    }

    public void handleDeath() {
        if (pick > 0) pick--;
        if (axe > 0) axe--;
    }

    public GameStats getGameStats() {
        return gameStats;
    }

    public Profile getProfile() {
        return profile;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public GameTeam getTeam() {
        return team;
    }

    public boolean isShears() {
        return shears;
    }

    public void setShears(boolean shears) {
        this.shears = shears;
    }

    public int getPick() {
        return pick;
    }

    public void setPick(int pick) {
        this.pick = pick;
    }

    public int getAxe() {
        return axe;
    }

    public void setAxe(int axe) {
        this.axe = axe;
    }

    public int getArmor() {
        return armor;
    }

    public void setArmor(int armor) {
        this.armor = armor;
    }

    public boolean isDead() {
        return dead;
    }

    public void setDead(boolean dead) {
        this.dead = dead;
    }

}
