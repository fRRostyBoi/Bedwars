package me.thatonerr.bedwars.config;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.profile.Profile;
import me.thatonerr.bedwars.profile.ProfileStats;
import me.thatonerr.bedwars.shop.GameShop;
import me.thatonerr.bedwars.shop.items.ShopItem;

import java.util.*;
import java.util.Map.Entry;

import static me.thatonerr.bedwars.Utils.log;

public class PlayerConfig extends Config {

    public PlayerConfig(Main main) {
        super(main, "player.yml");
    }

    public Map<UUID, Profile> loadProfiles() {
        Map<UUID, Profile> profiles = new HashMap<>();
        for (String id : getSectionKeys("")) {
            UUID uuid = UUID.fromString(id);
            String name = getString(id + ".name");
            Profile profile = new Profile(uuid, name);
            profile.setQuickBuy(loadQuickBuy(id));
            int kills = getInt(id + ".stats.kills");
            int finals = getInt(id + ".stats.finals");
            int beds = getInt(id + ".stats.beds");
            int deaths = getInt(id + ".stats.deaths");
            int coins = getInt(id + ".stats.coins");
            profile.setStat(new ProfileStats(kills, finals, beds, deaths, coins));
            profiles.put(uuid, profile);
        }
        return profiles;
    }

    public void saveProfiles(Collection<Profile> profiles) {
        for (Profile profile : profiles) {
            String id = profile.getUuid().toString();
            set(id + ".name", profile.getName());
            saveQuickBuy(id, profile.getQuickBuy());
            ProfileStats stats = profile.getStat();
            set(id + ".stats.kills", stats.getKills());
            set(id + ".stats.finals", stats.getFinals());
            set(id + ".stats.beds", stats.getBeds());
            set(id + ".stats.deaths", stats.getDeaths());
            set(id + ".stats.coins", stats.getCoins());
        }
    }

    public Map<Integer, ShopItem> loadQuickBuy(String id) {
        Map<Integer, ShopItem> quickBuy = new HashMap<>();
        for (String key : getSectionKeys(id + ".quickBuy")) {
            int slot;
            try {
                slot = Integer.parseInt(key);
            } catch (NumberFormatException exception) {
                log("Error loading quick buy from id " + id);
                exception.printStackTrace();
                continue;
            }
            ShopItem item = GameShop.getShopItem(getInt(id + ".quickBuy." + key));
            if (item == null) continue;
            quickBuy.put(slot, item);
        }
        return quickBuy;
    }

    public void saveQuickBuy(String id, Map<Integer, ShopItem> quickBuy) {
        String path = id + ".quickBuy.";
        for (Entry<Integer, ShopItem> entry : quickBuy.entrySet()) {
            set(path + entry.getKey(), entry.getValue().getId());
        }
    }

}
