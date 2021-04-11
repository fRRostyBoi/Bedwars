package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.arena.Arena;
import me.thatonerr.bedwars.framework.arena.TeamInfo;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.managers.GameManager;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.values.Team;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.material.Bed;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.NameTagVisibility;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import static me.thatonerr.bedwars.Utils.*;

public class BedwarsCmd extends Command {

    private GameManager gameManager;
    private ProfileManager profileManager;

    public BedwarsCmd(Main main) {
        super(main, "Bedwars");
        gameManager = main.getGameManager();
        profileManager = main.getProfileManager();
    }

    @Override
    public void execute(Player player, String[] args) {
        if (args.length == 0) {
            msgPlayer(player, "&fInvalid command arguments");
            return;
        }
        switch (args[0].toLowerCase()) {
            case "play":
                if (profileManager.getProfile(player.getUniqueId()).getGame() != null) {
                    msgPlayer(player, "&fYou are already ingame!");
                    return;
                }
                // Finding a match given a name
                if (args.length > 1) {
                    gameManager.findGame(player, args[1]);
                    return;
                }
                gameManager.findGame(player);
                return;
            case "find":
                player.openInventory(gameManager.getStatusInv());
                return;
            case "forcestop":
                Game game = profileManager.getProfile(player.getUniqueId()).getGame();
                if (game == null) {
                    msgPlayer(player, "&fYou are not ingame!");
                    return;
                }
                game.forceStop();
                msgPlayer(player, "&fAttempting to force stop the game");
                return;
            case "setbed":
                if (args.length < 3) {
                    msgPlayer(player, "&fUsage: /bw test <Arena> <Team>");
                    return;
                }
                Arena arena = gameManager.getArenas().get(args[1]);
                if (arena == null) {
                    msgPlayer(player, "&fArena &d" + args[1] + " &fdoes not exist!");
                    return;
                }
                Team team = Team.getTeamByName(args[2]);
                if (team == null) {
                    msgPlayer(player, "&fThat team does not exist!");
                    return;
                }
                TeamInfo info = arena.getTeamInfos().get(team);
                if (info.getBedTop() == null || info.getBedBottom() == null) {
                    msgPlayer(player, "&fThe bed location is not set yet!");
                    return;
                }
                // Apparently negative coordinates when setting blocks round down so they're actually 1 off
                // of the location they are supposed to be, so gotta set everything to .5 so they don't
                // do any bullshiet with the setblock stuff :/
                Block topBlock = info.getBedTop().getBlock(), bottomBlock = info.getBedBottom().getBlock();
                BlockFace direction = bottomBlock.getFace(topBlock);
                BlockState topState = topBlock.getState(), bottomState = bottomBlock.getState();
                bottomState.setType(Material.BED_BLOCK);
                topState.setType(Material.BED_BLOCK);
                Bed bedTop = (Bed) topState.getData(), bedBottom = (Bed) bottomState.getData();
                bedTop.setHeadOfBed(true);
                bedTop.setFacingDirection(direction);
                topState.update(true, false);
                bedBottom.setHeadOfBed(false);
                bedBottom.setFacingDirection(direction);
                bottomState.update(true, false);
                msgPlayer(player, "&fAttempted to reconstruct " + team.getName() + " &fbed!");
                return;
            case "saveworld":
                player.getWorld().save();
                msgPlayer(player, "&fSaved current world to file");
                return;
            case "setmult":
                if (args.length < 2) {
                    msgPlayer(player, "&fUsage: /bw setmult <Float>");
                    return;
                }
                try {
                    // Breaking tons of coding rules by static abuse but it works. Prolly gonna remove this.
                    Game.BLAST_MULTIPLIER = Float.parseFloat(args[1]);
                    msgPlayer(player, "&fSet tnt multiplier to &c" + args[1]);
                } catch (NumberFormatException exception) {
                    msgPlayer(player, "&fUsage: /bw setmult <Float>");
                }
                break;
        }
    }

}
