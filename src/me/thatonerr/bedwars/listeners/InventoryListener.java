package me.thatonerr.bedwars.listeners;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.cosmetics.projectile.ProjectileTrail;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.arena.Arena;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.managers.CosmeticManager;
import me.thatonerr.bedwars.managers.GameManager;
import me.thatonerr.bedwars.managers.ProfileManager;
import me.thatonerr.bedwars.profile.Cosmetics;
import me.thatonerr.bedwars.profile.Profile;
import me.thatonerr.bedwars.shop.GameShop;
import me.thatonerr.bedwars.shop.items.ShopItem;
import me.thatonerr.bedwars.shop.pages.QuickBuyPage;
import me.thatonerr.bedwars.shop.pages.ShopPage;
import me.thatonerr.bedwars.values.GUIItems;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;

import static me.thatonerr.bedwars.Utils.*;
import static me.thatonerr.bedwars.shop.GameShop.handleUpgradeBuy;

public class InventoryListener implements Listener {

    private ProfileManager profileManager;
    private GameManager gameManager;
    private CosmeticManager cosmeticManager;
    private Map<UUID, ShopItem> qbAdd = new HashMap<>();

    public InventoryListener(Main main) {
        profileManager = main.getProfileManager();
        gameManager = main.getGameManager();
        cosmeticManager = main.getCosmeticManager();
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent event) {
        Inventory inv = event.getClickedInventory();
        Player player = (Player) event.getWhoClicked();
        Profile profile = profileManager.getProfile(player.getUniqueId());
        String title = event.getView().getTitle();

        // Custom Game Finder UI
        if (title.equals(color("&aGame Finder"))) {
            event.setCancelled(true);
            if (profileManager.getProfile(player.getUniqueId()).getGame() != null) return;
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null) return;
            String name = decolor(clickedItem.getItemMeta().getDisplayName());
            try {
                Arena arena = gameManager.getArenas().get(name);
                if (arena == null) return;
                switch (arena.getState()) {
                    case WAITING:
                    case STARTING:
                        player.closeInventory();
                        gameManager.findGame(player, arena.getName());
                }
            } catch (IndexOutOfBoundsException exception) {
                return;
            }
            return;
        }

