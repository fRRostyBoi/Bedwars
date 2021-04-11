package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.shop.GameShop;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.*;

public abstract class ShopItem {

    protected int id;
    protected ItemStack baseItem, baseIcon, cost;

    public ShopItem(ItemStack baseItem, ItemStack baseIcon, ItemStack cost) {
        this.id = GameShop.generateItemID();
        this.baseItem = baseItem;
        this.baseIcon = getItemWithCost(baseIcon, cost);
        this.cost = cost;
    }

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
    }

    protected ItemStack getItemWithCost(ItemStack item, ItemStack cost) {
        if (item == null) return null;
        String costText;
        if (cost == null) {
            costText = "&7None";
        } else {
            switch (cost.getType()) {
                case IRON_INGOT:
                    costText = "&f" + cost.getAmount() + " Iron";
                    break;
                case GOLD_INGOT:
                    costText = "&6" + cost.getAmount() + " Gold";
                    break;

                case DIAMOND:
                    costText = "&b" + cost.getAmount() + " Diamond";
                    break;

                case EMERALD:
                    costText = "&2" + cost.getAmount() + " Emerald";
                    break;
                default:
                    costText = "&cError displaying cost";
                    break;
            }
        }
        return addLastLore(addLastLore(item, "&fCost: " + costText), "&7");
    }

    public ItemStack getDisplay(GamePlayer player) {
        ItemStack item = getIcon(player).clone();
        if (!player.getProfile().getQuickBuy().containsValue(this)) {
            item = addLastLore(item, "&bShift-click to add to quick buy");
        }
        if (canBuy(player.getPlayer(), cost)) {
            item = addLastLore(item, "&eClick to purchase this item");
        } else {
            item = addLastLore(item, "&cYou can't afford to buy this item");
        }
        return item;
    }

    public ItemStack getQBDisplay(GamePlayer player) {
        ItemStack item = getIcon(player).clone();
        item = addLastLore(item, "&bShift-click to remove from quick buy");
        if (canBuy(player.getPlayer(), cost)) {
            item = addLastLore(item, "&eClick to purchase this item");
        } else {
            item = addLastLore(item, "&cYou can't afford to buy this item");
        }
        return item;
    }

    public ItemStack getQBAddDisplay(GamePlayer player) {
        ItemStack item = getItem(player).clone();
        item = addLastLore(item, "&bClick a green slot to assign this item to that slot!");
        item = addLastLore(item, "&eYou can also click an existing item to replace that slot!");
        return item;
    }

    public ItemStack getIcon(GamePlayer player) {
        return baseIcon;
    }

    public ItemStack getItem(GamePlayer player) {
        return baseItem.clone();
    }

    public ItemStack getCost(GamePlayer player) {
        return cost;
    }

    public int getId() {
        return id;
    }

}
