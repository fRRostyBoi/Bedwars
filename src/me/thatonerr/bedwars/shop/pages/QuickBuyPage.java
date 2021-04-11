package me.thatonerr.bedwars.shop.pages;

import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.shop.items.ShopItem;
import me.thatonerr.bedwars.values.GUIItems;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;

import java.util.Map;

import static me.thatonerr.bedwars.Utils.makeGUIItem;

public class QuickBuyPage extends ShopPage {

    public QuickBuyPage() {
        super(makeGUIItem(Material.NETHER_STAR, 1, "&eQuick Buy", "&eClick to navigate!"));
    }

    @Override
    public void makeShopPage(Inventory inv, GamePlayer player) {
        Map<Integer, ShopItem> loadout = player.getProfile().getQuickBuy();
        for (int i = 19; i < 44; i++) {
            if (i % 9 == 0 || (i + 1) % 9 == 0) continue;
            if (loadout.containsKey(i)) {
                inv.setItem(i, loadout.get(i).getQBDisplay(player));
            } else {
                inv.setItem(i, GUIItems.QUICK_BUY_FILLER);
            }
        }
    }

}