        // Cosmetics Menu UI
        if (title.equals(color("&eCosmetics"))) {
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null) return;
            switch (clickedItem.getType()) {
                case ARROW:
                    Inventory projInv = Bukkit.createInventory(null, 54, color("&9Projectile Trails"));
                    int slot = 10;
                    for (ProjectileTrail trail : cosmeticManager.getProjectileTrails()) {
                        projInv.setItem(slot, trail.getIcon(profile));
                        slot++;
                        if (slot % 8 == 0) slot += 2;
                    }
                    player.openInventory(projInv);
                    break;
            }
            return;
        }
        if (title.equals(color("&9Projectile Trails"))) {
            event.setCancelled(true);
            Cosmetics cosmetics = profile.getCosmetics();
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null) return;
            ProjectileTrail trail = null;
            if (clickedItem.hasItemMeta() && clickedItem.getItemMeta().hasDisplayName()) trail = cosmeticManager.getProjectileTrail(clickedItem.getItemMeta().getDisplayName());
            if (trail == null) return;
            if (cosmetics.getCurProjTrail() == trail) {
                cosmetics.setCurProjTrail(null);
                inv.setItem(event.getSlot(), trail.getIcon(profile));
                soundPlayer(player, Sound.NOTE_PLING, 1.5f);
            } else if (cosmetics.getUnlocked().contains(trail)) {
                cosmetics.setCurProjTrail(trail);
                inv.setItem(event.getSlot(), trail.getIcon(profile));
                soundPlayer(player, Sound.NOTE_PLING, 1.5f);
            } else if (profile.getStat().getCoins() >= trail.getCost()) {
                profile.getStat().setCoins(profile.getStat().getCoins() - trail.getCost());
                cosmetics.getUnlocked().add(trail);
                inv.setItem(event.getSlot(), trail.getIcon(profile));
                soundPlayer(player, Sound.LEVEL_UP, 1.5f);
            } else {
                soundPlayer(player, Sound.VILLAGER_NO, 1f);
            }
            return;
        }


        // Clicking armor slots check
        if (profile.getGame() != null && profile.getGame().getPlayers().contains(player) && event.getSlotType() == InventoryType.SlotType.ARMOR)
            event.setCancelled(true);
        // NPC Shop
        if (title.equals(color("&eShop")) || title.equals(color("&eQuick Add"))) {
            event.setCancelled(true);
            if (inv != event.getInventory()) return;
            Game game = profile.getGame();
            // Prevent Non-Team players from accessing shop (fake-friendly)
            if (game == null) return;
            GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
            if (gamePlayer == null) return;
            if (title.equals(color("&eShop"))) {
                int slot = event.getSlot(), currentPage = 0;
                ClickType click = event.getClick();
                // Page Navigation
                for (int i = 9; i < 18; i++) {
                    ItemStack item = inv.getItem(i);
                    if (item == null || item.getType() == Material.AIR) continue;
                    if (item.isSimilar(GUIItems.SHOP_FILLER_ACTIVE)) currentPage = i - 9;
                }
                if (slot >= 0 && slot < GameShop.getPageCount() && slot != currentPage) {
                    inv.setContents(GameShop.getShopGUI(slot, gamePlayer, player).getContents());
                    return;
                }
                // Shop Item Purchasing
                ShopPage shopPage = GameShop.getShopPages().get(currentPage);
                Map<Integer, ShopItem> itemMap = shopPage.getShopItems();
                if (shopPage instanceof QuickBuyPage) itemMap = profile.getQuickBuy();
                ShopItem shopItem = itemMap.get(slot);
                if (shopItem == null) return;
                // Add to quick buy
                switch (click) {
                    case SHIFT_LEFT:
                    case SHIFT_RIGHT:
                        if (shopPage instanceof QuickBuyPage) {
                            // Removing from quick buy
                            itemMap.remove(slot);
                            inv.setItem(slot, GUIItems.QUICK_BUY_FILLER);
                        } else {
                            // Adding to quick buy, if doesn't already exist
                            qbAdd.put(player.getUniqueId(), shopItem);
                            Inventory qbInv = Bukkit.createInventory(null, 54, color("&eQuick Add"));
                            qbInv.setItem(4, shopItem.getQBAddDisplay(gamePlayer));
                            for (int i = 9; i < 18; i++) {
                                qbInv.setItem(i, GUIItems.QUICK_BUY_FILLER);
                            }
                            for (int i = 19; i < 44; i++) {
                                if (i % 9 == 0 || (i + 1) % 9 == 0) continue;
                                qbInv.setItem(i, GUIItems.QUICK_BUY_REPLACE);
                            }
                            for (Map.Entry<Integer, ShopItem> entry : profile.getQuickBuy().entrySet()) {
                                qbInv.setItem(entry.getKey(), changeItemLore(entry.getValue().getItem(gamePlayer), "&7Click to replace this slot!"));
                            }
                            qbInv.setItem(45, GUIItems.QUICK_ADD_CLOSE);
                            player.openInventory(qbInv);
                        }
                        return;
                }
                shopItem.handlePurchase(inv, slot, gamePlayer, player, event.getHotbarButton());
                for (int index : itemMap.keySet()) {
                    inv.setItem(index, itemMap.get(index).getDisplay(gamePlayer));
                }
            } else {
                // Add to quick buy page
                int slot = event.getSlot();
                // Cancelling adding to quick buy
                if (slot == 45) {
                    qbAdd.remove(player.getUniqueId());
                    player.openInventory(GameShop.getShopGUI(0, gamePlayer, player));
                    return;
                }
                // If he isn't clicking a valid quick buy slot, do nothing.
                if (slot < 19 || slot > 44 || slot % 9 == 0 || (slot + 1) % 9 == 0) return;
                ShopItem shopItem = qbAdd.get(player.getUniqueId());
                profile.getQuickBuy().put(slot, shopItem);
                player.openInventory(GameShop.getShopGUI(0, gamePlayer, player));
            }
        }
        // Team Selector
        else if (title.equals(color("&eTeam Selector"))) {
            event.setCancelled(true);
            if (inv != event.getInventory()) return;
            Game game = profile.getGame();
            if (event.getSlot() == 40) {
                game.setRandomise(!game.isRandomise());
                game.updateTeamSelector();
                return;
            }
            ItemStack item = event.getCurrentItem();
            if (game == null || item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;
            String name = item.getItemMeta().getDisplayName();
            if (!name.contains("Team")) return;
            Team team = Team.getTeamByName(decolor(name.split(" ")[0]));
            if (team == null) return;
            GameTeam gameTeam = game.getGameTeam(team), prevTeam = game.getTeamMap().get(player.getUniqueId());
            // If player already is in a team and is switching teams
            if (prevTeam != null) {
                game.getTeamMap().remove(player.getUniqueId());
                prevTeam.getPlayers().remove(player);
            }
            // If player isn't leaving from his team (clicking on a team he's already in)
            if (prevTeam != gameTeam) {
                game.getTeamMap().put(player.getUniqueId(), gameTeam);
                gameTeam.getPlayers().add(player);
            }
            game.updateTeamSelector();
        }
        // Team Upgrades
        else if (title.equals(color("&bTeam Upgrades"))) {
            event.setCancelled(true);
            if (inv != event.getInventory()) return;
            Game game = profile.getGame();
            GamePlayer gamePlayer = game.getPlayerMap().get(player.getUniqueId());
            if (gamePlayer == null) return;
            GameTeam team = gamePlayer.getTeam();
            handleUpgradeBuy(inv, team, player, event.getSlot());
        }
        // Check moving tools/wood sword to different inv
        else if (event.getInventory().getType() != InventoryType.PLAYER) {
            ItemStack item = event.getCurrentItem(), cursor = event.getCursor();
            // Moving items on cursor to other inv
            if (inv == event.getInventory() && cursor != null) {
                String name = cursor.getType().toString();
                if (name.equals("WOOD_SWORD") || name.contains("AXE") || name.equals("SHEARS")) {
                    event.setCancelled(true);
                    return;
                }
            }
            // Prevent shift-clicks & hotkeys to other inv
            switch (event.getClick()) {
                case SHIFT_LEFT:
                case SHIFT_RIGHT:
                    if (inv != event.getInventory() && item != null) {
                        String name = item.getType().toString();
                        if (name.equals("WOOD_SWORD") || name.contains("AXE") || name.equals("SHEARS")) {
                            event.setCancelled(true);
                            return;
                        }
                    }
                    return;
                case NUMBER_KEY:
                    item = player.getInventory().getItem(event.getHotbarButton());
                    if (inv == event.getInventory() && item != null) {
                        String name = item.getType().toString();
                        if (name.equals("WOOD_SWORD") || name.contains("AXE") || name.equals("SHEARS")) {
                            event.setCancelled(true);
                            return;
                        }
                    }
                    break;
            }
        }
    }

    @EventHandler
    public void onInvClose(InventoryCloseEvent event) {
        String title = event.getView().getTitle();
        Player player = (Player) event.getPlayer();
        if (title.equals(color("&eQuick Add"))) qbAdd.remove(player.getUniqueId());
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().equals(color("&eTeam Selector"))) {
            event.setCancelled(true);
        }
        Game game = profileManager.getProfile(player.getUniqueId()).getGame();
        if (game == null) return;
        String name = item.getType().name();
        if (name.contains("SWORD") || name.contains("HELMET") || name.contains("CHESTPLATE") || name.contains("LEGGINGS") || name.contains("BOOTS") || name.contains("AXE") || name.contains("SHEARS"))
            event.setCancelled(true);
    }

}
