package me.thatonerr.bedwars.shop.pages;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.shop.items.ShopItem;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public abstract class ShopPage {

    protected ItemStack icon;
    protected Map<Integer, ShopItem> shopItems = new HashMap<>();

    public ShopPage(ItemStack icon) {
        this.icon = icon;
    }

    public void setItem(int slot, ShopItem item) {
        shopItems.put(slot, item);
    }

    public void makeShopPage(Inventory inv, GamePlayer player) {
        for (int slot : shopItems.keySet()) {
            ShopItem shopItem = shopItems.get(slot);
            inv.setItem(slot, shopItem.getDisplay(player));
        }
    }

    public ItemStack getIcon() {
        return icon;
    }

    public Map<Integer, ShopItem> getShopItems() {
        return shopItems;
    }

}
