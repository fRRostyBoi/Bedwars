package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static me.thatonerr.bedwars.Utils.*;
import static me.thatonerr.bedwars.Utils.addLastLore;

public class ShearItem extends ShopItem {

    public ShearItem() {
        super(new ItemStack(Material.SHEARS), makeGUIItem(Material.SHEARS, 1, "&fShears"), new ItemStack(Material.IRON_INGOT, 40));
        ItemMeta meta = baseItem.getItemMeta();
        meta.spigot().setUnbreakable(true);
        baseItem.setItemMeta(meta);
    }

    @Override
    public void handlePurchase(Inventory inv, int slot, GamePlayer gamePlayer, Player player, int hotkey) {
        ItemStack cost = getCost(gamePlayer);
        if (cost == null) {
            soundPlayer(player, Sound.VILLAGER_NO, 1f);
            msgPlayer(player, "&fYou have already unlocked this item!");
            return;
        }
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
        ItemStack item = getItem(gamePlayer);
        if (hotkey == -1) {
            player.getInventory().addItem(item);
        } else {
            ItemStack current = player.getInventory().getItem(hotkey);
            boolean hasItem = current != null && current.getType() != Material.AIR;
            if (!hasItem) {
                player.getInventory().setItem(hotkey, item);
            } else if (current.isSimilar(item) && current.getMaxStackSize() > 1) {
                int amount = current.getAmount() + item.getAmount(), leftovers = 0;
                if (amount > current.getMaxStackSize()) {
                    leftovers = amount - current.getMaxStackSize();
                    amount = current.getMaxStackSize();
                }
                current.setAmount(amount);
                if (leftovers > 0) {
                    item.setAmount(leftovers);
                    player.getInventory().addItem(item);
                }
            } else {
                player.getInventory().setItem(hotkey, item);
                player.getInventory().addItem(current);
            }
        }
        soundPlayer(player, Sound.NOTE_PLING, 3f);
        gamePlayer.setShears(true);
    }

    @Override
    public ItemStack getDisplay(GamePlayer player) {
        ItemStack item = getIcon(player).clone();
        if (!player.getProfile().getQuickBuy().containsValue(this)) {
            item = addLastLore(item, "&bShift-click to add to quick buy");
        }
        if (player.isShears()) {
            item = addLastLore(item, "&aYou have already unlocked this item!");
        } else if (canBuy(player.getPlayer(), getCost(player))) {
            item = addLastLore(item, "&eClick to purchase this item");
        } else {
            item = addLastLore(item, "&cYou can't afford to buy this item");
        }
        return item;
    }

    @Override
    public ItemStack getCost(GamePlayer player) {
        if (player.isShears()) return null;
        return cost;
    }

}
