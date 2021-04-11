package me.thatonerr.bedwars.shop.items;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.values.Team;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.makeGUIItem;

public class GlassItem extends ShopItem {

    public GlassItem() {
        super(new ItemStack(Material.STAINED_GLASS, 4), makeGUIItem(Material.STAINED_GLASS, 4, "&fGlass &7(x4)", "&7Immune to explosions", "&7"), new ItemStack(Material.IRON_INGOT, 12));
    }

    @Override
    public ItemStack getIcon(GamePlayer player) {
        Team team = player.getTeam().getTeam();
        ItemStack icon = this.baseIcon.clone();
        icon.setDurability(team.getBaseGlass().getDurability());
        return icon;
    }

    @Override
    public ItemStack getItem(GamePlayer player) {
        Team team = player.getTeam().getTeam();
        ItemStack item = this.baseItem.clone();
        item.setDurability(team.getBaseGlass().getDurability());
        return item;
    }

}
