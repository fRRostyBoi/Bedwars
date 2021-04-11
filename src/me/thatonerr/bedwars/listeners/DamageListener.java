package me.thatonerr.bedwars.listeners;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.managers.ProfileManager;
import net.citizensnpcs.api.CitizensAPI;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_8_R3.scoreboard.CraftScoreboard;
import org.bukkit.entity.*;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

import java.text.DecimalFormat;
import java.util.ArrayList;

import static me.thatonerr.bedwars.Utils.msgPlayer;

public class DamageListener implements Listener {

    private ProfileManager profileManager;
    private DecimalFormat healthFormatter = new DecimalFormat("#0.#");

    public DamageListener(Main main) {
        profileManager = main.getProfileManager();
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (CitizensAPI.getNPCRegistry().isNPC(entity)) {
            event.setCancelled(true);
            return;
        }
        if (entity.getType() != EntityType.PLAYER) return;
        Player player = (Player) entity;
        // Filtering out spectators / NPCs
        if (profileManager.getProfile(player.getUniqueId()) == null) return;
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null) return;
        switch (game.getArena().getState()) {
            case WAITING:
            case STARTING:
            case ENDING:
                event.setCancelled(true);
                return;
        }
        GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
        if (event instanceof EntityDamageByEntityEvent || gamePlayer == null || gamePlayer.isDead()) return;
        switch (event.getCause()) {
            case VOID:
                event.setCancelled(true);
                game.playerDeath(player, null, gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName() + " &7fell into void", event.getCause());
                return;
        }
        // If player is not a game player OR he did not die, do nothing.
        if (event.getFinalDamage() < player.getHealth() + ((CraftPlayer) player).getHandle().getAbsorptionHearts())
            return;
        event.setCancelled(true);
        String msg = gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName();
        switch (event.getCause()) {
            case ENTITY_EXPLOSION:
            case BLOCK_EXPLOSION:
                msg += " &7exploded";
            case FIRE:
            case FIRE_TICK:
                msg += " &7burnt to a crisp";
                break;
            case VOID:
                msg += " &7fell into the void";
                break;
            case FALL:
                msg += " &7hit the ground too hard";
                break;
            default:
                msg += " &7died";
        }
        game.playerDeath(player, null, msg, event.getCause());
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        Entity entity = event.getEntity(), damagerEntity = event.getDamager();
        if (CitizensAPI.getNPCRegistry().isNPC(entity)) {
            event.setCancelled(true);
            return;
        }
        if (damagerEntity instanceof Explosive) handleExplosion(entity, damagerEntity, event);
        if (entity.getType() != EntityType.PLAYER) return;
        Player player = (Player) entity;
        // Filtering out spectators / NPCs
        if (profileManager.getProfile(player.getUniqueId()) == null) return;
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null) return;
        GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
        if (gamePlayer == null || gamePlayer.isDead()) return;
        if (game.getInvisTasks().containsKey(player.getUniqueId())) {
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
            game.getInvisTasks().remove(player.getUniqueId()).cancel();
        }
        double healthLeft = player.getHealth() + ((CraftPlayer) player).getHandle().getAbsorptionHearts() - event.getFinalDamage();
        // Do projectile (non-explosive) health return message
        if ((damagerEntity instanceof Projectile) && !(damagerEntity instanceof Fireball) && healthLeft > 0) {
            ProjectileSource source = ((Projectile) damagerEntity).getShooter();
            if (source instanceof Player) {
                Player damager = (Player) source;
                msgPlayer(damager, gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName() + " &7is on &c" + healthFormatter.format(healthLeft) + "❤");
            }
        }
        // Explosives damage reduction
        switch (event.getCause()) {
            case VOID:
                event.setCancelled(true);
                game.playerDeath(player, damagerEntity, gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName() + " &7was knocked into the void by " + getDamagerName(game, damagerEntity), event.getCause());
                return;
        }
        // If player did not die, don't load kill messages (obviously lmao).
        if (healthLeft > 0) return;
        String msg = gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName();
        event.setCancelled(true);
        switch (event.getCause()) {
            case PROJECTILE:
                ProjectileSource source = ((Projectile) damagerEntity).getShooter();
                if (source instanceof Entity) {
                    damagerEntity = (Entity) source;
                    if (!(damagerEntity instanceof Fireball)) {
                        msg += " &7was shot by " + getDamagerName(game, damagerEntity);
                    } else {
                        msg += " &7was blown up by " + getDamagerName(game, damagerEntity);
                    }
                } else {
                    if (!(damagerEntity instanceof Fireball)) {
                        msg += " &7was shot";
                    } else {
                        msg += " &7was blown up";
                    }
                }
                break;
            case ENTITY_EXPLOSION:
            case BLOCK_EXPLOSION:
                msg += " &7was blown up by " + getDamagerName(game, damagerEntity);
                break;
            case FIRE:
            case FIRE_TICK:
                msg += " &7burnt to a crisp while fighting " + getDamagerName(game, damagerEntity);
                break;
            case VOID:
                msg += " &7fell into the void while fighting " + getDamagerName(game, damagerEntity);
                break;
            case FALL:
                msg += " &7fell from a height while fighting " + getDamagerName(game, damagerEntity);
                break;
            default:
                msg += " &7was killed by " + getDamagerName(game, damagerEntity);
        }
        game.playerDeath(player, damagerEntity, msg, event.getCause());
    }

    private void handleExplosion(Entity entity, Entity explosive, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 0.1);
        double distance = entity.getLocation().distance(explosive.getLocation());
        Vector velocity = entity.getLocation().subtract(explosive.getLocation()).toVector().multiply((10 - distance) * Game.BLAST_MULTIPLIER).add(entity.getVelocity());
        entity.setVelocity(velocity);
    }

    // Get the damager entity's name. If it's player, try to get the team (if it's not spectator).
    // If it's projectile, check the player and try to get team too. If not, just return the pure name.
    public String getDamagerName(Game game, Entity entity) {
        if (entity instanceof Player) {
            Player player = (Player) entity;
            GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
            if (gamePlayer == null) {
                return player.getName();
            } else {
                return gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName();
            }
        } else if (entity instanceof Fireball) {
            ProjectileSource source = ((Projectile) entity).getShooter();
            if (source instanceof Player) {
                Player player = (Player) source;
                GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
                if (gamePlayer == null) {
                    return player.getName();
                } else {
                    return gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName();
                }
            } else {
                return "something";
            }
        } else if (entity instanceof Projectile) {
            ProjectileSource source = ((Projectile) entity).getShooter();
            if (source instanceof Player) {
                Player player = (Player) source;
                GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
                if (gamePlayer == null) {
                    return player.getName();
                } else {
                    return gamePlayer.getTeam().getTeam().getName().substring(0, 2) + player.getName();
                }
            } else {
                return "something";
            }
        } else if (entity instanceof IronGolem || entity instanceof Silverfish) {
            return entity.getName().split("&7\\(")[0];
        }
        return entity.getName();
    }

}
