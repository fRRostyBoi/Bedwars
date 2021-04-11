package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.makeGUIItem;

public class ClayItem extends ShopItem {

    public ClayItem() {
        super(new ItemStack(Material.STAINED_CLAY, 16), makeGUIItem(Material.STAINED_CLAY, 16, "&fClay &7(x16)"), new ItemStack(Material.IRON_INGOT, 12));
    }

    @Override
    public ItemStack getIcon(GamePlayer player) {
        Team team = player.getTeam().getTeam();
        ItemStack icon = this.baseIcon.clone();
        icon.setDurability(team.getBaseClay().getDurability());
        return icon;
    }

    @Override
    public ItemStack getItem(GamePlayer player) {
        Team team = player.getTeam().getTeam();
        ItemStack item = this.baseItem.clone();
        item.setDurability(team.getBaseClay().getDurability());
        return item;
    }

}
