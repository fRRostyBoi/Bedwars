package me.thatonerr.bedwars.shop.items;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static me.thatonerr.bedwars.Utils.*;

public class ToolItem extends ShopItem {

    protected List<ItemStack> items = new ArrayList<>(), icons = new ArrayList<>(), costs = new ArrayList<>();

    public ToolItem(Material first, Material second, Material third, Material fourth, ItemStack cost1, ItemStack cost2, ItemStack cost3, ItemStack cost4) {
        super(null, null, cost1);
        costs.add(cost1);
        costs.add(cost2);
        costs.add(cost3);
        costs.add(cost4);
        costs.add(null);
        items.add(enchantItem(new ItemStack(first), Enchantment.DIG_SPEED, 3));
        items.add(enchantItem(new ItemStack(second), Enchantment.DIG_SPEED, 3));
        items.add(enchantItem(new ItemStack(third), Enchantment.DIG_SPEED, 3));
        items.add(enchantItem(new ItemStack(fourth), Enchantment.DIG_SPEED, 3));
        items.add(enchantItem(new ItemStack(fourth), Enchantment.DIG_SPEED, 3));
        for (int i = 0; i < items.size(); i++) {
            ItemStack item = items.get(i);
            icons.add(addLastLore(addLastLore(addLastLore(getItemWithCost(item, costs.get(i)), "&7Degrades by 1 each time you respawn"), "&7One-time purchase, persists through respawns"), ""));
        }
    }

}
