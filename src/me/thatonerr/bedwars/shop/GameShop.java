package me.thatonerr.bedwars.shop;

import me.thatonerr.bedwars.framework.Bound;
import me.thatonerr.bedwars.framework.game.GamePlayer;
import me.thatonerr.bedwars.framework.game.GameTeam;
import me.thatonerr.bedwars.shop.pages.NormalShopPage;
import me.thatonerr.bedwars.shop.pages.QuickBuyPage;
import me.thatonerr.bedwars.shop.pages.ShopPage;
import me.thatonerr.bedwars.shop.items.*;
import me.thatonerr.bedwars.values.GUIItems;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static me.thatonerr.bedwars.Utils.*;

public class GameShop {

    public static ShopItem shearItem, pickItem, axeItem;
    private static final Map<Integer, ShopPage> shopPages = new HashMap<>();
    private static int ITEM_ID_COUNT = 0; // Replicating a factory here, probably shouldn't do this but EHHHH lazy

    public static void init() {
        ShopPage quickBuyPage = new QuickBuyPage();
        shopPages.put(0, quickBuyPage);

        ShopPage blockPage = new NormalShopPage(makeGUIItem(Material.WOOL, 1, "&fBlocks", "&eClick to navigate here!"));
        blockPage.setItem(19, new WoolItem());
        blockPage.setItem(20, new ClayItem());
        blockPage.setItem(21, new NormalShopItem(new ItemStack(Material.ENDER_STONE, 12), makeGUIItem(Material.ENDER_STONE, 12, "&fEnd Stone &7(x12)"), new ItemStack(Material.IRON_INGOT, 24)));
        blockPage.setItem(22, new NormalShopItem(new ItemStack(Material.WOOD, 16), makeGUIItem(Material.WOOD, 16, "&fWood &7(x16)"), new ItemStack(Material.GOLD_INGOT, 4)));
        blockPage.setItem(23, new GlassItem());
        blockPage.setItem(24, new NormalShopItem(new ItemStack(Material.OBSIDIAN, 4), makeGUIItem(Material.OBSIDIAN, 4, "&fObsidian &7(x4)"), new ItemStack(Material.EMERALD, 4)));
        blockPage.setItem(25, new NormalShopItem(new ItemStack(Material.LADDER, 4), makeGUIItem(Material.LADDER, 4, "&fLadders &7(x16)"), new ItemStack(Material.IRON_INGOT, 4)));
        shopPages.put(1, blockPage);

        ShopPage weaponPage = new NormalShopPage(makeGUIItem(Material.STONE_SWORD, 1, "&fWeapons", "&eClick to navigate here!"));
        weaponPage.setItem(19, new StoneSwordItem());
        weaponPage.setItem(20, new IronSwordItem());
        weaponPage.setItem(21, new DiamondSwordItem());
        weaponPage.setItem(22, new NormalShopItem(enchantItem(new ItemStack(Material.STICK), Enchantment.KNOCKBACK, 1), enchantItem(makeGUIItem(Material.STICK, 1, false, "&fKnockback Stick"), Enchantment.KNOCKBACK, 1), new ItemStack(Material.GOLD_INGOT, 5)));
        shopPages.put(2, weaponPage);

        ShopPage armorPage = new NormalShopPage(makeGUIItem(Material.DIAMOND_BOOTS, 1, "&fArmor", "&eClick to navigate here!"));
        armorPage.setItem(19, new ChainArmorItem());
        armorPage.setItem(20, new IronArmorItem());
        armorPage.setItem(21, new DiamondArmorItem());
        shopPages.put(3, armorPage);

        ShopPage toolPage = new NormalShopPage(makeGUIItem(Material.STONE_PICKAXE, 1, "&fTools", "&eClick to navigate here!"));
        toolPage.setItem(19, shearItem = new ShearItem());
        toolPage.setItem(20, pickItem = new PickItem());
        toolPage.setItem(21, axeItem = new AxeItem());
        shopPages.put(4, toolPage);

        ShopPage bowPage = new NormalShopPage(makeGUIItem(Material.BOW, 1, "&fBows", "&eClick to navigate here!"));
        bowPage.setItem(19, new NormalShopItem(new ItemStack(Material.ARROW, 8), new ItemStack(Material.ARROW, 8), new ItemStack(Material.GOLD_INGOT, 2)));
        bowPage.setItem(20, new NormalShopItem(new ItemStack(Material.BOW), new ItemStack(Material.BOW), new ItemStack(Material.GOLD_INGOT, 12)));
        bowPage.setItem(21, new NormalShopItem(enchantItem(new ItemStack(Material.BOW), Enchantment.ARROW_DAMAGE, 1), enchantItem(makeGUIItem(Material.BOW, 1, true, "&fBow &7(Power I)"), Enchantment.ARROW_DAMAGE, 1), new ItemStack(Material.GOLD_INGOT, 24)));
        bowPage.setItem(22, new NormalShopItem(enchantItem(enchantItem(new ItemStack(Material.BOW), Enchantment.ARROW_DAMAGE, 1), Enchantment.ARROW_KNOCKBACK, 1), enchantItem(enchantItem(makeGUIItem(Material.BOW, 1, true, "&fBow &7(Power I, Punch I)"), Enchantment.ARROW_DAMAGE, 1), Enchantment.ARROW_KNOCKBACK, 1), new ItemStack(Material.EMERALD, 6)));
        shopPages.put(5, bowPage);

        ShopPage potPage = new NormalShopPage(makeGUIItem(Material.POTION, 1, "&fPotions", "&eClick to navigate here!"));
        potPage.setItem(19, new NormalShopItem(makePotion(PotionType.SPEED, new PotionEffect(PotionEffectType.SPEED, 45 * 20, 1), "&fPotion of Swiftness &7(45s)"), makeGUIPotion(PotionType.SPEED, new PotionEffect(PotionEffectType.SPEED, 45 * 20, 1), "&fPotion Of Swiftness &7(45s)"), new ItemStack(Material.EMERALD)));
        potPage.setItem(20, new NormalShopItem(makePotion(PotionType.JUMP, new PotionEffect(PotionEffectType.JUMP, 45 * 20, 4), "&fPotion of Jump Boost &7(45s)"), makeGUIPotion(PotionType.JUMP, new PotionEffect(PotionEffectType.JUMP, 45 * 20, 4), "&fPotion Of Jump Boost &7(45s)"), new ItemStack(Material.EMERALD)));
        potPage.setItem(21, new NormalShopItem(makePotion(PotionType.INVISIBILITY, new PotionEffect(PotionEffectType.INVISIBILITY, 30 * 20, 0), "&fPotion of Invisibility &7(30s)"), makeGUIPotion(PotionType.INVISIBILITY, new PotionEffect(PotionEffectType.INVISIBILITY, 30 * 20, 4), "&fPotion Of Invisibility &7(30s)"), new ItemStack(Material.EMERALD, 2)));
        shopPages.put(6, potPage);

        ShopPage specialPage = new NormalShopPage(makeGUIItem(Material.TNT, 1, "&fSpecial Items", "&eClick to navigate here!"));
        specialPage.setItem(19, new NormalShopItem(makeGUIItem(Material.FIREBALL, 1, "&fFireball"), makeGUIItem(Material.FIREBALL, 1, "&fFireball", "&7Right click to launch fireball"), new ItemStack(Material.IRON_INGOT, 40)));
        specialPage.setItem(20, new NormalShopItem(new ItemStack(Material.ENDER_PEARL), makeGUIItem(Material.ENDER_PEARL, 1, null, "&7Takes no damage on teleport"), new ItemStack(Material.EMERALD, 4)));
        specialPage.setItem(21, new NormalShopItem(new ItemStack(Material.WATER_BUCKET), makeGUIItem(Material.WATER_BUCKET, 1, null, "&7Bucket disappears after water placement"), new ItemStack(Material.GOLD_INGOT, 5)));
        specialPage.setItem(22, new NormalShopItem(new ItemStack(Material.SPONGE, 4), new ItemStack(Material.SPONGE, 4), new ItemStack(Material.GOLD_INGOT, 4)));
        specialPage.setItem(23, new NormalShopItem(new ItemStack(Material.TNT), new ItemStack(Material.TNT), new ItemStack(Material.GOLD_INGOT, 4)));
        specialPage.setItem(24, new NormalShopItem(makeGUIItem(Material.EGG, 1, "&fBridge Egg"), makeGUIItem(Material.EGG, 1, "&fBridge Egg", "&7Makes a wool path wherever it travels"), new ItemStack(Material.EMERALD, 1)));
        specialPage.setItem(25, new NormalShopItem(makeGUIItem(Material.MONSTER_EGG, 1, "&fDream Defender"), makeGUIItem(Material.MONSTER_EGG, 1, "&fDream Defender", "&7Spawns a team Iron Golem for 300 seconds"), new ItemStack(Material.IRON_INGOT, 120)));
        specialPage.setItem(28, new NormalShopItem(makeGUIItem(Material.SNOW_BALL, 1, "&fSilverfish Egg"), makeGUIItem(Material.SNOW_BALL, 1, "&fSilverfish Egg", "&7Spawns a team silverfish for 15 seconds", "&7wherever the egg lands"), new ItemStack(Material.IRON_INGOT, 40)));
        specialPage.setItem(29, new NormalShopItem(makeGUIItem(Material.MILK_BUCKET, 1, "&fMagic Milk"), makeGUIItem(Material.MILK_BUCKET, 1, "&fMagic Milk", "&7Grants 1 minute of trap immunity"), new ItemStack(Material.GOLD_INGOT, 4)));
        specialPage.setItem(30, new NormalShopItem(makeGUIItem(Material.CHEST, 1, "&fPop-up Tower"), makeGUIItem(Material.CHEST, 1, "&fPop-up Tower", "&7Constructs a wool tower where placed"), new ItemStack(Material.IRON_INGOT, 24)));
        specialPage.setItem(31, new NormalShopItem(new ItemStack(Material.GOLDEN_APPLE), new ItemStack(Material.GOLDEN_APPLE), new ItemStack(Material.GOLD_INGOT, 3)));
        shopPages.put(7, specialPage);

        // Extra Stuff here that is not supposed to be in BedWars normally
        ShopPage extraPage = new NormalShopPage(makeGUIItem(Material.EMERALD, 1, "&fExtra Items", "&eClick to navigate here!"));
        extraPage.setItem(19, new NormalShopItem(new ItemStack(Material.FISHING_ROD), makeGUIItem(Material.FISHING_ROD, 1, null), new ItemStack(Material.IRON_INGOT, 12)));
        shopPages.put(8, extraPage);
    }

