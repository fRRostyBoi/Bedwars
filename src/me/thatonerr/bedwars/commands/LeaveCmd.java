package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.managers.ProfileManager;
import org.bukkit.entity.Player;

import static me.thatonerr.bedwars.Utils.msgPlayer;

public class LeaveCmd extends Command {

    private ProfileManager profileManager;

    public LeaveCmd(Main main) {
        super(main, "leave");
        profileManager = main.getProfileManager();
    }

    @Override
    public void execute(Player player, String[] args) {
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null) {
            msgPlayer(player, "&fYou are not in a game!");
            return;
        }
        game.removePlayer(player);
        msgPlayer(player, "&fLeaving the game");
    }

}
