package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.*;
import static me.thatonerr.bedwars.Utils.soundPlayer;

public class PickItem extends ToolItem {

    public PickItem() {
        super(Material.WOOD_PICKAXE, Material.IRON_PICKAXE, Material.GOLD_PICKAXE, Material.DIAMOND_PICKAXE, new ItemStack(Material.IRON_INGOT, 10), new ItemStack(Material.IRON_INGOT, 10), new ItemStack(Material.GOLD_INGOT, 3), new ItemStack(Material.GOLD_INGOT, 6));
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
        int currentLevel = gamePlayer.getPick();
        if (currentLevel > 0) {
            gamePlayer.setPick(currentLevel - 1);
            player.getInventory().removeItem(getItem(gamePlayer));
            gamePlayer.setPick(currentLevel);
        }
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
        gamePlayer.setPick(currentLevel + 1);
    }

    @Override
    public ItemStack getDisplay(GamePlayer player) {
        ItemStack item = icons.get(player.getPick()).clone();
        if (player.getTeam().isSharpSword()) item.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 1);
        if (!player.getProfile().getQuickBuy().containsValue(this)) {
            item = addLastLore(item, "&bShift-click to add to quick buy");
        }
        if (player.getPick() == 4) {
            item = addLastLore(item, "&aYou have already unlocked this item!");
        } else if (canBuy(player.getPlayer(), costs.get(player.getPick()))) {
            item = addLastLore(item, "&eClick to purchase this item");
        } else {
            item = addLastLore(item, "&cYou can't afford to buy this item");
        }
        return item;
    }

    @Override
    public ItemStack getQBDisplay(GamePlayer player) {
        ItemStack item = icons.get(player.getAxe()).clone();
        if (player.getTeam().isSharpSword()) item.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 1);
        if (!player.getProfile().getQuickBuy().containsValue(this)) {
            item = addLastLore(item, "&bShift-click to remove from quick buy");
        }
        if (player.getAxe() == 4) {
            item = addLastLore(item, "&aYou have already unlocked this item!");
        } else if (canBuy(player.getPlayer(), costs.get(player.getAxe()))) {
            item = addLastLore(item, "&eClick to purchase this item");
        } else {
            item = addLastLore(item, "&cYou can't afford to buy this item");
        }
        return item;
    }

    @Override
    public ItemStack getItem(GamePlayer player) {
        ItemStack item = items.get(player.getPick()).clone();
        if (player.getTeam().isSharpSword()) item.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 1);
        return item;
    }

    @Override
    public ItemStack getCost(GamePlayer player) {
        if (player.getPick() == 4) return null;
        return costs.get(player.getPick());
    }

}
