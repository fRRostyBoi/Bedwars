package me.thatonerr.bedwars.profile;

public class ProfileStats {

    private int kills = 0, finals = 0, beds = 0, deaths = 0, coins = 0;

    public ProfileStats() {

    }

    public ProfileStats(int kills, int finals, int beds, int deaths, int coins) {
        this.kills = kills;
        this.finals = finals;
        this.beds = beds;
        this.deaths = deaths;
        this.coins = coins;
    }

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

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

}
