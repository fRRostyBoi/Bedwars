package me.thatonerr.bedwars.profile;

import me.thatonerr.bedwars.cosmetics.Cosmetic;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.shop.items.ShopItem;
import org.bukkit.entity.Player;

import java.util.*;

public class Profile {

    private UUID uuid;
    private String name;
    private Player player;
    private Map<Integer, ShopItem> quickBuy = new HashMap<>();
    private Cosmetics cosmetics = new Cosmetics();
    private ProfileStats stat = new ProfileStats();
    private Game game;

    public Profile(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Map<Integer, ShopItem> getQuickBuy() {
        return quickBuy;
    }

    public void setQuickBuy(Map<Integer, ShopItem> quickBuy) {
        this.quickBuy = quickBuy;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public ProfileStats getStat() {
        return stat;
    }

    public void setStat(ProfileStats stat) {
        this.stat = stat;
    }

    public Cosmetics getCosmetics() {
        return cosmetics;
    }

    public void setCosmetics(Cosmetics cosmetics) {
        this.cosmetics = cosmetics;
    }

}
