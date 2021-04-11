package me.thatonerr.bedwars.listeners;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import static me.thatonerr.bedwars.Utils.color;
import static me.thatonerr.bedwars.Utils.decolor;

public class JoinQuitListener implements Listener {

    private ProfileManager profileManager;

    public JoinQuitListener(Main main) {
        profileManager = main.getProfileManager();
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null || !game.getPlayerMap().containsKey(player.getUniqueId()) || !game.getPlayers().contains(player)) return;
        GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
        GameTeam team = gamePlayer.getTeam();
        String prefix = team.getTeam().getName().substring(0, 2) + "&l" + decolor(team.getTeam().getName()).toUpperCase();
        if (!team.isBed() && gamePlayer.isDead()) {
            prefix = "&7&lDEAD";
        }
        event.setFormat(color(prefix + " &r" + player.getName() + " &r" + event.getMessage()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Profile profile = profileManager.getProfile(player.getUniqueId());
        if (profile == null) profile = profileManager.createProfile(player);
        profile.setPlayer(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Profile profile = profileManager.getProfile(player.getUniqueId());
        profile.setPlayer(null);
        Game game = profile.getGame();
        if (game != null && game.getPlayers().contains(player)) game.removePlayer(player);
    }

}
