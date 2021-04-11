package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.config.ArenaConfig;
import me.thatonerr.bedwars.config.MainConfig;
import me.thatonerr.bedwars.framework.arena.Arena;
import me.thatonerr.bedwars.framework.arena.ArenaInfo;
import me.thatonerr.bedwars.framework.arena.ArenaState;
import me.thatonerr.bedwars.framework.arena.TeamInfo;
import me.thatonerr.bedwars.managers.GameManager;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.material.Bed;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static me.thatonerr.bedwars.Utils.*;

public class ArenaCmd extends Command {

    private MainConfig mainConfig;
    private ArenaConfig arenaConfig;
    private GameManager gameManager;

    public ArenaCmd(Main main) {
        super(main, "arena");
        mainConfig = main.getConfigManager().getMainConfig();
        arenaConfig = main.getConfigManager().getArenaConfig();
        gameManager = main.getGameManager();
    }

    @Override
    public void execute(Player player, String[] args) {
        if (args.length == 0) {
            msgPlayer(player, "&cInvalid command arguments!");
            return;
        }
        // General management commands (List, Create, Remove)
        switch (args[0].toLowerCase()) {
            case "list":
                StringBuilder builder = new StringBuilder("&e&lArenas: &f");
                for (Arena arena : gameManager.getArenas().values()) {
                    builder.append("&d").append(arena.getName()).append(" &7(").append(arena.getState().toString()).append("&7) ");
                }
                msgPlayer(player, builder.toString().trim());
                return;
            case "create":
                // Creates arena but does not save to config
                if (args.length < 2) {
                    msgPlayer(player, "&fUsage: /arena create <Name>");
                    return;
                }
                if (gameManager.getArenas().get(args[1]) != null) {
                    msgPlayer(player, "&fArena &d" + args[1] + " &falready exists!");
                    return;
                }
                Arena arena = new Arena(args[1], player.getWorld());
                gameManager.getArenas().put(args[1], arena);
                mainConfig.getWorlds().add(player.getWorld().getName());
                msgPlayer(player, "&fArena &d" + args[1] + " &fcreated in world &e" + player.getWorld().getName() + "&f!");
                return;
            case "remove":
                // Removes all arena config and main config traces
                if (args.length < 2) {
                    msgPlayer(player, "&fUsage: /arena create <Name>");
                    return;
                }
                if (gameManager.getArenas().get(args[1]) == null) {
                    msgPlayer(player, "&fArena &d" + args[1] + " &fdoes not exist!");
                    return;
                }
                arena = gameManager.getArenas().remove(args[1]);
                arenaConfig.set(arena.getName(), null);
                mainConfig.getWorlds().remove(arena.getWorld().getName());
                msgPlayer(player, "&fRemoved arena &d" + arena.getName());
                return;
        }
        Arena arena = gameManager.getArenas().get(args[0]);
        if (arena == null) {
            msgPlayer(player, "&fArena &d" + args[0] + " &fdoes not exist!");
            return;
        }
        if (args.length == 1) {
            msgPlayer(player, "&fUsage: /arena <Arena> <Action>");
            return;
        }
        // General Arena Info Setup
        switch (args[1].toLowerCase()) {
            case "toggle":
                switch (arena.getState()) {
                    case WAITING:
                        arena.setState(ArenaState.DISABLED);
                        msgPlayer(player, "&fArena toggled off!");
                        return;
                    case DISABLED:
                        // Toggle state to enabled and also confirm bounds and save setup to config
                        arena.setState(ArenaState.WAITING);
                        arena.confirm();
                        arenaConfig.saveArena(arena);
                        msgPlayer(player, "&fArena toggled on!");
                        return;
                    default:
                        break;
                }
                msgPlayer(player, "&fArena currently in use!");
                return;
            case "info":
                msgPlayer(player, "&7==========&8[&f" + arena.getName() + "&8]&7==========");
                String message = "&fLobby: ";
                // General Arena Setup
                ArenaInfo arenaInfo = arena.getArenaInfo();
                if (arenaInfo.getLobby() == null) {
                    message += "&cUnset   ";
                } else {
                    message += "&aSet     ";
                }
                message += "&fSpectator: ";
                if (arenaInfo.getSpec() == null) {
                    message += "&cUnset   ";
                } else {
                    message += "&aSet     ";
                }
                message += "&fArena Boundary: ";
                if (!arenaInfo.getArenaBound().isComplete()) {
                    message += "&cIncomplete";
                } else {
                    message += "&aComplete";
                }
                message += "\n&fDiamond Generators: &b" + arenaInfo.getDiaGens().size();
                message += "\n&fEmerald Generators: &a" + arenaInfo.getEmGens().size() + "\n&7";
                msgPlayer(player, message.split("\n"));
                // Per-Team Setup
                for (TeamInfo teamInfo : arena.getTeamInfos().values()) {;
                    message = "&7>> &fTeam " + teamInfo.getTeam().getName() + " &fInfo\n&fSpawn: ";
                    if (teamInfo.getSpawn() == null) {
                        message += "&cUnset   ";
                    } else {
                        message += "&aSet     ";
                    }
                    message += "&fGenerator: ";
                    if (teamInfo.getGen() == null) {
                        message += "&cUnset   ";
                    } else {
                        message += "&aSet     ";
                    }
                    message += "\n&fShop: ";
                    if (teamInfo.getShop() == null) {
                        message += "&cUnset   ";
                    } else {
                        message += "&aSet     ";
                    }
                    message += "&fUpgrade: ";
                    if (teamInfo.getUpgrade() == null) {
                        message += "&cUnset   ";
                    } else {
                        message += "&aSet     ";
                    }
                    message += "&fBed: ";
                    if (teamInfo.getBedTop() == null || teamInfo.getBedBottom() == null) {
                        message += "&cUnset   ";
                    } else {
                        message += "&aSet     ";
                    }
                    message += "\n&fEffect Boundary: ";
                    if (!teamInfo.getEffectBound().isComplete()) {
                        message += "&cIncomplete   ";
                    } else {
                        message += "&aComplete     ";
                    }
                    message += "\n&fSafe Boundary: ";
                    if (!teamInfo.getSafeBound().isComplete()) {
                        message += "&cIncomplete   ";
                    } else {
                        message += "&aComplete     ";
                    }
                    msgPlayer(player, message.split("\n"));
                }
                return;
            case "setlobby":
                arena.getArenaInfo().setLobby(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fLobby location set!");
                return;
            case "setspec":
                arena.getArenaInfo().setSpec(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fSpectator location set!");
                return;
            case "setbound1":
                arena.getArenaInfo().getArenaBound().setMin(player.getLocation());
                msgPlayer(player, "&fArena Boundary #1 set!");
                return;
            case "setbound2":
                arena.getArenaInfo().getArenaBound().setMax(player.getLocation());
                msgPlayer(player, "&fArena Boundary #2 set!");
                return;
            case "adddiagen":
                arena.getArenaInfo().getDiaGens().add(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fAdded &bdiamond &fgenerator &7(Total " + arena.getArenaInfo().getDiaGens().size() + ")");
                return;
            case "addemgen":
                arena.getArenaInfo().getEmGens().add(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fAdded &aemerald &fgenerator &7(Total " + arena.getArenaInfo().getEmGens().size() + ")");
                return;
        }
        // Arena Team-Specific Info Setup
        Team team = Team.getTeamByName(args[1]);
        if (team == null) {
            msgPlayer(player, "&fTeam &d" + args[1] + " &fdoes not exist!");
            return;
        }
        if (args.length < 3) {
            msgPlayer(player, "&fUsage: /arena <Arena> <Team> <Action>");
            return;
        }
        TeamInfo info = arena.getTeamInfos().get(team);
        Location loc = player.getLocation();
        switch (args[2].toLowerCase()) {
            case "setgen":
                info.setGen(roundLoc(loc));
                msgPlayer(player, "&fSet " + team.getName() + "&f team generator");
                break;
            case "setspawn":
                info.setSpawn(roundLoc(loc));
                msgPlayer(player, "&fSet " + team.getName() + "&f team spawn");
                break;
            case "setshop":
                info.setShop(roundLoc(loc));
                msgPlayer(player, "&fSet " + team.getName() + "&f team shop");
                break;
            case "setupgrade":
                info.setUpgrade(roundLoc(loc));
                msgPlayer(player, "&fSet " + team.getName() + "&f team upgrade");
                break;
            case "seteffect1":
                info.getEffectBound().setMin(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fSet " + team.getName() + "&f team effect boundary #1");
                break;
            case "seteffect2":
                info.getEffectBound().setMax(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fSet " + team.getName() + "&f team effect boundary #2");
                break;
            case "setsafe1":
                info.getSafeBound().setMin(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fSet " + team.getName() + "&f team safe boundary #1");
                break;
            case "setsafe2":
                info.getSafeBound().setMax(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5));
                msgPlayer(player, "&fSet " + team.getName() + "&f team safe boundary #2");
                break;
            case "setbed":
                Block block = player.getTargetBlock((Set<Material>) null, 30);
                if (block.getType() != Material.BED_BLOCK) {
                    msgPlayer(player, "&fPlease look at a bed");
                    return;
                }
                Bed bed = (Bed) block.getState().getData();
                if (bed.isHeadOfBed()) {
                    info.setBedTop(block.getLocation());
                    info.setBedBottom(block.getRelative(bed.getFacing().getOppositeFace()).getLocation());
                    msgPlayer(player, "&fSet " + team.getName() + "&f bed location from top");
                } else {
                    info.setBedBottom(block.getLocation());
                    info.setBedTop(block.getRelative(bed.getFacing().getOppositeFace()).getLocation());
                    msgPlayer(player, "&fSet " + team.getName() + "&f bed location from bottom");
                }
                break;
        }
    }

}
