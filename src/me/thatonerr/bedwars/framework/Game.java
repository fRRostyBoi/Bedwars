package me.thatonerr.bedwars.framework;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.arena.Arena;
import me.thatonerr.bedwars.framework.arena.ArenaInfo;
import me.thatonerr.bedwars.framework.arena.ArenaState;
import me.thatonerr.bedwars.framework.arena.TeamInfo;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.framework.game.GameStats;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.framework.generators.DiaGen;
import me.thatonerr.bedwars.framework.generators.EmGen;
import me.thatonerr.bedwars.framework.generators.Generator;
import me.thatonerr.bedwars.managers.GameManager;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.profile.Profile;
import me.thatonerr.bedwars.profile.ProfileStats;
import me.thatonerr.bedwars.shop.GameShop;
import me.thatonerr.bedwars.values.GUIItems;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.*;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_8_R3.scoreboard.CraftScoreboard;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;
import org.bukkit.scoreboard.Scoreboard;

import java.util.*;

import static me.thatonerr.bedwars.Utils.*;

public class Game {

    public static float BLAST_MULTIPLIER = 0.07f;

    private Main main;
    private GameManager gameManager;
    private ProfileManager profileManager;
    private Arena arena;
    private World world;
    private boolean randomise = false;
    private ArenaInfo arenaInfo;
    private Map<UUID, GameTeam> teamMap = new HashMap<>();
    private Map<UUID, GamePlayer> playerMap = new HashMap<>();
    private Map<UUID, BukkitTask> invisTasks = new HashMap<>(), milkTasks = new HashMap<>();
    private List<GameTeam> teams = new ArrayList<>();
    private List<Player> players = new ArrayList<>();
    private List<Generator> diaGens = new ArrayList<>(), emGens = new ArrayList<>();
    private Map<GameTeam, Inventory> teamUpgradeInv = new HashMap<>();
    private Map<GameTeam, Scoreboard> teamSB = new HashMap<>();
    private List<Block> placedBlocks = new ArrayList<>();
    private Scoreboard board;
    private Inventory teamSelectorInv = Bukkit.createInventory(null, 54, color("&eTeam Selector"));
    private BukkitTask task;

    public Game() {
    }

    public Game(Main main, Arena arena) {
        this.main = main;
        this.arena = arena;
        gameManager = main.getGameManager();
        profileManager = main.getProfileManager();
        arenaInfo = arena.getArenaInfo();
        world = arena.getWorld();

        for (me.thatonerr.bedwars.values.Team team : me.thatonerr.bedwars.values.Team.values()) {
            teams.add(new GameTeam(team));
        }
        updateTeamSelector();

        // World Setup
        world.setAutoSave(false);
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setGameRuleValue("randomTickSpeed", "0");
        world.setGameRuleValue("doFireTick", "false");
        world.setGameRuleValue("doMobSpawning", "false");
        world.setStorm(false);
        world.setWeatherDuration(1000000);

        // Lobby Scoreboard Setup
        board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective title = board.registerNewObjective("title", "dummy");
        title.setDisplaySlot(DisplaySlot.SIDEBAR);
        title.setDisplayName(color("&e&lBEDWARS"));
        Team row1 = board.registerNewTeam("row1");
        row1.addEntry(color("&0"));
        row1.setPrefix(color("&fMap: "));
        row1.setSuffix(color("&a" + world.getName()));
        Team row2 = board.registerNewTeam("row2");
        row2.addEntry(color("&1"));
        row2.setPrefix(color("&fPlayers: "));
        Team row3 = board.registerNewTeam("row3");
        row3.addEntry(color("&2"));
        Team row4 = board.registerNewTeam("row4");
        row4.addEntry(color("&3"));
        row4.setPrefix(color("&fAwaiting va"));
        row4.setSuffix(color("&flid teams..."));
        Team row5 = board.registerNewTeam("row5");
        row5.addEntry(color("&4"));
        Team row6 = board.registerNewTeam("row6");
        row6.addEntry(color("&5"));
        row6.setPrefix(color("&fMode: &aSolo"));
        Team row7 = board.registerNewTeam("row7");
        row7.addEntry(color("&6"));
        row7.setPrefix(color("&fVersion: &a"));
        row7.setSuffix(color("&a" + main.getDescription().getVersion()));
        Team row8 = board.registerNewTeam("row8");
        row8.addEntry(color("&7"));
        Team row9 = board.registerNewTeam("row9");
        row9.addEntry(color("&8"));
        row9.setPrefix(color("   &eThat"));
        row9.setSuffix(color("&eOneServer"));
        for (int i = 0; i < board.getTeams().size(); i++) {
            title.getScore(org.bukkit.ChatColor.values()[i] + "").setScore(15 - i);
        }
        startCountdown();
    }

    public void updateTeamSelector() {
        // Inefficient code - cloning and then reassigning repeatedly but ehhhhhhh it works i'm lazy pls no hate
        int slot = 10;
        for (me.thatonerr.bedwars.values.Team team : me.thatonerr.bedwars.values.Team.values()) {
            int size = getGameTeam(team).getPlayers().size();
            if (size == 0) size++;
            ItemStack item = makeItem(Material.WOOL, size, team.getBaseWool().getDurability(), false, team.getName() + " Team");
            if (!getGameTeam(team).getPlayers().isEmpty()) item = fakeEnchant(item);
            for (Player player : getGameTeam(team).getPlayers()) {
                item = addLastLore(item, "&7> &f" + player.getName());
            }
            teamSelectorInv.setItem(slot, item);
            slot++;
            if ((slot + 1) % 9 == 0) slot += 2;
        }
        if (randomise) {
            teamSelectorInv.setItem(40, fakeEnchant(makeGUIItem(Material.SPECKLED_MELON, 1, "&fRandomise Teams: &a&lON", "&7Click to toggle")));
        } else {
            teamSelectorInv.setItem(40, makeGUIItem(Material.SPECKLED_MELON, 1, "&fRandomise Teams: &c&lOFF", "&7Click to toggle"));
        }
    }

