package me.thatonerr.bedwars.listeners;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.cosmetics.projectile.ProjectileTrail;
import me.thatonerr.bedwars.framework.Bound;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.arena.Arena;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.profile.Profile;
import me.thatonerr.bedwars.shop.GameShop;
import net.citizensnpcs.api.CitizensAPI;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.*;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_8_R3.scoreboard.CraftScoreboard;
import org.bukkit.entity.*;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static me.thatonerr.bedwars.Utils.*;

public class ClickListener implements Listener {

    private Main main;
    private ProfileManager profileManager;

    public ClickListener(Main main) {
        this.main = main;
        profileManager = main.getProfileManager();
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null) return;
        ItemStack item = event.getItem();
        Action action = event.getAction();
        if (item == null) return;
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            String name = item.getItemMeta().getDisplayName();
            Material type = item.getType();
            // Team Selector
            if (name.equals(color("&eTeam Selector")) && (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK)) {
                game.updateTeamSelector();
                player.openInventory(game.getTeamSelectorInv());
            }
            // Fireball Fire Charge
            else if (name.equals(color("&fFireball")) && type == Material.FIREBALL && (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK)) {
                int amount = item.getAmount();
                if (amount > 1) {
                    item.setAmount(amount - 1);
                    player.setItemInHand(item);
                } else {
                    player.setItemInHand(null);
                }
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 0, 2 * 20));
                Fireball fireball = player.launchProjectile(Fireball.class);
                fireball.setVelocity(player.getLocation().getDirection().normalize());
                fireball.setYield(3f);
            }
            // Team Golem
            else if (name.equals(color("&fDream Defender"))) {
                event.setCancelled(true);
                GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
                if (gamePlayer == null) return;
                int amount = item.getAmount();
                if (amount > 0) {
                    item.setAmount(amount - 1);
                    player.setItemInHand(item);
                } else {
                    player.setItemInHand(null);
                }
                IronGolem golem = (IronGolem) player.getWorld().spawnEntity(player.getLocation(), EntityType.IRON_GOLEM);
                String golemName = gamePlayer.getTeam().getTeam().getName().substring(0, 2) + "Dream Defender &7(";
                golem.setCustomNameVisible(true);
                golem.setCustomName(color(golemName));
                // Team Golem Algorithm
                new BukkitRunnable() {
                    int count = 300 * 20;
                    GamePlayer target = null;
                    List<UUID> ownTeam = new ArrayList<>(gamePlayer.getTeam().getTeamPlayers().keySet());

                    @Override
                    public void run() {
                        if (golem.isDead() || !golem.isValid() || count == 0) {
                            if (count == 0) {
                                golem.remove();
                            }
                            cancel();
                            return;
                        }
                        List<Entity> nearby = golem.getNearbyEntities(15, 15, 15);
                        // If target is own tema, is killed or is out of range, reset.
                        if ((golem.getTarget() != null && ownTeam.contains(golem.getTarget().getUniqueId())) || (target != null && (!nearby.contains(target.getPlayer()) || target.isDead()))) {
                            target = null;
                            golem.setTarget(null);
                        }
                        if (target == null) {
                            for (Entity entity : nearby) {
                                if (ownTeam.contains(entity.getUniqueId()) || !(entity instanceof Player)) continue;
                                Player other = (Player) entity;
                                GamePlayer otherPlayer = game.getPlayerMap().get(other.getUniqueId());
                                if (otherPlayer != null && !otherPlayer.isDead() && otherPlayer.getTeam() != gamePlayer.getTeam()) {
                                    golem.setTarget(other);
                                    target = otherPlayer;
                                }
                            }
                        }
                        if (count % 4 == 0) golem.setCustomName(color(golemName + (int) Math.ceil(count / 4f) + "s)"));
                        count--;
                    }
                }.runTaskTimer(main, 0L, 1L);
            }
        }
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();
        if (!CitizensAPI.getNPCRegistry().isNPC(entity)) return;
        String name = entity.getName();
        // Opening shop
        if (name.contains("ShopNPC")) {
            Game game = profileManager.getProfile(player.getUniqueId()).getGame();
            // Spectator
            if (game == null || !game.getPlayerMap().containsKey(player.getUniqueId())) {
                player.performCommand("shop");
            } else {
                // Game Player
                player.openInventory(GameShop.getShopGUI(0, game.getPlayerMap().get(player.getUniqueId()), player));
            }
        } else if (name.contains("TeamNPC")) {
            Game game = profileManager.getProfile(player.getUniqueId()).getGame();
            // Spectator
            if (game == null || !game.getPlayerMap().containsKey(player.getUniqueId())) return;
            // Game Player
            player.openInventory(game.getTeamUpgradeInv().get(game.getPlayerMap().get(player.getUniqueId()).getTeam()));
        }
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        ItemStack item = event.getItem();
        if (game == null || !game.getPlayerMap().containsKey(player.getUniqueId()) || item == null) return;
        if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;
        String name = item.getItemMeta().getDisplayName();
        GameTeam team = game.getTeamMap().get(player.getUniqueId());
        if (name.contains(color("&fPotion of"))) {
            int slot = player.getInventory().getHeldItemSlot();
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.getInventory().setItem(slot, null);
                }
            }.runTaskLater(main, 1L);
        }
        if (name.equals(color("&fMagic Milk"))) {
            int slot = player.getInventory().getHeldItemSlot();
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.getInventory().setItem(slot, null);
                }
            }.runTaskLater(main, 1L);
            BukkitTask task = game.getMilkTasks().get(player.getUniqueId());
            if (task != null) task.cancel();
            game.getMilkTasks().put(player.getUniqueId(), new BukkitRunnable() {
                @Override
                public void run() {
                    game.getMilkTasks().remove(player.getUniqueId());
                    cancel();
                }
            }.runTaskLater(main, 30 * 20L));
            msgPlayer(player, "&aYou are now immune to traps for 30s!");
        } else if (name.equals(color("&fPotion of Invisibility &7(30s)"))) {
            BukkitTask task = game.getInvisTasks().get(player.getUniqueId());
            if (task != null) task.cancel();
            for (Player eachPlayer : game.getPlayers()) {
                if (game.getTeamMap().get(eachPlayer.getUniqueId()) == team || eachPlayer == player) continue;
                PlayerConnection connection = ((CraftPlayer) eachPlayer).getHandle().playerConnection;
                PacketPlayOutEntityEquipment packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 4, null);
                connection.sendPacket(packet);
                packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 3, null);
                connection.sendPacket(packet);
                packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 2, null);
                connection.sendPacket(packet);
                packet = new PacketPlayOutEntityEquipment(player.getEntityId(), 1, null);
                connection.sendPacket(packet);

                // Remove Nametag
                ScoreboardTeam nmsTeam = new ScoreboardTeam(((CraftScoreboard) Bukkit.getScoreboardManager().getMainScoreboard()).getHandle(), eachPlayer.getName());
                String prefix = team.getTeam().getName();
                nmsTeam.setPrefix(color(prefix.substring(0, 2) + "&l" + prefix.charAt(2) + " &r" + prefix.substring(0, 2)));

                nmsTeam.setNameTagVisibility(ScoreboardTeamBase.EnumNameTagVisibility.NEVER);

                ArrayList<String> playerToAdd = new ArrayList<>();

                playerToAdd.add(player.getName());

                connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, 1));
                connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, 0));
                connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, playerToAdd, 3));
            }
            game.getInvisTasks().put(player.getUniqueId(), new BukkitRunnable() {
                @Override
                public void run() {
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

                        // Show Nametag again
                        ScoreboardTeam nmsTeam = new ScoreboardTeam(((CraftScoreboard) Bukkit.getScoreboardManager().getMainScoreboard()).getHandle(), eachPlayer.getName());
                        String prefix = team.getTeam().getName();
                        nmsTeam.setPrefix(color(prefix.substring(0, 2) + "&l" + prefix.charAt(2) + " &r" + prefix.substring(0, 2)));

                        nmsTeam.setNameTagVisibility(ScoreboardTeamBase.EnumNameTagVisibility.ALWAYS);

                        ArrayList<String> playerToAdd = new ArrayList<>();

                        playerToAdd.add(player.getName());

                        connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, 1));
                        connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, 0));
                        connection.sendPacket(new PacketPlayOutScoreboardTeam(nmsTeam, playerToAdd, 3));
                    }
                    game.getInvisTasks().remove(player.getUniqueId());
                    cancel();
                }
            }.runTaskLater(main, 30 * 20L));
        }
    }

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent event) {
        Projectile entity = event.getEntity();
        if (!(entity.getShooter() instanceof Player)) return;
        Player player = (Player) entity.getShooter();
        Profile profile = profileManager.getProfile(player.getUniqueId());
        Game game = profile.getGame();

        // Debug trails here
        if (!(entity instanceof Fireball)) {
            ProjectileTrail trail = profile.getCosmetics().getCurProjTrail();
            if (trail != null) trail.doTrailTask(main, entity);
        }

        if (game == null || game.getArena() == null) return;
        GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
        if (gamePlayer == null) return;
        ItemStack item = player.getInventory().getItemInHand();
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;
        String name = item.getItemMeta().getDisplayName();
        switch (event.getEntityType()) {
            case EGG:
                if (!name.equals(color("&fBridge Egg"))) return;
                List<Location> locs = new ArrayList<>();
                Bound arenaBound = game.getArena().getArenaInfo().getArenaBound();
                // First runnable handles egg removal and path saving
                new BukkitRunnable() {
                    int count = 0;

                    @Override
                    public void run() {
                        if (entity.isDead() || entity.isOnGround() || !entity.isValid() || count == 40) {
                            cancel();
                            return;
                        }
                        count++;
                        locs.add(entity.getLocation().clone().add(0, -1, 0));
                    }
                }.runTaskTimer(main, 3L, 1L);
                // Second runnable makes a 9x9 around the original block with a radius of 0.5 to ensure a wider path. Is slightly delayed so the blocks do not swallow the egg
                new BukkitRunnable() {
                    boolean started = false;

                    @Override
                    public void run() {
                        if (((entity.isDead() || entity.isOnGround() || !entity.isValid()) && !started) || locs.isEmpty()) {
                            cancel();
                            return;
                        }
                        started = true;
                        Location loc = locs.remove(0);
                        if (!arenaBound.isWithinBound(loc)) return;
                        double x = loc.getX(), y = loc.getY(), z = loc.getZ();
                        World world = loc.getWorld();
                        for (double xOffset = -0.5; xOffset <= 0.5; xOffset += 0.5) {
                            for (double zOffset = -0.5; zOffset <= 0.5; zOffset += 0.5) {
                                Block block = world.getBlockAt((int) (x + xOffset), (int) y, (int) (z + zOffset));
                                // Can only replace empty blocks
                                if (block.getType() != Material.AIR) continue;
                                boolean isWithinBounds = false;
                                // Cannot enter arena safezones
                                for (GameTeam team : game.getTeams()) {
                                    if (team.getTeamInfo().getSafeBound().isWithinBound(block.getLocation())) {
                                        isWithinBounds = true;
                                        break;
                                    }
                                }
                                if (isWithinBounds) continue;
                                // Set wool block and change the wool color to the team color
                                block.setType(Material.WOOL);
                                block.setData((byte) gamePlayer.getTeam().getTeam().getBaseWool().getDurability());
                                game.getPlacedBlocks().add(block);

                            }
                        }
                        loc.getWorld().playSound(loc, Sound.CHICKEN_EGG_POP, 1f, 1.2f);
                    }
                }.runTaskTimer(main, 9L, 1L);
                break;
            case SNOWBALL:
                if (!name.equals(color("&fSilverfish Egg"))) return;
                List<UUID> ownTeam = new ArrayList<>(gamePlayer.getTeam().getTeamPlayers().keySet());
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (entity.isDead()) {
                            Silverfish fish = (Silverfish) player.getWorld().spawnEntity(entity.getLocation().clone().add(0, 1, 0), EntityType.SILVERFISH);
                            String fishName = gamePlayer.getTeam().getTeam().getName().substring(0, 2) + "Silverfish &7(";
                            fish.setCustomNameVisible(true);
                            fish.setCustomName(color(fishName));
                            // Team Silverfish Algorithm
                            new BukkitRunnable() {
                                int count = 15 * 20;
                                GamePlayer target = null;

                                @Override
                                public void run() {
                                    if (fish.isDead() || !fish.isValid() || count == 0) {
                                        if (count == 0) {
                                            fish.remove();
                                        }
                                        cancel();
                                        return;
                                    }
                                    List<Entity> nearby = fish.getNearbyEntities(15, 15, 15);
                                    // If target own team, is killed or is out of range, reset.
                                    if ((fish.getTarget() != null && ownTeam.contains(fish.getTarget().getUniqueId())) || (target != null && (!nearby.contains(target.getPlayer()) || target.isDead()))) {
                                        target = null;
                                        fish.setTarget(null);
                                    }
                                    if (target == null) {
                                        for (Entity entity : nearby) {
                                            if (ownTeam.contains(entity.getUniqueId()) || !(entity instanceof Player)) continue;
                                            Player other = (Player) entity;
                                            GamePlayer otherPlayer = game.getPlayerMap().get(other.getUniqueId());
                                            if (otherPlayer != null && !otherPlayer.isDead() && otherPlayer.getTeam() != gamePlayer.getTeam()) {
                                                fish.setTarget(other);
                                                target = otherPlayer;
                                            }
                                        }
                                    }
                                    if (count % 4 == 0) {
                                        fish.setCustomNameVisible(true);
                                        fish.setCustomName(color(fishName + (int) Math.ceil(count / 4f) + "s)"));
                                    }
                                    count--;
                                }
                            }.runTaskTimer(main, 0L, 1L);
                            cancel();
                        }
                        if (!entity.isValid() || entity.isDead()) cancel();
                    }
                }.runTaskTimer(main, 0L, 1L);
                break;
        }
    }

}
