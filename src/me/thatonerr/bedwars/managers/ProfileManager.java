package me.thatonerr.bedwars.managers;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.config.PlayerConfig;
import me.thatonerr.bedwars.profile.Profile;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProfileManager {

    private Map<UUID, Profile> profiles;
    private PlayerConfig config;

    public ProfileManager(Main main) {
        config = main.getConfigManager().getPlayerConfig();
    }

    public Profile createProfile(Player player) {
        Profile profile = new Profile(player.getUniqueId(), player.getName());
        profiles.put(player.getUniqueId(), profile);
        return profile;
    }

    public void loadProfiles() {
        profiles = config.loadProfiles();
    }

    public void saveProfiles() {
        config.saveProfiles(profiles.values());
    }

    public Profile getProfile(UUID uuid) {
        return profiles.get(uuid);
    }

    public Map<UUID, Profile> getProfiles() {
        return profiles;
    }

}
