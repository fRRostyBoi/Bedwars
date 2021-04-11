package me.thatonerr.bedwars.values;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.makeGUIItem;

public class GUIItems {

    public static final ItemStack SHOP_FILLER = makeGUIItem(Material.STAINED_GLASS_PANE, 1, 7, "&7"), SHOP_FILLER_ACTIVE = makeGUIItem(Material.STAINED_GLASS_PANE, 1, 5, "&7"), QUICK_BUY_FILLER = makeGUIItem(Material.STAINED_GLASS_PANE, 1, 14, "&cNo Item Registered!", "&7Shift-click any shop item to add it here!"), QUICK_BUY_REPLACE = makeGUIItem(Material.STAINED_GLASS_PANE, 1, 5, "&fAvailable Slot!", "&7Click to assign item to this slot!"), QUICK_ADD_CLOSE = makeGUIItem(Material.BARRIER, 1, "&cCancel", "&7Discard changes and exit this screen"), TEAM_SELECTOR = makeGUIItem(Material.BOOK, 1, "&eTeam Selector", "&7Right click to open Team Selector GUI");

}
