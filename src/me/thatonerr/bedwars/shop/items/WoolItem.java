package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.makeGUIItem;

public class WoolItem extends ShopItem {

    public WoolItem() {
        super(new ItemStack(Material.WOOL, 16), makeGUIItem(Material.WOOL, 16, "&fWool &7(x16)"), new ItemStack(Material.IRON_INGOT, 4));
    }

    @Override
    public ItemStack getIcon(GamePlayer player) {
        Team team = player.getTeam().getTeam();
        ItemStack icon = this.baseIcon.clone();
        icon.setDurability(team.getBaseWool().getDurability());
        return icon;
    }

    @Override
    public ItemStack getItem(GamePlayer player) {
        Team team = player.getTeam().getTeam();
        ItemStack item = this.baseItem.clone();
        item.setDurability(team.getBaseWool().getDurability());
        return item;
    }

}
