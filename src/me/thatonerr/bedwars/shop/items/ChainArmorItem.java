package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import static me.thatonerr.bedwars.Utils.*;
import static me.thatonerr.bedwars.Utils.enchantItem;

public class ChainArmorItem extends ArmorItem {

    public ChainArmorItem() {
        super(makeGUIItem(Material.CHAINMAIL_BOOTS, 1, "&dChainmail Armor"), new ItemStack(Material.IRON_INGOT, 40));
    }

    @Override
    public void handlePurchase(Inventory inv, int slot, GamePlayer gamePlayer, Player player, int hotkey) {
        if (gamePlayer.getArmor() >= 2) {
            msgPlayer(player.getPlayer(), "&cYou already have same/better armor!");
            soundPlayer(player, Sound.VILLAGER_NO, 1f);
            return;
        }
        ItemStack cost = getCost(gamePlayer);
        if (!canBuy(player, cost)) {
            int amount = 0;
            for (ItemStack item : player.getInventory()) {
                if (item != null && item.getType() == cost.getType()) amount += item.getAmount();
            }
            String costType = "&cundefined";
            switch (cost.getType()) {
                case IRON_INGOT:
                    costType = "&f" + (cost.getAmount() - amount) + " Iron";
                    break;
                case GOLD_INGOT:
                    costType = "&6" + (cost.getAmount() - amount) + " Gold";
                    break;
                case DIAMOND:
                    costType = "&b" + (cost.getAmount() - amount) + " Diamond";
                    break;
                case EMERALD:
                    costType = "&2" + (cost.getAmount() - amount) + " Emerald";
                    break;
            }
            msgPlayer(player, "&cYou are &f" + costType + " &cshort!");
            soundPlayer(player, Sound.VILLAGER_NO, 1f);
            return;
        }
        player.getInventory().removeItem(cost);
        soundPlayer(player, Sound.NOTE_PLING, 3f);
        PlayerInventory playerInv = player.getInventory();
        playerInv.setLeggings(makeArmor(Material.CHAINMAIL_LEGGINGS));
        playerInv.setBoots(makeArmor(Material.CHAINMAIL_BOOTS));
        int protLevel = gamePlayer.getTeam().getProt();
        if (protLevel > 0) {
            playerInv.setLeggings(enchantItem(playerInv.getLeggings(), Enchantment.PROTECTION_ENVIRONMENTAL, protLevel));
            playerInv.setBoots(enchantItem(playerInv.getBoots(), Enchantment.PROTECTION_ENVIRONMENTAL, protLevel));
        }
        gamePlayer.setArmor(2);
    }

    @Override
    public ItemStack getDisplay(GamePlayer player) {
        ItemStack item = getIcon(player);
        if (!player.getProfile().getQuickBuy().containsValue(this)) {
            item = addLastLore(item, "&bShift-click to add to quick buy");
        }
        if (player.getArmor() == 2) {
            item = addLastLore(item, "&aYou have already unlocked this item!");
        } else if (player.getArmor() > 2) {
            item = addLastLore(item, "&aYou have already unlocked a better item!");
        } else if (canBuy(player.getPlayer(), cost)) {
            item = addLastLore(item, "&eClick to purchase this item");
        } else {
            item = addLastLore(item, "&cYou can't afford to buy this item");
        }
        return item;
    }

    @Override
    public ItemStack getQBDisplay(GamePlayer player) {
        ItemStack item = getIcon(player);
        if (!player.getProfile().getQuickBuy().containsValue(this)) {
            item = addLastLore(item, "&bShift-click to remove from quick buy");
        }
        if (player.getArmor() == 2) {
            item = addLastLore(item, "&aYou have already unlocked this item!");
        } else if (player.getArmor() > 2) {
            item = addLastLore(item, "&aYou have already unlocked a better item!");
        } else if (canBuy(player.getPlayer(), cost)) {
            item = addLastLore(item, "&eClick to purchase this item");
        } else {
            item = addLastLore(item, "&cYou can't afford to buy this item");
        }
        return item;
    }

    @Override
    public ItemStack getCost(GamePlayer player) {
        if (player.getArmor() >= 2) return null;
        return cost;
    }

}
