package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static me.thatonerr.bedwars.Utils.addLastLore;
import static me.thatonerr.bedwars.Utils.enchantItem;

public abstract class ArmorItem extends ShopItem {

    public ArmorItem(ItemStack baseIcon, ItemStack cost) {
        super(null, baseIcon, cost);
        ItemMeta meta = this.baseIcon.getItemMeta();
        meta.removeItemFlags(ItemFlag.HIDE_ENCHANTS);
        this.baseIcon.setItemMeta(meta);
        this.baseIcon = addLastLore(addLastLore(addLastLore(this.baseIcon, "&7Provides only leggings and boots"), "&7One-time purchase, persists through respawns"), "&7");
    }

    @Override
    public ItemStack getIcon(GamePlayer player) {
        ItemStack icon = baseIcon.clone();
        if (player.getTeam().getProt() > 0) enchantItem(icon, Enchantment.PROTECTION_ENVIRONMENTAL, player.getTeam().getProt());
        return icon;
    }

    @Override
    public ItemStack getItem(GamePlayer player) {
        return baseIcon;
    }

}
