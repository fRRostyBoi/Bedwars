package me.thatonerr.bedwars.config;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.profile.Profile;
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
            profiles.put(uuid, profile);
        }
        return profiles;
    }

    public void saveProfiles(Collection<Profile> profiles) {
        for (Profile profile : profiles) {
            String id = profile.getUuid().toString();
            set(id + ".name", profile.getName());
            saveQuickBuy(id, profile.getQuickBuy());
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
