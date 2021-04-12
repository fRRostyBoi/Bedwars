package me.thatonerr.bedwars.framework.game;

public class GameStats {

    private int kills = 0, finals = 0, beds = 0, deaths = 0;

    public int getKills() {
        return kills;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public int getFinals() {
        return finals;
    }

    public void setFinals(int finals) {
        this.finals = finals;
    }

    public int getBeds() {
        return beds;
    }

    public void setBeds(int beds) {
        this.beds = beds;
    }

    public int getDeaths() {
        return deaths;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

}
