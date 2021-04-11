package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static me.thatonerr.bedwars.Utils.*;
import static me.thatonerr.bedwars.Utils.soundPlayer;

public class SwordItem extends ShopItem {

    public SwordItem(Material material, ItemStack cost) {
        super(new ItemStack(material), new ItemStack(material), cost);
        ItemMeta meta = this.baseIcon.getItemMeta();
        meta.removeItemFlags(ItemFlag.HIDE_ENCHANTS);
        this.baseIcon.setItemMeta(meta);
    }

    @Override
    public void handlePurchase(Inventory inv, int slot, GamePlayer gamePlayer, Player player, int hotkey) {
        for (ItemStack item : player.getPlayer().getInventory()) {
            if (item != null && item.getType() == Material.WOOD_SWORD) player.getPlayer().getInventory().removeItem(item);
        }
        if (getItem(gamePlayer) == null) {
            soundPlayer(player, Sound.VILLAGER_NO, 1f);
            msgPlayer(player, "&fYou have already unlocked this item!");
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
        ItemStack item = getItem(gamePlayer);
        if (hotkey == -1) {
            player.getInventory().addItem(item);
        } else {
            ItemStack current = player.getInventory().getItem(hotkey);
            boolean hasItem = current != null && current.getType() != Material.AIR;
            if (!hasItem) {
                player.getInventory().setItem(hotkey, item);
            } else {
                player.getInventory().setItem(hotkey, item);
                player.getInventory().addItem(current);
            }
        }
        soundPlayer(player, Sound.NOTE_PLING, 3f);
    }

    @Override
    public ItemStack getIcon(GamePlayer player) {
        ItemStack icon = baseIcon.clone();
        if (player.getTeam().isSharpSword()) enchantItem(icon, Enchantment.DAMAGE_ALL, 1);
        return icon;
    }

    @Override
    public ItemStack getItem(GamePlayer player) {
        ItemStack item = makeItem(baseItem.getType(), 1, 0, true, null);
        if (player.getTeam().isSharpSword()) enchantItem(item, Enchantment.DAMAGE_ALL, 1);
        return item;
    }

}
