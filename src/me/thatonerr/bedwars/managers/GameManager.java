package me.thatonerr.bedwars.managers;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.arena.Arena;
import me.thatonerr.bedwars.framework.arena.ArenaState;
import me.thatonerr.bedwars.framework.Game;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static me.thatonerr.bedwars.Utils.*;

public class GameManager {

    private Main main;
    private Map<String, Arena> arenas = new HashMap<>();
    private List<Game> availGames = new ArrayList<>();
    private Map<Arena, Game> allGames = new HashMap<>();

    private Inventory statusInv = Bukkit.createInventory(null, 54, color("&aGame Finder"));

    public GameManager(Main main) {
        this.main = main;
    }

    public void doStatusTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (statusInv.getViewers().size() == 0) return;
                statusInv.clear();
                int slot = 10;
                for (Arena arena : arenas.values()) {
                    int playerCount = 0;
                    Game game = allGames.get(arena);
                    if (game != null) playerCount = game.getPlayers().size();
                    ItemStack item;
                    switch (arena.getState()) {
                        case DISABLED:
                            item = makeGUIItem(Material.BARRIER, 1, false, "&c" + arena.getName(), "&fStatus: &7" + arena.getState().toString(), "&fPlayers: &7" + playerCount, "", "&cArena is unavailable!");
                            break;
                        case WAITING:
                            item = makeGUIItem(Material.ENDER_PEARL, 1, false, "&f" + arena.getName(), "&fStatus: &7" + arena.getState().toString(), "&fPlayers: &7" + playerCount, "", "&e>> Click to Join <<");
                            break;
                        default:
                            item = makeGUIItem(Material.EYE_OF_ENDER, 1, false, "&e" + arena.getName(), "&fStatus: &7" + arena.getState().toString(), "&fPlayers: &7" + playerCount, "", "&cArena is busy!");
                            break;
                    }
                    statusInv.setItem(slot, item);
                    slot++;
                    if (slot / 9 == 0) slot++;
                    if ((slot + 1) / 9 == 0) slot +=2;
                }
            }
        }.runTaskTimer(main, 0L, 30L);
    }

    public void loadArenas() {
        for (Arena arena : main.getConfigManager().getArenaConfig().getArenas()) {
            arenas.put(arena.getName(), arena);
        }
    }

    public void findGame(Player player) {
        if (availGames.size() == 0) {
            Arena arena = null;
            for (Arena each : arenas.values()) {
                if (each.getState() == ArenaState.WAITING) {
                    arena = each;
                    break;
                }
            }
            if (arena == null) {
                msgPlayer(player, "&fNo available arenas found!");
                return;
            }
            Game game = new Game(main, arena);
            availGames.add(game);
            allGames.put(arena, game);
        }
        // Get a random available game. Not like I have a lot of players anyway but cool feature ahahahah :c
        Game game = availGames.get((int) (Math.random() * availGames.size()));
        msgPlayer(player, "&aGame found, queueing you into the lobby...");
        game.addPlayer(player);
    }

    public void findGame(Player player, String arenaName) {
        Arena arena = arenas.get(arenaName);
        if (arena == null) {
            msgPlayer(player, "&cInvalid arena name!");
            return;
        }
        switch (arena.getState()) {
            case WAITING:
            case STARTING:
                break;
            default:
                msgPlayer(player, "&cThat arena is busy!");
                return;
        }
        Game game = null;
        for (Game eachGame : availGames) {
            if (eachGame.getArena() == arena) {
                game = eachGame;
                break;
            }
        }
        if (game == null) {
            game = new Game(main, arena);
            availGames.add(game);
            allGames.put(arena, game);
        }
        msgPlayer(player, "&aGame found, queueing you into the lobby...");
        game.addPlayer(player);
    }

    public Main getMain() {
        return main;
    }

    public Map<String, Arena> getArenas() {
        return arenas;
    }

    public List<Game> getAvailGames() {
        return availGames;
    }

    public Map<Arena, Game> getAllGames() {
        return allGames;
    }

    public Inventory getStatusInv() {
        return statusInv;
    }

}