    public void addPlayer(Player player) {
        resetPlayer(player);
        players.add(player);
        profileManager.getProfile(player.getUniqueId()).setGame(this);
        switch (arena.getState()) {
            case WAITING:
            case STARTING:
                player.setScoreboard(board);
                player.teleport(arenaInfo.getLobby());
                board.getTeam("row2").setSuffix(color("&a" + players.size()));
                for (Player eachPlayer : players) {
                    msgPlayer(eachPlayer, "&a" + player.getName() + " &fjoined the game &7(" + players.size() + ")");
                }
                player.getInventory().addItem(GUIItems.TEAM_SELECTOR.clone());
                player.getEnderChest().clear();
                return;
            case INGAME:
            case ENDING:
                // Reconnecting player / spectator (not supported for now)
                GameTeam team = teamMap.get(player.getUniqueId());
                player.teleport(arenaInfo.getSpec());
                // If team still has bed, respawn player and re-set the object references
                if (team != null) {
                    team.getPlayers().add(player);
                    GamePlayer gamePlayer = playerMap.get(player.getUniqueId());
                    gamePlayer.setPlayer(player);
                    player.setScoreboard(teamSB.get(team));
                    if (team.isBed()) {
                        gamePlayer.handleDeath();
                        respawnPlayer(player);
                    }
                }
                return;
        }
    }

    public void removePlayer(Player player) {
        resetPlayer(player);
        players.remove(player);
        switch (arena.getState()) {
            case WAITING:
            case STARTING:
                // Countdown/lobby leave game
                // Remove from any selected teams and update GUI. Remove Game from profile.
                if (teamMap.containsKey(player.getUniqueId()))
                    teamMap.remove(player.getUniqueId()).getPlayers().remove(player);
                updateTeamSelector();
                profileManager.getProfile(player.getUniqueId()).setGame(null);
                board.getTeam("row2").setSuffix(color("&a" + players.size()));
                for (Player eachPlayer : players) {
                    msgPlayer(eachPlayer, "&c" + player.getName() + " &fleft the game &7(" + players.size());
                }
                break;
            case ENDING:
                // If it's ending already, set game to null since u can't join back
                profileManager.getProfile(player.getUniqueId()).setGame(null);
            case INGAME:
                // Make sure it's not a spectator
                if (!playerMap.containsKey(player.getUniqueId())) return;
                // Set to null in case player wants to reconnect. Drop resources.
                GamePlayer gamePlayer = playerMap.get(player.getUniqueId());
                gamePlayer.setPlayer(null);
                gamePlayer.getTeam().getPlayers().remove(player);
                dropResources(player);
                GameTeam team = gamePlayer.getTeam();
                for (Scoreboard board : teamSB.values()) {
                    board.getTeam("Prefix" + decolor(team.getTeam().getName())).removeEntry(player.getName());
                }
                for (Player eachPlayer : players) {
                    msgPlayer(eachPlayer, gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName() + " &fdisconnected");
                }
                // If it's the final player and bed is gone, announce team ded-ness
                if (!team.isBed() && team.getPlayers().isEmpty()) announceElimination(team);
                break;
        }
        player.teleport(Bukkit.getWorld("world").getSpawnLocation());
    }

    public void rejoinPlayer(Player player) {
        if (players.contains(player)) {
            msgPlayer(player, "&fYou already are ingame!");
            return;
        }
        players.add(player);
        GamePlayer gamePlayer = playerMap.get(player.getUniqueId());
        gamePlayer.setPlayer(player);
        GameTeam gameTeam = gamePlayer.getTeam();
        player.setPlayerListName(color(gameTeam.getTeam().getName().substring(0, 2) + "&l" + gameTeam.getTeam().getName().charAt(2) + " &r" + gameTeam.getTeam().getName().substring(0, 2) + player.getName()));
        dressArmor(player);
        player.setScoreboard(teamSB.get(teamMap.get(player.getUniqueId())));
        GameTeam team = gamePlayer.getTeam();
        for (Scoreboard board : teamSB.values()) {
            board.getTeam("Prefix" + decolor(team.getTeam().getName())).addEntry(player.getName());
        }
        if (gamePlayer.getTeam().isBed()) {
            gamePlayer.getTeam().getPlayers().add(player);
            for (Player eachPlayer : players) {
                msgPlayer(eachPlayer, gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName() + " &7reconnected");
            }
            respawnPlayer(player);
        } else {
            player.setGameMode(GameMode.SPECTATOR);
            titlePlayer(player, "&c&lYou Lost!", "&7You died without a bed", 0, 60, 0);
            player.teleport(arenaInfo.getSpec());
        }
    }

