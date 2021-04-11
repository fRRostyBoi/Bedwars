package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.msgPlayer;

public class RichCmd extends Command {

    public RichCmd(Main main) {
        super(main, "rich");
    }

    @Override
    public void execute(Player player, String[] args) {
        player.getInventory().addItem(new ItemStack(Material.IRON_INGOT, 64), new ItemStack(Material.IRON_INGOT, 64), new ItemStack(Material.IRON_INGOT, 64), new ItemStack(Material.GOLD_INGOT, 64), new ItemStack(Material.DIAMOND, 64), new ItemStack(Material.EMERALD, 64));
        msgPlayer(player, "&fHere ya go!");
    }

}
