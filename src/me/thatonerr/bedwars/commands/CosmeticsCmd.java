package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import static me.thatonerr.bedwars.Utils.color;
import static me.thatonerr.bedwars.Utils.makeGUIItem;

public class CosmeticsCmd extends Command {

    private Inventory inv = Bukkit.createInventory(null, 54, color("&eCosmetics"));

    public CosmeticsCmd(Main main) {
        super(main, "cosmetics");
        inv.setItem(20, makeGUIItem(Material.ARROW, 1, "&9Projectile Trails", "&eClick here to view projectile trails!"));
    }


    @Override
    public void execute(Player player, String[] args) {
        player.openInventory(inv);
    }

}