    public void dressArmor(Player player) {
        GamePlayer gamePlayer = playerMap.get(player.getUniqueId());
        ItemStack[] armor = gamePlayer.getTeam().getTeam().getBaseArmor().clone();
        switch (gamePlayer.getArmor()) {
            case 2:
                armor[1] = makeArmor(Material.CHAINMAIL_LEGGINGS);
                armor[0] = makeArmor(Material.CHAINMAIL_BOOTS);
                break;
            case 3:
                armor[1] = makeArmor(Material.IRON_LEGGINGS);
                armor[0] = makeArmor(Material.IRON_BOOTS);
                break;
            case 4:
                armor[1] = makeArmor(Material.DIAMOND_LEGGINGS);
                armor[0] = makeArmor(Material.DIAMOND_BOOTS);
                break;
        }
        int prot = gamePlayer.getTeam().getProt();
        if (prot > 0) {
            for (ItemStack item : armor) {
                item.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, prot);
            }
        }
        player.getInventory().setArmorContents(armor);
    }

    public void playerDeath(Player player, Entity entity, String msg, EntityDamageEvent.DamageCause cause) {
        GamePlayer gamePlayer = playerMap.get(player.getUniqueId());
        List<ItemStack> resources = new ArrayList<>();
        boolean teamAlive = false;
        int iron = 0, gold = 0, diamond = 0, emerald = 0;
        GameStats playerStats = gamePlayer.getGameStats();
        playerStats.setDeaths(playerStats.getDeaths() + 1);
        if (milkTasks.containsKey(player.getUniqueId())) milkTasks.remove(player.getUniqueId()).cancel();
        if (invisTasks.containsKey(player.getUniqueId())) {
            invisTasks.remove(player.getUniqueId()).cancel();
            for (Player eachPlayer : players) {
                if (eachPlayer == player) continue;
                PlayerConnection connection = ((CraftPlayer) eachPlayer).getHandle().playerConnection;
                PacketPlayOutEntityEquipment packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 4, CraftItemStack.asNMSCopy(player.getInventory().getArmorContents()[3]));
                connection.sendPacket(packet);
                packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 3, CraftItemStack.asNMSCopy(player.getInventory().getArmorContents()[2]));
                connection.sendPacket(packet);
                packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 2, CraftItemStack.asNMSCopy(player.getInventory().getArmorContents()[1]));
                connection.sendPacket(packet);
                packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 1, CraftItemStack.asNMSCopy(player.getInventory().getArmorContents()[0]));
                connection.sendPacket(packet);

                // Show Nametag again
                ScoreboardTeam nmsTeam = new ScoreboardTeam(((CraftScoreboard) Bukkit.getScoreboardManager().getMainScoreboard()).getHandle(), eachPlayer.getName());
                String prefix = gamePlayer.getTeam().getTeam().getName();
                nmsTeam.setPrefix(color(prefix.substring(0, 2) + "&l" + prefix.charAt(2) + " &r" + prefix.substring(0, 2)));

                nmsTeam.setNameTagVisibility(ScoreboardTeamBase.EnumNameTagVisibility.ALWAYS);

                ArrayList<String> playerToAdd = new ArrayList<>();

                playerToAdd.add(player.getName());

                connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, 1));
                connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, 0));
                connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, playerToAdd, 3));
            }
        }
        for (ItemStack item : player.getInventory()) {
            if (item == null) continue;
            switch (item.getType()) {
                case IRON_INGOT:
                case GOLD_INGOT:
                case DIAMOND:
                case EMERALD:
                    resources.add(item.clone());
            }
            switch (item.getType()) {
                case IRON_INGOT:
                    iron += item.getAmount();
                    continue;
                case GOLD_INGOT:
                    gold += item.getAmount();
                    continue;
                case DIAMOND:
                    diamond += item.getAmount();
                    continue;
                case EMERALD:
                    emerald += item.getAmount();
                    continue;
            }
        }
        // If killer is player, add kill and get resources, if not purely drop resources
        if (entity != null && entity.getType() == EntityType.PLAYER) {
            Player killer = (Player) entity;
            GamePlayer killerPlayer = playerMap.get(killer.getUniqueId());
            GameStats stats = killerPlayer.getGameStats();
            if (gamePlayer.getTeam().isBed()) {
                stats.setKills(stats.getKills() + 1);
                soundPlayer(killer, Sound.ORB_PICKUP, 2.5f);
            } else {
                stats.setFinals(stats.getFinals() + 1);
                soundPlayer(killer, Sound.ENDERMAN_DEATH, 1.5f);
            }
            for (ItemStack item : resources) {
                killer.getInventory().addItem(item);
            }
            if (iron > 0) {
                msgPlayer(killer, "&f+" + iron + " Iron");
            }
            if (gold > 0) {
                msgPlayer(killer, "&6+" + gold + " Gold");
            }
            if (diamond > 0) {
                msgPlayer(killer, "&b+" + diamond + " Diamond");
            }
            if (emerald > 0) {
                msgPlayer(killer, "&a+" + emerald + " Emerald");
            }
        } else if (cause == EntityDamageEvent.DamageCause.FALL) {
            dropResources(player);
        }
        // If team bed gone, don't respawn
        if (!gamePlayer.getTeam().isBed()) {
            resetPlayer(player);
            player.setScoreboard(teamSB.get(gamePlayer.getTeam()));
            player.setGameMode(GameMode.SPECTATOR);
            msg += " &e&lFINAL KILL!";
            gamePlayer.setDead(true);
            player.teleport(arenaInfo.getSpec());
            for (GamePlayer eachPlayer : gamePlayer.getTeam().getTeamPlayers().values()) {
                if (!eachPlayer.isDead()) {
                    teamAlive = true;
                    break;
                }
            }
            int left = 0;
            for (GamePlayer eachPlayer : playerMap.get(player.getUniqueId()).getTeam().getTeamPlayers().values()) {
                if (!eachPlayer.isDead()) {
                    left++;
                }
            }
            for (Scoreboard board : teamSB.values()) {
                Team row = board.getTeam("row" + (6 + Arrays.asList(me.thatonerr.bedwars.values.Team.values()).indexOf(gamePlayer.getTeam().getTeam())));
                if (left > 0) {
                    row.setSuffix(color(" &e" + left));
                } else {
                    row.setSuffix(color(" &4✗"));
                }
                if (player.getScoreboard() == board) {
                    if (left > 0) {
                        row.setSuffix(color(" &e" + left + " &7(You)"));
                    } else {
                        row.setSuffix(color(" &4✗" + " &7(You)"));
                    }
                }
            }
        } else {
            teamAlive = true;
            respawnPlayer(player);
        }
        for (Player each : players) {
            msgPlayer(each, msg);
        }
        // See if all teammates are dead and announce elimination
        if (!teamAlive) {
            announceElimination(gamePlayer.getTeam());
        }
    }

    public void announceElimination(GameTeam team) {
        for (Player player : players) {
            msgPlayer(player, "&7", "&f     Team " + team.getTeam().getName() + " &fhas been eliminated!", "&7");
        }
    }

    public void destroyBed(GameTeam team, Player player) {
        team.setBed(false);
        TeamInfo teamInfo = team.getTeamInfo();
        BlockState topState = teamInfo.getBedTop().getBlock().getState(), bottomState = teamInfo.getBedBottom().getBlock().getState();
        bottomState.setType(Material.AIR);
        topState.setType(Material.AIR);
        bottomState.update(true, false);
        topState.update(true, false);
        GameStats stats = playerMap.get(player.getUniqueId()).getGameStats();
        stats.setBeds(stats.getBeds() + 1);
        List<Player> teamPlayers = team.getPlayers();
        int left = 0;
        for (GamePlayer eachPlayer : playerMap.get(player.getUniqueId()).getTeam().getTeamPlayers().values()) {
            if (!eachPlayer.isDead()) {
                left++;
            }
        }
        for (Scoreboard board : teamSB.values()) {
            Team row = board.getTeam("row" + (6 + Arrays.asList(me.thatonerr.bedwars.values.Team.values()).indexOf(team.getTeam())));
            if (left > 0) {
                row.setSuffix(color(" &e" + left));
            } else {
                row.setSuffix(color(" &4✗"));
            }
            if (teamSB.get(team) == board) {
                if (left > 0) {
                    row.setSuffix(color(" &e" + left + " &7(You)"));
                } else {
                    row.setSuffix(color(" &4✗" + " &7(You)"));
                }
            }
        }
        for (Player each : teamPlayers) {
            soundPlayer(each, Sound.WITHER_SPAWN, 1f);
            titlePlayer(each, "&f&lBed Destroyed", "&cYou can no longer respawn!", 0, 60, 20);
            msgPlayer(each, "&7", "     &fYour bed has been destroyed by " + teamMap.get(player.getUniqueId()).getTeam().getName().substring(0, 2) + player.getName(), "&7");
        }
        for (Player each : players) {
            if (teamPlayers.contains(each)) continue;
            soundPlayer(each, Sound.ENDERDRAGON_GROWL, 1f);
            msgPlayer(each, "&7", "     &fTeam " + team.getTeam().getName() + "&f's bed has been destroyed by " + teamMap.get(player.getUniqueId()).getTeam().getName().substring(0, 2) + player.getName(), "&7");
        }
    }

    public void respawnPlayer(Player player) {
        GamePlayer gamePlayer = playerMap.get(player.getUniqueId());
        GameTeam team = gamePlayer.getTeam();
        ItemStack[] armor = player.getInventory().getArmorContents();
        Scoreboard board = player.getScoreboard();
        resetPlayer(player);
        player.setScoreboard(board);
        player.setGameMode(GameMode.SPECTATOR);
        player.teleport(arenaInfo.getSpec());
        gamePlayer.handleDeath();

        new BukkitRunnable() {
            int time = 5 * 2;

            @Override
            public void run() {
                if (time == 0) {
                    ItemStack sword = makeItem(Material.WOOD_SWORD, 1, 0, true, null);
                    if (gamePlayer.getTeam().isSharpSword()) sword = enchantItem(sword, Enchantment.DAMAGE_ALL, 1);
                    PlayerInventory inv = player.getInventory();
                    inv.setItem(0, sword);
                    if (gamePlayer.isShears()) inv.addItem(GameShop.shearItem.getItem(gamePlayer));
                    gamePlayer.setPick(gamePlayer.getPick() - 1);
                    gamePlayer.setAxe(gamePlayer.getAxe() - 1);
                    if (gamePlayer.getPick() > -1) inv.addItem(GameShop.pickItem.getItem(gamePlayer));
                    if (gamePlayer.getAxe() > -1) inv.addItem(GameShop.axeItem.getItem(gamePlayer));
                    gamePlayer.setPick(gamePlayer.getPick() + 1);
                    gamePlayer.setAxe(gamePlayer.getAxe() + 1);
                    dressArmor(player);
                    if (team.getHaste() > 0)
                        player.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, Integer.MAX_VALUE, team.getHaste(), true, false), true);
                    player.getInventory().setArmorContents(armor);
                    titlePlayer(player, "&aRespawned", "&7You bed resurrected you!", 0, 40, 0);
                    player.teleport(gamePlayer.getTeam().getTeamInfo().getSpawn());
                    player.setGameMode(GameMode.SURVIVAL);
                    cancel();
                    return;
                }
                titlePlayer(player, "&C&lYOU DIED!", "&fRespawning in &a" + (int) Math.ceil(time / 2f) + "s", 0, 20, 0);
                time--;
            }
        }.runTaskTimer(main, 0L, 10L);
    }

    public void dropResources(Player player) {
        for (ItemStack item : player.getInventory()) {
            if (item == null) continue;
            switch (item.getType()) {
                case IRON_INGOT:
                case GOLD_INGOT:
                case DIAMOND:
                case EMERALD:
                    player.getWorld().dropItemNaturally(player.getLocation(), item);
                    break;
            }
        }
    }

    public void forceStop() {
        if (task != null) task.cancel();
        resetGame();
    }

    public void startCountdown() {
        task = new BukkitRunnable() {
            Team row4 = board.getTeam("row4");
            int count = 10 * 20;
            List<GameTeam> diffTeams = new ArrayList<>();

            @Override
            public void run() {
                // Checking if there are at least 2 different teams filled to start, or if randomised button is on and there are at least 2 players.
                diffTeams.clear();
                for (GameTeam team : teams) {
                    if (!diffTeams.contains(team) && !team.getPlayers().isEmpty()) diffTeams.add(team);
                }
                if (arena.getState() == ArenaState.STARTING && (diffTeams.size() < 2 && !randomise || (players.size() < 2 && randomise))) {
                    for (Player player : players) {
                        soundPlayer(player, Sound.BAT_DEATH, 3f);
                        msgPlayer(player, "&cInsufficient players, countdown cancelled!");
                        row4.setPrefix(color("&fAwaiting val"));
                        row4.setSuffix(color("&fid teams..."));
                    }
                    arena.setState(ArenaState.WAITING);
                    count = 10 * 20;
                    return;
                } else if (arena.getState() == ArenaState.WAITING && (diffTeams.size() >= 2 || players.size() >= 2 && randomise)) {
                    arena.setState(ArenaState.STARTING);
                }
                if (arena.getState() == ArenaState.STARTING) {
                    // Finished counting down, start game
                    if (count == 0) {
                        loadGame();
                        cancel();
                        return;
                    }
                    // Update scoreboard and chat (every second)
                    if (count % 20 == 0) {
                        row4.setPrefix(color("&fStarting "));
                        row4.setSuffix(color("&fin &a" + count / 20 + "s"));
                        // If the count is multiple of 5 (every 5 seconds)
                        if (count % 100 == 0 || count <= 100) {
                            for (Player player : players) {
                                soundPlayer(player, Sound.CLICK, 2f);
                                if (count <= 100) {
                                    int leftCount = count / 20;
                                    String message = "";
                                    switch (leftCount) {
                                        case 5:
                                        case 4:
                                            message += "&4";
                                            break;
                                        case 3:
                                            message += "&c";
                                            break;
                                        case 2:
                                            message += "&6";
                                            break;
                                        case 1:
                                            message += "&e";
                                            break;
                                    }
                                    message += leftCount;
                                    titlePlayer(player, message, "&fGame is starting, get ready!", 0, 30, 0);
                                }
                                msgPlayer(player, "&fStarting in &a" + count / 20 + "s");
                            }
                        }
                    }
                    count--;
                }
            }
        }.runTaskTimer(main, 0L, 1L);
    }

    private void loadGame() {
        gameManager.getAvailGames().remove(this);

        // Randomise players evenly to teams algorithm (team-hungry)
        if (randomise) {
            int count = 0, amount = (int) Math.ceil(players.size() / 8f);
            List<Player> players = new ArrayList<>(this.players);
            List<me.thatonerr.bedwars.values.Team> teams = new ArrayList<>(Arrays.asList(me.thatonerr.bedwars.values.Team.values()));
            Collections.shuffle(players);
            Collections.shuffle(teams);
            me.thatonerr.bedwars.values.Team team = teams.remove(0);
            while (!players.isEmpty()) {
                Player player = players.remove(0);
                // Re-populate list if there are more than 8 players and shuffle again to randomise
                if (teams.isEmpty()) {
                    teams.addAll(Arrays.asList(me.thatonerr.bedwars.values.Team.values()));
                    Collections.shuffle(teams);
                }
                // If max players per team is hit, re-draw a team
                if (count == amount) {
                    team = teams.remove(0);
                    count = 0;
                }
                this.teamMap.put(player.getUniqueId(), getGameTeam(team));
                count++;
            }
        }

        // Fill players to actual team from team selector
        Map<UUID, me.thatonerr.bedwars.values.Team> teamVals = new HashMap<>();
        for (UUID uuid : teamMap.keySet()) {
            teamVals.put(uuid, teamMap.get(uuid).getTeam());
        }
        teams.clear();
        teamMap.clear();
        for (me.thatonerr.bedwars.values.Team team : me.thatonerr.bedwars.values.Team.values()) {
            teams.add(new GameTeam(main, this, team));
        }
        // Register GameTeam and GamePlayer for players only (spectators are ignored)
        for (Player player : players) {
            resetPlayer(player);
            GameTeam gameTeam = getGameTeam(teamVals.get(player.getUniqueId()));
            if (gameTeam != null) {
                teamMap.put(player.getUniqueId(), gameTeam);
                gameTeam.addPlayer(player);
            }
        }
        for (GameTeam team : teams) {
            teamUpgradeInv.put(team, GameShop.getUpgradeGUI(team));
            playerMap.putAll(team.getTeamPlayers());
            team.setup();
        }
        for (GameTeam team : teams) {
            // Team-Shared Scoreboard
            Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
            Objective title = board.registerNewObjective("title", "dummy");
            title.setDisplaySlot(DisplaySlot.SIDEBAR);
            title.setDisplayName(color("&e&lBEDWARS"));
            Objective health = board.registerNewObjective("health", "dummy");
            health.setDisplaySlot(DisplaySlot.PLAYER_LIST);
            Objective healthbar = board.registerNewObjective("healthbar", "dummy");
            healthbar.setDisplaySlot(DisplaySlot.BELOW_NAME);
            healthbar.setDisplayName(color("&c&l❤"));
            Team row1 = board.registerNewTeam("row1");
            row1.addEntry(color("&0"));
            Team row2 = board.registerNewTeam("row2");
            row2.addEntry(color("&1"));
            row2.setPrefix(color("&fMap: "));
            row2.setSuffix(color("&a" + world.getName()));
            Team row3 = board.registerNewTeam("row3");
            row3.addEntry(color("&2"));
            row3.setPrefix(color("&fDiamond II"));
            Team row4 = board.registerNewTeam("row4");
            row4.addEntry(color("&3"));
            row4.setPrefix(color("&a" + formatTimer(180)));
            Team row5 = board.registerNewTeam("row5");
            row5.addEntry(color("&4"));
            int row = 5;
            for (GameTeam each : teams) {
                row++;
                Team eachRow = board.registerNewTeam("row" + row);
                eachRow.addEntry(ChatColor.values()[row - 1] + "");
                String name = each.getTeam().getName();
                eachRow.setPrefix(color(name.substring(0, 2) + "&l" + name.charAt(2) + " &f" + decolor(name)));
                if (each.isBed()) {
                    eachRow.setSuffix(color(" &a✓"));
                } else {
                    eachRow.setSuffix(color(" &4✗"));
                }
                if (each == team) eachRow.setSuffix(color(eachRow.getSuffix() + " &7(You)"));
            }
            Team row14 = board.registerNewTeam("row14");
            row14.addEntry(color("&d"));
            Team row15 = board.registerNewTeam("row15");
            row15.addEntry(color("&e"));
            row15.setPrefix(color("&e     That"));
            row15.setSuffix(color("&eOneServer"));
            for (int i = 0; i < board.getTeams().size(); i++) {
                title.getScore(org.bukkit.ChatColor.values()[i] + "").setScore(15 - i);
            }
            for (GameTeam eachTeam : teams) {
                if (eachTeam.getPlayers().isEmpty()) continue;
                String teamName = decolor(eachTeam.getTeam().getName());
                Team prefixTeam = board.registerNewTeam("Prefix" + teamName);
                prefixTeam.setAllowFriendlyFire(false);
                String prefix = eachTeam.getTeam().getName();
                prefixTeam.setPrefix(color(prefix.substring(0, 2) + "&l" + prefix.charAt(2) + " &r" + prefix.substring(0, 2)));
                for (Player player : eachTeam.getPlayers()) {
                    prefixTeam.addEntry(player.getName());
                }
            }
            for (Player player : team.getPlayers()) {
                player.setScoreboard(board);
            }
            for (Player eachPlayer : players) {
                health.getScore(eachPlayer.getName()).setScore(20);
            }
            teamSB.put(team, board);
        }
        for (Location loc : arenaInfo.getDiaGens()) {
            diaGens.add(new DiaGen(loc));
        }
        for (Location loc : arenaInfo.getEmGens()) {
            emGens.add(new EmGen(loc));
        }
        // Actual Load Game Protocols
        for (Player player : players) {
            // Setting player items and status
            GameTeam gameTeam = playerMap.get(player.getUniqueId()).getTeam();
            player.teleport(gameTeam.getTeamInfo().getSpawn());
            player.getInventory().setArmorContents(gameTeam.getTeam().getBaseArmor());
            player.getInventory().setItem(0, makeItem(Material.WOOD_SWORD, 1, 0, true, null));
        }
        arena.setState(ArenaState.INGAME);
        startGame();
    }

    private void startGame() {
        List<Generator> allGens = new ArrayList<>(diaGens);
        allGens.addAll(emGens);
        for (GameTeam team : teams) {
            if (team.getTeamGen() != null) allGens.add(team.getTeamGen());
        }
        task = new BukkitRunnable() {
            int count = 0, dia2 = 100, em2 = 200, dia3 = 300, em3 = 400, bedGone = 500, dm = 600, end = 700;
            List<ItemStack> allItems = new ArrayList<>();

            @Override
            public void run() {
                // Check have basic weapon
                for (GamePlayer gamePlayer : playerMap.values()) {
                    allItems.clear();
                    Player player = gamePlayer.getPlayer();
                    if (gamePlayer.isDead() || player == null) continue;
                    boolean hasSword = false, hasBetterSword = false;
                    allItems.addAll(Arrays.asList(player.getInventory().getContents()));
                    allItems.add(player.getItemOnCursor());
                    for (ItemStack item : allItems) {
                        if (item == null) continue;
                        switch (item.getType()) {
                            case STONE_SWORD:
                            case IRON_SWORD:
                            case DIAMOND_SWORD:
                                hasBetterSword = true;
                            case WOOD_SWORD:
                                hasSword = true;
                                break;
                        }
                    }
                    if (hasBetterSword) player.getInventory().remove(Material.WOOD_SWORD);
                    if (!hasSword) {
                        ItemStack sword = makeItem(Material.WOOD_SWORD, 1, 0, true, null);
                        if (gamePlayer.getTeam().isSharpSword()) sword = enchantItem(sword, Enchantment.DAMAGE_ALL, 1);
                        player.getInventory().addItem(sword);
                    }
                }
                // Time-based events and scoreboard
                if (count % 20 == 0) {
                    int time = count / 20;
                    String eventString = "", eventTime = "";
                    if (time <= dia2) {
                        eventString = "&fDiamond II";
                        eventTime = formatTimer(dia2 - time);
                        if (time == dia2) {
                            for (Generator gen : diaGens) {
                                gen.upgrade();
                            }
                            eventTime = "Upgrading...";
                        }
                    } else if (time <= em2) {
                        eventString = "&fEmerald II";
                        eventTime = formatTimer(em2 - time);
                        if (time == em2) {
                            for (Generator gen : emGens) {
                                gen.upgrade();
                            }
                            eventTime = "Upgrading...";
                        }
                    } else if (time <= dia3) {
                        eventString = "&fDiamond III";
                        eventTime = formatTimer(dia3 - time);
                        if (time == dia3) {
                            for (Generator gen : diaGens) {
                                gen.upgrade();
                            }
                            eventTime = "Upgrading...";
                        }
                    } else if (time <= em3) {
                        eventString = "&fEmerald III";
                        eventTime = formatTimer(em3 - time);
                        if (time == em3) {
                            for (Generator gen : emGens) {
                                gen.upgrade();
                            }
                            eventTime = "Upgrading...";
                        }
                    } else if (time <= bedGone) {
                        eventString = "&cBed Gone";
                        eventTime = formatTimer(bedGone - time);
                        if (time == bedGone) {
                            eventTime = "Destroying...";
                            for (GameTeam team : teams) {
                                int left = 0;
                                for (GamePlayer eachPlayer : team.getTeamPlayers().values()) {
                                    if (!eachPlayer.isDead()) {
                                        left++;
                                    }
                                }
                                for (Scoreboard board : teamSB.values()) {
                                    Team row = board.getTeam("row" + (6 + Arrays.asList(me.thatonerr.bedwars.values.Team.values()).indexOf(team.getTeam())));
                                    if (left > 0) {
                                        row.setSuffix(color(" &e" + left));
                                    } else {
                                        row.setSuffix(color(" &4✗"));
                                    }
                                    if (teamSB.get(team) == board) {
                                        if (left > 0) {
                                            row.setSuffix(color(" &e" + left + " &7(You)"));
                                        } else {
                                            row.setSuffix(color(" &4✗" + " &7(You)"));
                                        }
                                    }
                                }
                            }
                            for (Player player : players) {
                                for (GameTeam team : teams) {
                                    if (team.getPlayers().contains(player))
                                        titlePlayer(player, "&4&lBed Destruction", "&fAll beds are now gone!", 10, 60, 20);
                                    team.setBed(false);
                                    team.checkBed();
                                }
                                msgPlayer(player, "&7", "    &4&lBed Destruction", "  &7All beds have been destroyed!", "&7");
                            }
                        }
                    } else if (time <= dm) {
                        eventString = "&4Deathmatch";
                        eventTime = formatTimer(dm - time);
                        if (time == dm) {
                            eventTime = "Spawning...";

                            // Spawning deathmatch dragons
                            for (GameTeam team : teams) {
                                boolean alive = false;
                                for (GamePlayer player : team.getTeamPlayers().values()) {
                                    if (!player.isDead()) {
                                        alive = true;
                                        break;
                                    }
                                }
                                // Spawn dragons only if the team is alive
                                if (alive) {
                                    world.spawnEntity(arena.getArenaInfo().getSpec(), EntityType.ENDER_DRAGON);
                                    // Spawn extra per dragon buff active
                                    if (team.isDragonBuff())
                                        world.spawnEntity(arena.getArenaInfo().getSpec(), EntityType.ENDER_DRAGON);
                                }

                            }
                        }
                    } else if (time <= end) {
                        eventString = "&bGame End";
                        eventTime = formatTimer(end - time);
                        if (time == end) {
                            endGame(null);
                            cancel();
                            return;
                        }
                    }
                    for (Scoreboard board : teamSB.values()) {
                        board.getTeam("row3").setPrefix(color(eventString));
                        board.getTeam("row4").setPrefix(color("&a" + eventTime));
                    }
                }
                // Health updating and status
                for (Scoreboard board : teamSB.values()) {
                    Objective health = board.getObjective("health"), healthbar = board.getObjective("healthbar");
                    for (GamePlayer gamePlayer : playerMap.values()) {
                        Player player = gamePlayer.getPlayer();
                        if (gamePlayer.isDead() || player == null) continue;
                        int healthAmt = (int) (Math.round(player.getHealth() + ((CraftPlayer) player).getHandle().getAbsorptionHearts()));
                        health.getScore(player.getName()).setScore(healthAmt);
                        healthbar.getScore(player.getName()).setScore(healthAmt);
                    }
                }
                // Checking game win condition
                int alive = 0;
                GameTeam lastAlive = null;
                for (GameTeam team : teams) {
                    if (team.isBed()) {
                        lastAlive = team;
                        alive++;
                    } else {
                        for (GamePlayer player : team.getTeamPlayers().values()) {
                            if ((player.getPlayer() != null && !player.isDead())) {
                                lastAlive = team;
                                alive++;
                            }
                        }
                    }
                }
                if (alive <= 1 || players.isEmpty()) {
                    endGame(lastAlive);
                    cancel();
                    return;
                }
                count++;
                for (Generator gen : allGens) {
                    gen.tick();
                }
            }
        }.runTaskTimer(main, 0L, 1L);
    }

    private void endGame(GameTeam winTeam) {
        for (GamePlayer player : playerMap.values()) {
            GameStats gameStats = player.getGameStats();
            ProfileStats stats = player.getProfile().getStat();
            stats.setKills(stats.getKills() + gameStats.getKills());
            stats.setFinals(stats.getFinals() + gameStats.getFinals());
            stats.setDeaths(stats.getDeaths() + gameStats.getDeaths());
            stats.setBeds(stats.getBeds() + gameStats.getBeds());
            stats.setCoins(stats.getCoins() + gameStats.getKills() * 10 + gameStats.getFinals() * 50 + gameStats.getBeds() * 100);
            if (player.getTeam() == winTeam) stats.setCoins(stats.getCoins() + 200);
        }

        // If there are no winning teams
        if (winTeam == null || players.size() == 0) {
            resetGame();
            return;
        }

        // Printing out winners and top 3 kills
        String winnerStr = "              &7None", first = "&7None", second = "&7None", third = "&7None";
        winnerStr = "     " + winTeam.getTeam().getName().substring(0, 2) + "[" + winTeam.getTeam().getName() + "] ";
        List<Integer> killDesc = new ArrayList<>();
        for (GameTeam team : teams) {
            for (GamePlayer player : team.getTeamPlayers().values()) {
                killDesc.add(player.getGameStats().getKills() + player.getGameStats().getFinals());
            }
        }
        killDesc = new ArrayList<>(new HashSet<>(killDesc));
        killDesc.sort(Collections.reverseOrder());
        // Top 3 kills
        if (killDesc.size() >= 1) {
            int kill = killDesc.remove(0);
            List<String> names = new ArrayList<>();
            for (GamePlayer player : winTeam.getTeamPlayers().values()) {
                if (player.getGameStats().getKills() + player.getGameStats().getFinals() == kill)
                    names.add(player.getProfile().getName());
            }
            first = "";
            for (int i = 0; i < names.size(); i++) {
                first += "&f" + names.get(i);
                if (i < names.size() - 1) {
                    first += "&7, ";
                }
            }
        }
        if (killDesc.size() >= 1) {
            int kill = killDesc.remove(0);
            List<String> names = new ArrayList<>();
            for (GamePlayer player : winTeam.getTeamPlayers().values()) {
                if (player.getGameStats().getKills() + player.getGameStats().getFinals() == kill)
                    names.add(player.getProfile().getName());
            }
            second = "";
            for (int i = 0; i < names.size(); i++) {
                second += "&f" + names.get(i);
                if (i < names.size() - 1) {
                    second += "&7, ";
                }
            }
        }
        if (killDesc.size() >= 1) {
            int kill = killDesc.remove(0);
            List<String> names = new ArrayList<>();
            for (GamePlayer player : winTeam.getTeamPlayers().values()) {
                if (player.getGameStats().getKills() + player.getGameStats().getFinals() == kill)
                    names.add(player.getProfile().getName());
            }
            third = "";
            for (int i = 0; i < names.size(); i++) {
                third += "&f" + names.get(i);
                if (i < names.size() - 1) {
                    third += "&7, ";
                }
            }
        }

        // Winning team
        int count = 1;
        for (GamePlayer player : winTeam.getTeamPlayers().values()) {
            winnerStr += "&f" + player.getProfile().getName();
            if (count < winTeam.getTeamPlayers().values().size()) winnerStr += "&7, ";
        }
        for (Player player : players) {
            msgPlayer(player, "&7====================", "            &6&l&nWinners", "&7", winnerStr, "&7", "            &a&l1st Killer - " + first, "            &e&l2nd Killer - " + second, "            &c&l3rd Killer - " + third, "&7", "&7====================");
        }

        // Sending game stats & VICTORY/DEFEAT subtitle
        task = new BukkitRunnable() {
            int count = 20;

            @Override
            public void run() {
                if (count == 0) {
                    // Ending game after 10 seconds
                    resetGame();
                    cancel();
                    return;
                } else if (count == 10) {
                    // Game Statistics after 5 seconds
                    for (Player player : players) {
                        GameStats stats = playerMap.get(player.getUniqueId()).getGameStats();
                        int kills = stats.getKills(), finals = stats.getFinals(), beds = stats.getBeds();
                        msgPlayer(player, "&8&l====================", "&7", "           &a&l&nGame Stats", "&7", "      &fKills: &a" + kills + " &6(+" + kills * 10 + " Coins)", "  &fFinal Kills: &a" + finals + " &6(+" + finals * 50 + " Coins)", " &fBeds Broken: &a" + beds + " &6(+" + beds * 100 + " Coins)");
                        if (winTeam.getPlayers().contains(player)) {
                            msgPlayer(player, "   &6+200 Coins &7(Win)", "&7", "&6      " + (kills * 10 + finals * 50 + beds * 100 + 200) + "&6 Coins &fEarned ", "&7", "&8&l====================");
                        } else {
                            msgPlayer(player, "&7", "&6      " + (kills * 10 + finals * 50 + beds * 100) + "&6 Coins &fEarned ", "&7", "&8&l====================");
                        }
                    }
                }
                for (Player player : players) {
                    if (playerMap.get(player.getUniqueId()).getTeam() == winTeam) {
                        titlePlayer(player, "&6&lVICTORY", "&7You were the last team alive!", 0, 30, 20);
                    } else {
                        titlePlayer(player, "&c&lDEFEAT", "&7You didn't win this time round", 0, 30, 20);
                    }
                }
                count--;
            }
        }.runTaskTimer(main, 0L, 10L);
    }

    private void resetGame() {
        if (task != null) task.cancel();
        // Remove all references of this game to prevent rejoining a finished game
        for (Profile profile : profileManager.getProfiles().values()) {
            if (profile.getGame() == this) profile.setGame(null);
        }
        gameManager.getAllGames().remove(arena);
        // Clear all generators
        for (Generator gen : diaGens) {
            gen.reset();
        }
        for (Generator gen : emGens) {
            gen.reset();
        }
        for (GameTeam team : teams) {
            team.reset();
        }
        // Teleport players out before unloading world
        for (Player player : world.getPlayers()) {
            resetPlayer(player);
            player.teleport(Bukkit.getWorld("world").getSpawnLocation());
        }
        arena.resetWorld();
    }

    public Scoreboard getBoard() {
        return board;
    }

    public Arena getArena() {
        return arena;
    }

    public Map<UUID, GamePlayer> getPlayerMap() {
        return playerMap;
    }

    public Inventory getTeamSelectorInv() {
        return teamSelectorInv;
    }

    public List<GameTeam> getTeams() {
        return teams;
    }

    public Map<UUID, GameTeam> getTeamMap() {
        return teamMap;
    }

    public Map<GameTeam, Scoreboard> getTeamSB() {
        return teamSB;
    }

    public GameTeam getGameTeam(me.thatonerr.bedwars.values.Team team) {
        for (GameTeam eachTeam : teams) {
            if (eachTeam.getTeam() == team) return eachTeam;
        }
        return null;
    }

    public List<Block> getPlacedBlocks() {
        return placedBlocks;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Map<GameTeam, Inventory> getTeamUpgradeInv() {
        return teamUpgradeInv;
    }

    public Map<UUID, BukkitTask> getInvisTasks() {
        return invisTasks;
    }

    public Map<UUID, BukkitTask> getMilkTasks() {
        return milkTasks;
    }

    public boolean isRandomise() {
        return randomise;
    }

    public void setRandomise(boolean randomise) {
        this.randomise = randomise;
    }

}