    public static Inventory getShopGUI(int page, GamePlayer gamePlayer, Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, color("&eShop"));
        for (int i = 9; i < 18; i++) {
            inv.setItem(i, GUIItems.SHOP_FILLER);
        }
        for (Integer slot : shopPages.keySet()) {
            if (page == slot) {
                inv.setItem(slot + 9, GUIItems.SHOP_FILLER_ACTIVE);
                inv.setItem(slot, changeLastLore(glowItem(shopPages.get(slot).getIcon()), "&aYou are on this page!"));
            } else {
                inv.setItem(slot, shopPages.get(slot).getIcon());
            }
        }
        shopPages.get(page).makeShopPage(inv, gamePlayer);
        return inv;
    }

    public static Inventory getUpgradeGUI(GameTeam team) {
        Inventory inv = Bukkit.createInventory(null, 36, color("&bTeam Upgrades"));
        for (int i = 10; i < 26; i++) {
            inv.setItem(i, getUpgradeItem(team, i));
        }
        return inv;
    }

    public static ItemStack getUpgradeItem(GameTeam team, int slot) {
        ItemStack item = null;
        if (slot == 10) {
            switch (team.getGen() - 1) {
                default:
                case 0:
                    item = makeGUIItem(Material.FURNACE, 1, "&fIron Forge", "&7Speeds up generator spawn rates", "&7", "&fCost: &e2 Diamond");
                    break;
                case 1:
                    item = makeGUIItem(Material.FURNACE, 1, "&6Golden Forge", "&7Quickens generator spawn rates", "&7", "&fCost: &e4 Diamond");
                    break;
                case 2:
                    item = makeGUIItem(Material.FURNACE, 1, "&2Emerald Forge", "&7Speeds up generator, occasionally spawns emeralds", "&7", "&fCost: &e8 Diamond");
                    break;
                case 3:
                    item = makeGUIItem(Material.FURNACE, 1, "&4Molten Forge", "&7Speeds up generator spawn rates", "&7", "&fCost: &e12 Diamond");
                    break;
                case 4:
                    item = fakeEnchant(makeGUIItem(Material.FURNACE, 1, "&4Molten Forge", "&7Speeds up generator spawn rates", "&7", "&eYou have fully unlocked this upgrade!"));
                    break;
            }
        } else if (slot == 11) {
            switch (team.getHaste()) {
                case 0:
                    item = makeGUIItem(Material.GOLD_PICKAXE, 1, "&eManic Miner I", "&7Grants permanent Haste I to team", "&7", "&fCost: &e2 Diamond");
                    break;
                case 1:
                    item = makeGUIItem(Material.GOLD_PICKAXE, 1, "&6Manic Miner II", "&7Grants permanent Haste II to team", "&7", "&fCost: &e4 Diamond");
                    break;
                case 2:
                    item = fakeEnchant(makeGUIItem(Material.GOLD_PICKAXE, 1, "&6Manic Miner II", "&7Grants permanent Haste II to team", "&7", "&eYou have fully unlocked this upgrade"));
                    break;
            }
        } else if (slot == 12) {
            if (!team.isSharpSword()) {
                item = makeGUIItem(Material.IRON_SWORD, 1, "&fSharpened Swords", "&7Grants Sharpness I on some tools", "&7", "&fCost: &e4 Diamonds");
            } else {
                item = fakeEnchant(makeGUIItem(Material.IRON_SWORD, 1, "&fSharpened Swords", "&7Grants Sharpness I on some tools", "&7", "&eYou have unlocked this upgrade"));
            }
        } else if (slot == 13) {
            switch (team.getProt()) {
                default:
                case 0:
                    item = makeGUIItem(Material.IRON_CHESTPLATE, 1, "&fReinforced Armor I", "&7Grants Protection I on armor", "&7", "&fCost: &e2 Diamonds");
                    break;
                case 1:
                    item = makeGUIItem(Material.IRON_CHESTPLATE, 1, "&fReinforced Armor II", "&7Grants Protection II on armor", "&7", "&fCost: &e4 Diamonds");
                    break;
                case 2:
                    item = makeGUIItem(Material.IRON_CHESTPLATE, 1, "&fReinforced Armor III", "&7Grants Protection III on armor", "&7", "&fCost: &e8 Diamonds");
                    break;
                case 3:
                    item = makeGUIItem(Material.IRON_CHESTPLATE, 1, "&fReinforced Armor IV", "&7Grants Protection IV on armor", "&7", "&fCost: &e16 Diamonds");
                    break;
                case 4:
                    item = fakeEnchant(makeGUIItem(Material.IRON_CHESTPLATE, 1, "&fReinforced Armor IV", "&7Grants Protection IV on armor", "&7", "&eYou have fully unlocked this upgrade!"));
                    break;
            }
        } else if (slot == 14) {
            if (!team.isHealPool()) {
                item = makeGUIItem(Material.BEACON, 1, "&fHeal Pool", "&7Grants Regeneration I while near base", "&7", "&fCost: &e1 Diamond");
            } else {
                item = fakeEnchant(makeGUIItem(Material.BEACON, 1, "&fHeal Pool", "&7Grants Regeneration I while near base", "&7", "&eYou have unlocked this upgrade"));
            }
        } else if (slot == 15) {
            if (!team.isDragonBuff()) {
                item = makeGUIItem(Material.DRAGON_EGG, 1, "&fDragon Buff", "&7Spawns an extra dragon at deathmatch", "&7", "&fCost: &e5 Diamond");
            } else {
                item = fakeEnchant(makeGUIItem(Material.DRAGON_EGG, 1, "&fDragon Buff", "&7Spawns an extra dragon at deathmatch", "&7", "&eYou have unlocked this upgrade"));
            }
        } else if (slot == 16) {

        } else if (slot == 21) {
            if (team.getTraps().contains(1)) {
                item = fakeEnchant(makeGUIItem(Material.TRIPWIRE_HOOK, 1, "&fBlindness Trap", "&7Blinds intruders for a short period", "&7", "&eYou have already unlocked this upgrade!"));
            } else {
                int cost = 1;
                switch (team.getTraps().size()) {
                    case 1:
                        cost = 2;
                        break;
                    case 2:
                        cost = 4;
                }
                item = makeGUIItem(Material.TRIPWIRE_HOOK, 1, "&fBlindness Trap", "&7Blinds intruders for a short period", "&7", "&eCost: " + cost + " Diamond");
            }
        } else if (slot == 22) {
            if (team.getTraps().contains(2)) {
                item = fakeEnchant(makeGUIItem(Material.IRON_PICKAXE, 1, "&fFatigue Trap", "&7Gives Mining Fatigue I to intruders for a short period", "&7", "&eYou have already unlocked this upgrade!"));
            } else {
                int cost = 1;
                switch (team.getTraps().size()) {
                    case 1:
                        cost = 2;
                        break;
                    case 2:
                        cost = 4;
                }
                item = makeGUIItem(Material.IRON_PICKAXE, 1, "&fFatigue Trap", "&7Gives Mining Fatigue I to intruders for a short period", "&7", "&eCost: " + cost + " Diamond");
            }
        } else if (slot == 23) {
            if (team.getTraps().contains(3)) {
                item = fakeEnchant(makeGUIItem(Material.REDSTONE_TORCH_ON, 1, "&fAlarm Trap", "&7Alerts and reveals intruders, including invisible ones", "&7", "&eYou have already unlocked this upgrade!"));
            } else {
                int cost = 1;
                switch (team.getTraps().size()) {
                    case 1:
                        cost = 2;
                        break;
                    case 2:
                        cost = 4;
                }
                item = makeGUIItem(Material.REDSTONE_TORCH_ON, 1, "&fAlarm Trap", "&7Alerts and reveals intruders, including invisible ones", "&7", "&eCost: " + cost + " Diamond");
            }
        }
        return item;
    }

    // Probably should decouple this to their own UpgradeItem classes, just like ShopItem but ehhh lazy :<
    public static void handleUpgradeBuy(Inventory inv, GameTeam team, Player player, int slot) {
        switch (slot) {
            case 10:
                // Team Forge
                int level = team.getGen() - 1, cost = 2;
                if (level == 4) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                } else if (level == 3) {
                    cost = 12;
                } else if (level == 2) {
                    cost = 8;
                } else if (level == 1) {
                    cost = 4;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, cost))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (cost - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, cost));
                team.setGen(level + 2);
                team.getTeamGen().upgrade();
                for (Player each : team.getPlayers()) {
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(slot, getUpgradeItem(team, slot));
                break;
            case 11:
                // Manic Miner
                level = team.getHaste();
                cost = 2;
                if (level == 2) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                } else if (level == 1) {
                    cost = 4;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, cost))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (cost - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, cost));
                team.setHaste(level + 1);
                for (Player each : team.getPlayers()) {
                    each.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, Integer.MAX_VALUE, level, true), true);
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(slot, getUpgradeItem(team, slot));
                break;
            case 12:
                // Sharpened Swords
                if (team.isSharpSword()) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, 4))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (4 - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, 4));
                team.setSharpSword(true);
                for (Player each : team.getPlayers()) {
                    for (ItemStack item : each.getInventory()) {
                        if (item == null) continue;
                        String name = item.getType().name();
                        if (name.contains("AXE") || name.contains("SWORD")) {
                            item.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 1);
                        }
                    }
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(slot, getUpgradeItem(team, slot));
                break;
            case 13:
                // Reinforced Armor
                level = team.getProt();
                cost = 2;
                if (level == 4) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                } else if (level == 3) {
                    cost = 16;
                } else if (level == 2) {
                    cost = 8;
                } else if (level == 1) {
                    cost = 4;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, cost))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (cost - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, cost));
                team.setProt(level + 1);
                for (Player each : team.getPlayers()) {
                    for (ItemStack item : each.getInventory().getArmorContents()) {
                        item.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, level + 1);
                    }
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(slot, getUpgradeItem(team, slot));
                break;
            case 14:
                // Heal Pool
                if (team.isHealPool()) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, 1))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (1 - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND));
                team.setHealPool(true);
                Bound bound = team.getTeamInfo().getEffectBound();
                for (Player each : team.getPlayers()) {
                    if (!team.getTeamPlayers().get(each.getUniqueId()).isDead() && bound.isWithinBound(player.getLocation())) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0, true), true);
                    }
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(slot, getUpgradeItem(team, slot));
                break;
            case 15:
                // Dragon Buff
                if (team.isDragonBuff()) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, 5))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (5 - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, 5));
                team.setDragonBuff(true);
                for (Player each : team.getPlayers()) {
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(slot, getUpgradeItem(team, slot));
                break;
            case 16:
                // Empty slot
                break;
            case 21:
                // Blindness Trap
                if (team.getTraps().contains(1)) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                }
                cost = 1;
                switch (team.getTraps().size()) {
                    case 1:
                        cost = 2;
                        break;
                    case 2:
                        cost = 4;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, cost))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (cost - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, cost));
                team.getTraps().add(1);
                for (Player each : team.getPlayers()) {
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(21, getUpgradeItem(team, 21));
                inv.setItem(22, getUpgradeItem(team, 22));
                inv.setItem(23, getUpgradeItem(team, 23));
                break;
            case 22:
                // Fatigue Trap
                if (team.getTraps().contains(2)) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                }
                cost = 1;
                switch (team.getTraps().size()) {
                    case 1:
                        cost = 2;
                        break;
                    case 2:
                        cost = 4;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, cost))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (cost - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, cost));
                team.getTraps().add(2);
                for (Player each : team.getPlayers()) {
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(21, getUpgradeItem(team, 21));
                inv.setItem(22, getUpgradeItem(team, 22));
                inv.setItem(23, getUpgradeItem(team, 23));
                break;
            case 23:
                // Alarm Trap
                if (team.getTraps().contains(3)) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    return;
                }
                cost = 1;
                switch (team.getTraps().size()) {
                    case 1:
                        cost = 2;
                        break;
                    case 2:
                        cost = 4;
                }
                if (!canBuy(player, new ItemStack(Material.DIAMOND, cost))) {
                    soundPlayer(player, Sound.VILLAGER_NO, 1f);
                    int amount = 0;
                    for (ItemStack item : player.getInventory()) {
                        if (item != null && item.getType() == Material.DIAMOND) amount += item.getAmount();
                    }
                    msgPlayer(player, "&cYou are &b" + (cost - amount) + " Diamond &cshort!");
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND, cost));
                team.getTraps().add(3);
                for (Player each : team.getPlayers()) {
                    soundPlayer(player, Sound.NOTE_PLING, 2f);
                    msgPlayer(each, "&a" + player.getName() + " unlocked " + inv.getItem(slot).getItemMeta().getDisplayName());
                }
                inv.setItem(21, getUpgradeItem(team, 21));
                inv.setItem(22, getUpgradeItem(team, 22));
                inv.setItem(23, getUpgradeItem(team, 23));
                break;
        }
    }

    public static Map<Integer, ShopPage> getShopPages() {
        return shopPages;
    }

    public static int getPageCount() {
        return shopPages.keySet().size();
    }

    public static int generateItemID() {
        return ITEM_ID_COUNT++;
    }

    public static ShopItem getShopItem(int id) {
        for (ShopPage page : shopPages.values()) {
            for (ShopItem item : page.getShopItems().values()) {
                if (item.getId() == id) return item;
            }
        }
        return null;
    }

}
