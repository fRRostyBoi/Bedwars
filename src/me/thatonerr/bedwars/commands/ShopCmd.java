package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.profile.Profile;
import me.thatonerr.bedwars.shop.GameShop;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.entity.Player;

public class ShopCmd extends Command {

    private ProfileManager profileManager;

    public ShopCmd(Main main) {
        super(main, "shop");
        profileManager = main.getProfileManager();
    }

    @Override
    public void execute(Player player, String[] args) {
        Profile profile = profileManager.getProfile(player.getUniqueId());
        if (profile.getGame() == null || !profile.getGame().getPlayers().contains(player)) {
            Game game = new Game();
            game.getPlayerMap().put(player.getUniqueId(), new GamePlayer(new GameTeam(Team.values()[(int) (Math.random() * Team.values().length)]), profile, player));
            profile.setGame(game);
        }
        player.openInventory(GameShop.getShopGUI(0, profile.getGame().getPlayerMap().get(player.getUniqueId()), player));
    }

}
