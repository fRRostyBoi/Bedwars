package me.thatonerr.bedwars;

import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.PacketPlayOutTitle;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Utils {

    private static Logger logger = Main.getPluginLogger();

    public static void log(String... strings) {
        for (String string : strings) {
            logger.info(color(string));
        }
    }

    public static String color(String string) {
        return ChatColor.translateAlternateColorCodes('&', string);
    }

    public static String decolor(String string) {
        return ChatColor.stripColor(color(string));
    }

    public static void resetPlayer(Player player) {
        player.setDisplayName(player.getName());
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setGameMode(GameMode.SURVIVAL);
        player.setFireTicks(0);
        player.setWalkSpeed(0.2f);
        player.setFallDistance(0);
        player.setFoodLevel(20);
        player.setHealth(20);
        player.setLevel(0);
        player.setExp(0);
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
    }

    public static void msgPlayer(Player player, String... strings) {
        for (String string : strings) {
            player.sendMessage(color(string));
        }
    }

    public static void soundPlayer(Player player, Sound sound, float pitch) {
        player.playSound(player.getLocation(), sound, 1f, pitch);
    }

    public static void titlePlayer(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        PlayerConnection connection = ((CraftPlayer) player).getHandle().playerConnection;

        PacketPlayOutTitle time = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.TIMES, null, fadeIn, stay, fadeOut);
        connection.sendPacket(time);
        if (subtitle != null) {
            IChatBaseComponent component = IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + color(subtitle) + "\"}");
            PacketPlayOutTitle packet = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.SUBTITLE, component);
            connection.sendPacket(packet);
        }
        if (title != null) {
            IChatBaseComponent component = IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + color(title) + "\"}");
            PacketPlayOutTitle packet = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.TITLE, component);
            connection.sendPacket(packet);
        }
    }

    public static ItemStack glowItem(ItemStack original) {
        ItemStack item = original.clone();
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);
        item.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        return item;
    }

    public static String numToRom(int num) {
        switch (num) {
            case 1:
                return "I";
            case 2:
                return "II";
            case 3:
                return "III";
            case 4:
                return "IV";
            case 5:
                return "V";
            default:
                return null;
        }
    }

    public static String formatTimer(int seconds) {
        String string = "";
        int mins = seconds / 60;
        int secs = seconds % 60;
        string += mins + ":";
        if (secs < 10) string += "0";
        string += secs;
        return string;
    }

    public static ItemStack makeGUIItem(Material material, int amount, String name, String... lore) {
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();
        if (name != null) meta.setDisplayName(color(name));
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(color(line));
        }
        meta.setLore(lines);
        for (ItemFlag flag : ItemFlag.values()) {
            meta.addItemFlags(flag);
        }
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack makeGUIItem(Material material, int amount, boolean showEnch, String name, String... lore) {
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();
        if (name != null) meta.setDisplayName(color(name));
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(color(line));
        }
        meta.setLore(lines);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack makeGUIItem(Material material, int amount, int data, String name, String... lore) {
        ItemStack item = new ItemStack(material, amount, (short) data);
        ItemMeta meta = item.getItemMeta();
        if (name != null) meta.setDisplayName(color(name));
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(color(line));
        }
        meta.setLore(lines);
        for (ItemFlag flag : ItemFlag.values()) {
            meta.addItemFlags(flag);
        }
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack makeItem(Material material, int amount, int data, boolean unbreakable, String name, String... lore) {
        ItemStack item = new ItemStack(material, amount, (short) data);
        ItemMeta meta = item.getItemMeta();
        if (name != null) meta.setDisplayName(color(name));
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(color(line));
        }
        if (unbreakable) {
            meta.spigot().setUnbreakable(true);
        }
        meta.setLore(lines);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack makePotion(PotionType type, PotionEffect effect, String name) {
        ItemStack item = new Potion(type).toItemStack(1);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.removeCustomEffect(type.getEffectType());
        meta.addCustomEffect(effect, true);
        meta.setMainEffect(effect.getType());
        if (name != null) meta.setDisplayName(color(name));
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack makeGUIPotion(PotionType type, PotionEffect effect, String name, String... lore) {
        ItemStack item = new Potion(type).toItemStack(1);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.removeCustomEffect(type.getEffectType());
        meta.addCustomEffect(effect, true);
        meta.setMainEffect(effect.getType());
        if (name != null) meta.setDisplayName(color(name));
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(color(line));
        }
        meta.setLore(lines);
        for (ItemFlag flag : ItemFlag.values()) {
            meta.addItemFlags(flag);
        }
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack changeLastLore(ItemStack original, String line) {
        ItemStack item = original.clone();
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        lore.set(lore.size() - 1, color(line));
        meta.setLore(lore);
        return item;
    }

    public static ItemStack enchantItem(ItemStack item, Enchantment enchant, int level) {
        item.addUnsafeEnchantment(enchant, level);
        return item;
    }

    public static ItemStack addLastLore(ItemStack original, String line) {
        ItemStack item = original.clone();
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        if (lore == null) lore = new ArrayList<>();
        lore.add(color(line));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack makeArmor(Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.spigot().setUnbreakable(true);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack makeLeatherArmor(Material material, Color color) {
        ItemStack item = makeArmor(material);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(color);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack fakeEnchant(ItemStack original) {
        ItemStack item = original.clone();
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addEnchant(Enchantment.DURABILITY, 1, true);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack changeItemLore(ItemStack original, String... lore) {
        ItemStack item = original.clone();
        ItemMeta meta = item.getItemMeta();
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(color(line));
        }
        meta.setLore(lines);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack[] makeArmorSet(ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots) {
        ItemStack[] armor = new ItemStack[4];
        armor[3] = helmet;
        armor[2] = chestplate;
        armor[1] = leggings;
        armor[0] = boots;
        return armor;
    }

    public static boolean canBuy(Player player, ItemStack cost) {
        int count = 0;
        for (ItemStack item : player.getInventory()) {
            if (item == null) continue;
            if (cost.getType() == item.getType()) count += item.getAmount();
        }
        return count >= cost.getAmount();
    }

    public static boolean isSameCoords(Location loc1, Location loc2) {
        return loc1.getBlockX() == loc2.getBlockX() && loc1.getBlockY() == loc2.getBlockY() && loc1.getBlockZ() == loc2.getBlockZ() && loc1.getWorld() == loc2.getWorld();
    }

    public static Location roundLoc(Location location) {
        double x = location.getX(), z = location.getZ();
        boolean negX = x < 0, negZ = z < 0;
        x = Math.abs(x);
        z = Math.abs(z);
        x -= (int) x;
        z -= (int) z;
        if (x < 0.25) {
            x = (Math.floor(Math.abs(location.getX())));
        } else if (x >= 0.25 && x < 0.75) {
            x = (Math.floor(Math.abs(location.getX()))) + 0.5;
        } else {
            x = (Math.ceil(Math.abs(location.getX())));
        }
        if (z < 0.25) {
            z = (Math.floor(Math.abs(location.getZ())));
        } else if (z >= 0.25 && z < 0.75) {
            z = (Math.floor(Math.abs(location.getZ()))) + 0.5;
        } else {
            z = (Math.ceil(Math.abs(location.getZ())));
        }
        if (negX) x *= -1f;
        if (negZ) z *= -1f;
        Location loc = location.clone();
        loc.setX(x);
        loc.setZ(z);
        return loc;
    }

    /* More Efficient methods - From FinnBon's Rotation Tutorials
        double xangle = Math.toRadians(90); // note that here we do have to convert to radians.
        double xAxisCos = Math.cos(xangle); // getting the cos value for the pitch.
        double xAxisSin = Math.sin(xangle); // getting the sin value for the pitch.

        // DON'T FORGET THE ' - ' IN FRONT OF 'yangle' HERE.
        double yangle = Math.toRadians(60); // note that here we do have to convert to radians.
        double yAxisCos = Math.cos(-yangle); // getting the cos value for the yaw.
        double yAxisSin = Math.sin(-yangle); // getting the sin value for the yaw.

        double zangle = Math.toRadians(30); // note that here we do have to convert to radians.
        double zAxisCos = Math.cos(zangle); // getting the cos value for the roll.
        double zAxisSin = Math.sin(zangle); // getting the sin value for the roll.

        private Vector rotateAroundAxisX(Vector v, double cos, double sin) {
            double y = v.getY() * cos - v.getZ() * sin;
            double z = v.getY() * sin + v.getZ() * cos;
            return v.setY(y).setZ(z);
        }

        private Vector rotateAroundAxisY(Vector v, double cos, double sin) {
            double x = v.getX() * cos + v.getZ() * sin;
            double z = v.getX() * -sin + v.getZ() * cos;
            return v.setX(x).setZ(z);
        }

        private Vector rotateAroundAxisZ(Vector v, double cos, double sin) {
            double x = v.getX() * cos - v.getY() * sin;
            double y = v.getX() * sin + v.getY() * cos;
            return v.setX(x).setY(y);
        }
     */
    public static Vector rotateAroundAxisX(Vector v, double angle) {
        angle = Math.toRadians(angle);
        double y, z, cos, sin;
        cos = Math.cos(angle);
        sin = Math.sin(angle);
        y = v.getY() * cos - v.getZ() * sin;
        z = v.getY() * sin + v.getZ() * cos;
        return v.setY(y).setZ(z);
    }

    public static Vector rotateAroundAxisY(Vector v, double angle) {
        angle = -angle;
        angle = Math.toRadians(angle);
        double x, z, cos, sin;
        cos = Math.cos(angle);
        sin = Math.sin(angle);
        x = v.getX() * cos + v.getZ() * sin;
        z = v.getX() * -sin + v.getZ() * cos;
        return v.setX(x).setZ(z);
    }

    public static Vector rotateAroundAxisZ(Vector v, double angle) {
        angle = Math.toRadians(angle);
        double x, y, cos, sin;
        cos = Math.cos(angle);
        sin = Math.sin(angle);
        x = v.getX() * cos - v.getY() * sin;
        y = v.getX() * sin + v.getY() * cos;
        return v.setX(x).setY(y);
    }

}
