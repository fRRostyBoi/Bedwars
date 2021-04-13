package me.thatonerr.bedwars.listeners;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Bound;
import me.thatonerr.bedwars.framework.arena.TeamInfo;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.managers.GameManager;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.shop.GameShop;
import me.thatonerr.bedwars.values.Team;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityCreatePortalEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.Ladder;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import static me.thatonerr.bedwars.Utils.*;

public class BlockListener implements Listener {

    private Main main;
    private ProfileManager profileManager;
    private GameManager gameManager;

    public BlockListener(Main main) {
        this.main = main;
        profileManager = main.getProfileManager();
        gameManager = main.getGameManager();
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location toLoc = event.getTo(), fromLoc = event.getFrom();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null || !game.getPlayerMap().containsKey(player.getUniqueId())) return;
        GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
        GameTeam team = gamePlayer.getTeam();
        if (gamePlayer.isDead()) return;
        // Own team Heal Pool check
        if (team.isHealPool()) {
            Bound bound = team.getTeamInfo().getEffectBound();
            // Walking into base
            if (bound.isWithinBound(toLoc) && !bound.isWithinBound(fromLoc)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0, true), true);
            }
            // Walking out of base
            else if (bound.isWithinBound(fromLoc) && !bound.isWithinBound(toLoc)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 0, 0, true), true);
            }
        }
        // Other team traps
        if (!game.getMilkTasks().containsKey(player.getUniqueId())) {
            for (GameTeam eachTeam : game.getTeams()) {
                if (eachTeam == team || eachTeam.getTraps().isEmpty() || !eachTeam.getTeamInfo().getEffectBound().isWithinBound(fromLoc))
                    continue;
                for (int type : eachTeam.getTraps()) {
                    switch (type) {
                        case 1:
                            // Blindness trap
                            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 6 * 20, 0, true));
                            break;
                        case 2:
                            // Miner Fatigue trap
                            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, 6 * 20, 0, true));
                            break;
                        case 3:
                            // Alarm trap
                            if (game.getInvisTasks().containsKey(player.getUniqueId()))
                                game.getInvisTasks().remove(player.getUniqueId()).cancel();
                            player.removePotionEffect(PotionEffectType.INVISIBILITY);
                            for (Player eachPlayer : game.getPlayers()) {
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
                            }
                            break;
                    }
                }
                if (!eachTeam.getTraps().isEmpty()) {
                    for (Player eachPlayer : eachTeam.getPlayers()) {
                        if (!eachTeam.isBed() && game.getPlayerMap().get(eachPlayer.getUniqueId()).isDead()) continue;
                        titlePlayer(eachPlayer, "&c&lTrap Triggered!", "&7An intruder is in your base!", 5, 50, 5);
                    }
                }
                eachTeam.getTraps().clear();
                Inventory inv = game.getTeamUpgradeInv().get(eachTeam);
                inv.setItem(21, GameShop.getUpgradeItem(eachTeam, 21));
                inv.setItem(22, GameShop.getUpgradeItem(eachTeam, 22));
                inv.setItem(23, GameShop.getUpgradeItem(eachTeam, 23));
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        // If game doesn't exist or player is a spectator then return
        if (game == null || (game.getPlayerMap().containsKey(player.getUniqueId()) && game.getPlayerMap().get(player.getUniqueId()).getPlayer() == null) || game.getArena() == null)
            return;
        switch (game.getArena().getState()) {
            case WAITING:
            case STARTING:
                event.setCancelled(true);
                return;
        }
        ItemStack item = event.getItemInHand();
        Location loc = event.getBlock().getLocation();
        // Placing blocks outside arena bounds
        if (!game.getArena().getArenaInfo().getArenaBound().isWithinBound(loc)) {
            event.setCancelled(true);
            msgPlayer(player, "&cYou can't place blocks here");
            return;
        }
        // Placing blocks in team-based safe area
        for (GameTeam team : game.getTeams()) {
            if (team.getTeamInfo().getSafeBound().isWithinBound(loc)) {
                event.setCancelled(true);
                msgPlayer(player, "&cYou can't place blocks here");
                return;
            }
        }
        // Special placeable items
        switch (item.getType()) {
            case TNT:
                event.setCancelled(true);
                int amount = item.getAmount();
                if (amount > 1) {
                    item.setAmount(amount - 1);
                } else {
                    player.setItemInHand(null);
                }
                TNTPrimed tnt = (TNTPrimed) player.getWorld().spawnEntity(loc.clone().add(0.5, 0, 0.5), EntityType.PRIMED_TNT);
                tnt.setFuseTicks(60);
                double velX = Math.random() / 30, velY = Math.random() / 25, velZ = Math.random() / 30;
                if (Math.random() >= 0.5) velX *= -1f;
                if (Math.random() >= 0.5) velZ *= -1f;
                tnt.setVelocity(new Vector(velX, velY, velZ));
                tnt.setYield(4f);
                return;
            case CHEST:
                if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName() || !item.getItemMeta().getDisplayName().equals(color("&fPop-up Tower")))
                    return;
                event.setCancelled(true);
                amount = item.getAmount();
                if (amount > 1) {
                    item.setAmount(amount - 1);
                } else {
                    player.setItemInHand(null);
                }
                doPopupTower(game, loc, game.getTeamMap().get(player.getUniqueId()).getTeam(), event);
        }
        // Adding placed blocks - can only break placed blocks in game (except some cases like bed)
        // TODO May need to filter special blocks (like tnt, water bucket etc that can be placed on again)
        game.getPlacedBlocks().add(event.getBlock());
    }

    // Making a Popup Tower programmatically, instead of with config/schematics because I'm stupid :')
    private void doPopupTower(Game game, Location loc, Team team, BlockPlaceEvent event) {
        Player player = event.getPlayer();
        BlockFace playerFace = BlockFace.NORTH;
        float yaw = player.getLocation().getYaw();
        if (yaw > 180) yaw -= 360;
        if (yaw <= -135 && yaw >= 135) {
            playerFace = BlockFace.NORTH;
        } else if (yaw <= -45 && yaw >= -135) {
            playerFace = BlockFace.EAST;
        } else if (yaw <= 45 && yaw >= -45) {
            playerFace = BlockFace.SOUTH;
        } else if (yaw <= 135 && yaw >= 45) {
            playerFace = BlockFace.WEST;
        }

        Location entranceBottom = loc.getBlock().getRelative(playerFace.getOppositeFace()).getRelative(playerFace.getOppositeFace()).getLocation(), ladderLoc = loc.getBlock().getRelative(playerFace.getOppositeFace()).getLocation();
        int entX = entranceBottom.getBlockX(), entZ = entranceBottom.getBlockZ(), ladderX = ladderLoc.getBlockX(), ladderZ = ladderLoc.getBlockZ();
        List<Entry<Location, Material>> blocks = new ArrayList<>();
        List<Block> placed = game.getPlacedBlocks();
        for (int y = 0; y <= 6; y++) {
            // First 4 floors don't need 5x5, only 3x3
            if (y < 4) {
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        int absX = Math.abs(x), absZ = Math.abs(z);
                        Location location = loc.clone().add(x, y, z);
                        // Add a ladder
                        if (ladderX == location.getBlockX() && ladderZ == location.getBlockZ()) {
                            blocks.add(new AbstractMap.SimpleEntry<>(location, Material.LADDER));
                        }
                        // Otherwise just add regular blocks
                        else if (absX == 2 || absZ == 2 || absX == 0 && absZ == 0) {
                            if (y < 2 && entX == location.getBlockX() && entZ == location.getBlockZ()) continue;
                            blocks.add(new AbstractMap.SimpleEntry<>(location, team.getBaseWool().getType()));
                        }
                    }
                }
            }
            // Top ladder floor
            else if (y == 4) {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        int absX = Math.abs(x), absZ = Math.abs(z);
                        Location location = loc.clone().add(x, y, z);
                        // Outer Rim Pattern
                        if (absX == 3 || absZ == 3) {
                            if (absX % 2 != 0 && absZ % 2 != 0) continue;
                        } else if (ladderX == location.getBlockX() && ladderZ == location.getBlockZ()) {
                            blocks.add(new AbstractMap.SimpleEntry<>(location, Material.LADDER));
                            continue;
                        }
                        blocks.add(new AbstractMap.SimpleEntry<>(location, team.getBaseWool().getType()));
                    }
                }
            }
            // Last Second Rim
            else if (y == 5) {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        int absX = Math.abs(x), absZ = Math.abs(z);
                        Location location = loc.clone().add(x, y, z);
                        // Outer Rim Pattern
                        if (absX != 3 && absZ != 3) continue;
                        blocks.add(new AbstractMap.SimpleEntry<>(location, team.getBaseWool().getType()));
                    }
                }
            }
            // Last Layer Pattern
            else {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        int absX = Math.abs(x), absZ = Math.abs(z);
                        Location location = loc.clone().add(x, y, z);
                        // No Filling the inside
                        if (absX != 3 && absZ != 3) continue;
                        // Outer Rim Pattern
                        if (absX % 2 != 0 && absZ % 2 != 0) continue;
                        blocks.add(new AbstractMap.SimpleEntry<>(location, team.getBaseWool().getType()));
                    }
                }
            }
        }

        BlockFace face = playerFace;
        Bound arenaBound = game.getArena().getArenaInfo().getArenaBound();
        new BukkitRunnable() {
            @Override
            public void run() {
                int i = 0;
                while (i < 2) {
                    if (blocks.isEmpty()) {
                        cancel();
                        return;
                    }
                    Entry<Location, Material> entry = blocks.remove(0);
                    Location loc = entry.getKey();
                    if (!arenaBound.isWithinBound(loc)) return;
                    if (loc.getBlock().getType() != Material.AIR) return;
                    for (GameTeam team : game.getTeams()) {
                        if (team.getTeamInfo().getSafeBound().isWithinBound(loc)) return;
                    }
                    BlockState state = loc.getBlock().getState();
                    if (entry.getValue() == Material.LADDER) {
                        state.setType(entry.getValue());
                        Ladder ladder = (Ladder) state.getData();
                        ladder.setFacingDirection(face);
                    } else {
                        state.setType(Material.WOOL);
                        state.update(true, false);
                        state.setData(team.getBaseWool().getData());
//                        state.setData(Team.values()[(int) (Math.random() * Team.values().length)].getBaseWool().getData());
                    }
                    state.update(true, false);
                    placed.add(loc.getBlock());
                    loc.getWorld().playSound(loc, Sound.CHICKEN_EGG_POP, 1f, 0.8f);
                    i++;
                }
            }
        }.runTaskTimer(main, 3L, 1L);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        // If game doesn't exist or player is a spectator then return
        if (game == null || (game.getPlayerMap().containsKey(player.getUniqueId()) && game.getPlayerMap().get(player.getUniqueId()).getPlayer() == null) || game.getArena() == null)
            return;
        switch (game.getArena().getState()) {
            case WAITING:
            case STARTING:
                event.setCancelled(true);
                return;
        }
        Location loc = event.getBlock().getLocation();
        // Breaking blocks outside arena bounds
        if (!game.getArena().getArenaInfo().getArenaBound().isWithinBound(loc)) {
            event.setCancelled(true);
            msgPlayer(player, "&cYou can't place blocks here");
            return;
        }
        // Special block breaking (like bed)
        switch (event.getBlock().getType()) {
            case BED_BLOCK:
                // Prevent spectators from breaking bed
                if (!game.getPlayerMap().containsKey(player.getUniqueId())) break;
                for (GameTeam team : game.getTeams()) {
                    TeamInfo info = team.getTeamInfo();
                    if (isSameCoords(loc, info.getBedTop()) || isSameCoords(loc, info.getBedBottom())) {
                        event.setCancelled(true);
                        if (team == game.getPlayerMap().get(player.getUniqueId()).getTeam()) {
                            msgPlayer(player, "&cYou can't break your own bed!");
                        } else {
                            game.destroyBed(team, player);
                        }
                        return;
                    }
                }
                break;
        }
        // Breaking non-game-placed blocks
        if (!game.getPlacedBlocks().contains(event.getBlock())) {
            event.setCancelled(true);
            return;
        }
        // Remove block from list of placed block locations
        game.getPlacedBlocks().remove(event.getBlock());
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        World world = event.getLocation().getWorld();
        Game game = null;
        for (Game each : gameManager.getAllGames().values()) {
            if (each.getArena().getWorld() == world) {
                game = each;
                break;
            }
        }
        // If TNT/Fireball/Ender Dragon explodes during a game in that world, then proceed.
        // EnderDragon can explode everything
        if (game == null || event.getEntityType() == EntityType.ENDER_DRAGON) return;
        List<Block> immune = new ArrayList<>(), placed = game.getPlacedBlocks();
        for (Block block : event.blockList()) {
            if (block.getType() == Material.STAINED_GLASS || block.getType() == Material.GLASS || (event.getEntityType() == EntityType.FIREBALL && block.getType() == Material.ENDER_STONE) || block.getType() == Material.BED_BLOCK || block.getType() == Material.BED || !placed.contains(block))
                immune.add(block);
        }
        // Immune blocks and non-placed blocks cannot be exploded and are removed here
        event.blockList().removeAll(immune);
    }

    @EventHandler
    public void onPortalCreate(EntityCreatePortalEvent event) {
        World world = event.getEntity().getWorld();
        Game game = null;
        for (Game each : gameManager.getAllGames().values()) {
            if (each.getArena().getWorld() == world) {
                game = each;
                break;
            }
        }
        // If ender portal or nether portal created in a game, cancel it.
        if (game == null) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        Player player = (Player) event.getEntity();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        // If game doesn't exist or player is a spectator then return
        if (game == null || (!game.getPlayerMap().containsKey(player.getUniqueId()) && !game.getPlayers().contains(player))) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        if (profileManager.getProfile(player.getUniqueId()) == null || profileManager.getProfile(player.getUniqueId()).getGame() == null)
            return;
        switch (event.getCause()) {
            case ENDER_PEARL:
                event.setCancelled(true);
                player.teleport(event.getTo());
                event.getFrom().getWorld().playSound(event.getFrom(), Sound.ENDERMAN_TELEPORT, 0.4f, 1f);
                event.getTo().getWorld().playSound(event.getTo(), Sound.ENDERMAN_TELEPORT, 0.4f, 1f);
                break;
        }
    }

    @EventHandler
    public void onBucket(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        // If game doesn't exist or player is a spectator then return
        if (game == null) return;
        switch (game.getArena().getState()) {
            case WAITING:
            case STARTING:
                event.setCancelled(true);
                return;
        }
        if (event.getBucket() == Material.WATER_BUCKET) {
            int slot = player.getInventory().getHeldItemSlot();
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.getInventory().setItem(slot, null);
                }
            }.runTaskLater(main, 1L);
        }
    }

}
