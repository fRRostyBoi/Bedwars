package me.thatonerr.bedwars.values;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import static me.thatonerr.bedwars.Utils.*;

public enum Team {

    RED("&4Red", new ItemStack(Material.WOOL, 1, (short) 14), new ItemStack(Material.STAINED_GLASS, 1, (short) 14), new ItemStack(Material.STAINED_CLAY, 1, (short) 14), Color.RED),
    BLUE("&1Blue", new ItemStack(Material.WOOL, 1, (short) 11), new ItemStack(Material.STAINED_GLASS, 1, (short) 11), new ItemStack(Material.STAINED_CLAY, 1, (short) 11), Color.BLUE),
    YELLOW("&eYellow", new ItemStack(Material.WOOL, 1, (short) 4), new ItemStack(Material.STAINED_GLASS, 1, (short) 4), new ItemStack(Material.STAINED_CLAY, 1, (short) 4), Color.YELLOW),
    GREEN("&aGreen", new ItemStack(Material.WOOL, 1, (short) 5), new ItemStack(Material.STAINED_GLASS, 1, (short) 5), new ItemStack(Material.STAINED_CLAY, 1, (short) 5), Color.LIME),
    AQUA("&bAqua", new ItemStack(Material.WOOL, 1, (short) 3), new ItemStack(Material.STAINED_GLASS, 1, (short) 3), new ItemStack(Material.STAINED_CLAY, 1, (short) 3), Color.AQUA),
    WHITE("&fWhite", new ItemStack(Material.WOOL, 1), new ItemStack(Material.STAINED_GLASS, 1), new ItemStack(Material.STAINED_CLAY, 1), Color.WHITE),
    GRAY("&8Gray", new ItemStack(Material.WOOL, 1, (short) 7), new ItemStack(Material.STAINED_GLASS, 1, (short) 7), new ItemStack(Material.STAINED_CLAY, 1, (short) 7), Color.GRAY),
    PINK("&dPink", new ItemStack(Material.WOOL, 1, (short) 6), new ItemStack(Material.STAINED_GLASS, 1, (short) 6), new ItemStack(Material.STAINED_CLAY, 1, (short) 6), Color.FUCHSIA);

    private String name;
    private ItemStack baseWool, baseGlass, baseClay;
    private ItemStack[] baseArmor;

    Team(String name, ItemStack baseWool, ItemStack baseGlass, ItemStack baseClay, Color color) {
        this.name = color(name);
        this.baseWool = baseWool;
        this.baseGlass = baseGlass;
        this.baseClay = baseClay;
        this.baseArmor = makeArmorSet(enchantItem(makeLeatherArmor(Material.LEATHER_HELMET, color), Enchantment.WATER_WORKER, 1), makeLeatherArmor(Material.LEATHER_CHESTPLATE, color), makeLeatherArmor(Material.LEATHER_LEGGINGS, color), makeLeatherArmor(Material.LEATHER_BOOTS, color));
    }

    public static Team getTeamByName(String name) {
        for (Team team : Team.values()) {
            if (decolor(team.getName()).equalsIgnoreCase(name)) return team;
        }
        return null;
    }

    public String getName() {
        return name;
    }

    public ItemStack getBaseWool() {
        return baseWool.clone();
    }

    public ItemStack getBaseGlass() {
        return baseGlass.clone();
    }

    public ItemStack getBaseClay() {
        return baseClay.clone();
    }

    public ItemStack[] getBaseArmor() {
        return baseArmor.clone();
    }

}
