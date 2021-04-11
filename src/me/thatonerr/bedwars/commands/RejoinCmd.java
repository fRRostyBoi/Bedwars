package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.managers.GameManager;
import me.thatonerr.bedwars.managers.ProfileManager;
import org.bukkit.entity.Player;

import static me.thatonerr.bedwars.Utils.msgPlayer;

public class RejoinCmd extends Command {

    private ProfileManager profileManager;
    private GameManager gameManager;

    public RejoinCmd(Main main) {
        super(main, "rejoin");
        profileManager = main.getProfileManager();
        gameManager = main.getGameManager();
    }

    @Override
    public void execute(Player player, String[] args) {
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null || !gameManager.getAllGames().containsValue(game)) {
            msgPlayer(player, "&fCouldn't find an active game to rejoin");
            return;
        }
        msgPlayer(player, "&fAttempting to rejoin game");
        game.rejoinPlayer(player);
    }

}
