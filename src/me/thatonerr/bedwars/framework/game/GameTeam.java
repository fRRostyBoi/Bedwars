package me.thatonerr.bedwars.framework.game;

import me.thatonerr.bedwars.Main;
import me.thatonerr.bedwars.framework.Game;
import me.thatonerr.bedwars.framework.arena.TeamInfo;
import me.thatonerr.bedwars.framework.generators.TeamGen;
import me.thatonerr.bedwars.values.Team;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.trait.LookClose;
import net.citizensnpcs.trait.SkinTrait;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.material.Bed;

import java.util.*;

import static me.thatonerr.bedwars.Utils.color;
import static me.thatonerr.bedwars.Utils.decolor;

public class GameTeam {

    private Main main;
    private Game game;
    private Team team;
    private TeamInfo teamInfo;
    private List<Player> players = new ArrayList<>();
    private Map<UUID, GamePlayer> teamPlayers = new HashMap<>();
    private NPC shopNPC, teamNPC;
    private boolean bed = true;
    private boolean sharpSword, healPool, dragonBuff;
    private int gen = 1, haste = 0, prot = 0;
    private List<Integer> traps = new ArrayList<>();
    private List<ArmorStand> holograms = new ArrayList<>();
    private TeamGen teamGen;

    public GameTeam(Team team) {
        this.team = team;
    }

    public GameTeam(Main main, Game game, Team team) {
        this.main = main;
        this.game = game;
        this.team = team;
        teamInfo = game.getArena().getTeamInfos().get(team);
    }

    public void setup() {
        String teamName = decolor(team.getName());
        if (!players.isEmpty()) teamGen = new TeamGen(teamInfo.getGen());
        shopNPC = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, teamName + "ShopNPC");
        teamNPC = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, teamName + "TeamNPC");
        shopNPC.setFlyable(true);
        teamNPC.setFlyable(true);
        shopNPC.setProtected(true);
        teamNPC.setProtected(true);
        shopNPC.addTrait(SkinTrait.class);
        shopNPC.addTrait(SkinTrait.class);
        shopNPC.addTrait(LookClose.class);
        teamNPC.addTrait(LookClose.class);
        shopNPC.getTrait(LookClose.class).setRange(7);
        teamNPC.getTrait(LookClose.class).setRange(7);
        Location shopLoc = teamInfo.getShop(), teamLoc = teamInfo.getUpgrade();
        shopNPC.spawn(shopLoc);
        teamNPC.spawn(teamLoc);

        shopNPC.getEntity().setCustomNameVisible(false);
        shopNPC.data().setPersistent(NPC.NAMEPLATE_VISIBLE_METADATA, false);
        teamNPC.getEntity().setCustomNameVisible(false);
        teamNPC.data().setPersistent(NPC.NAMEPLATE_VISIBLE_METADATA, false);

        ArmorStand shopHolo = (ArmorStand) shopLoc.getWorld().spawnEntity(shopLoc.clone().add(0, 2, 0), EntityType.ARMOR_STAND);
        shopHolo.setSmall(true);
        shopHolo.setCustomNameVisible(true);
        shopHolo.setCustomName(color("&aShopKeeper"));
        shopHolo.setVisible(false);
        shopHolo.setGravity(false);
        shopHolo.setMarker(true);
        ArmorStand shopHolo2 = (ArmorStand) shopLoc.getWorld().spawnEntity(shopLoc.clone().add(0, 1.8, 0), EntityType.ARMOR_STAND);
        shopHolo2.setSmall(true);
        shopHolo2.setCustomNameVisible(true);
        shopHolo2.setCustomName(color("&e&lRight Click"));
        shopHolo2.setVisible(false);
        shopHolo2.setGravity(false);
        shopHolo2.setMarker(true);
        ArmorStand teamHolo = (ArmorStand) shopLoc.getWorld().spawnEntity(teamLoc.clone().add(0, 2, 0), EntityType.ARMOR_STAND);
        teamHolo.setSmall(true);
        teamHolo.setCustomNameVisible(true);
        teamHolo.setCustomName(color("&bTeam Upgrades"));
        teamHolo.setVisible(false);
        teamHolo.setGravity(false);
        teamHolo.setMarker(true);
        ArmorStand teamHolo2 = (ArmorStand) shopLoc.getWorld().spawnEntity(teamLoc.clone().add(0, 1.8, 0), EntityType.ARMOR_STAND);
        teamHolo2.setSmall(true);
        teamHolo2.setCustomNameVisible(true);
        teamHolo2.setCustomName(color("&e&lRight Click"));
        teamHolo2.setVisible(false);
        teamHolo2.setGravity(false);
        teamHolo2.setMarker(true);
        holograms.add(shopHolo);
        holograms.add(teamHolo);
        holograms.add(shopHolo2);
        holograms.add(teamHolo2);

        // Randomly select a player as the shopkeeper skin
        if (!players.isEmpty()) {
            shopNPC.getTrait(SkinTrait.class).setSkinName(players.get((int) (Math.random() * players.size())).getName());
            teamNPC.getTrait(SkinTrait.class).setSkinName(players.get((int) (Math.random() * players.size())).getName());
        }
        if (players.isEmpty()) {
            bed = false;
            BlockState topState = teamInfo.getBedTop().getBlock().getState(), bottomState = teamInfo.getBedBottom().getBlock().getState();
            bottomState.setType(Material.AIR);
            topState.setType(Material.AIR);
            bottomState.update(true, false);
            topState.update(true, false);
        } else {
            Block topBlock = teamInfo.getBedTop().getBlock(), bottomBlock = teamInfo.getBedBottom().getBlock();
            BlockFace direction = bottomBlock.getFace(topBlock);
            BlockState topState = topBlock.getState(), bottomState = bottomBlock.getState();
            bottomState.setType(Material.BED_BLOCK);
            topState.setType(Material.BED_BLOCK);
            Bed bedTop = (Bed) topState.getData(), bedBottom = (Bed) bottomState.getData();
            bedTop.setHeadOfBed(true);
            bedTop.setFacingDirection(direction);
            topState.update(true, false);
            bedBottom.setHeadOfBed(false);
            bedBottom.setFacingDirection(direction);
            bottomState.update(true, false);
        }
    }

    public void reset() {
        if (teamGen != null) teamGen.reset();
        shopNPC.destroy();
        teamNPC.destroy();
        for (ArmorStand stand : holograms) {
            stand.remove();
        }
    }

    public void addPlayer(Player player) {
        this.players.add(player);
        teamPlayers.put(player.getUniqueId(), new GamePlayer(this, main.getProfileManager().getProfile(player.getUniqueId()), player));
    }

    public void checkBed() {
        if (teamPlayers.keySet().size() == 0) bed = false;
        if (!bed) {
            BlockState topState = teamInfo.getBedTop().getBlock().getState(), bottomState = teamInfo.getBedBottom().getBlock().getState();
            bottomState.setType(Material.AIR);
            topState.setType(Material.AIR);
            bottomState.update(true, false);
            topState.update(true, false);
        }
    }

    public Team getTeam() {
        return team;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Map<UUID, GamePlayer> getTeamPlayers() {
        return teamPlayers;
    }

    public NPC getShopNPC() {
        return shopNPC;
    }

    public void setShopNPC(NPC shopNPC) {
        this.shopNPC = shopNPC;
    }

    public NPC getTeamNPC() {
        return teamNPC;
    }

    public void setTeamNPC(NPC teamNPC) {
        this.teamNPC = teamNPC;
    }

    public boolean isBed() {
        return bed;
    }

    public void setBed(boolean bed) {
        this.bed = bed;
    }

    public boolean isSharpSword() {
        return sharpSword;
    }

    public void setSharpSword(boolean sharpSword) {
        this.sharpSword = sharpSword;
    }

    public boolean isHealPool() {
        return healPool;
    }

    public void setHealPool(boolean healPool) {
        this.healPool = healPool;
    }

    public boolean isDragonBuff() {
        return dragonBuff;
    }

    public void setDragonBuff(boolean dragonBuff) {
        this.dragonBuff = dragonBuff;
    }

    public int getGen() {
        return gen;
    }

    public void setGen(int gen) {
        this.gen = gen;
    }

    public int getHaste() {
        return haste;
    }

    public void setHaste(int haste) {
        this.haste = haste;
    }

    public int getProt() {
        return prot;
    }

    public void setProt(int prot) {
        this.prot = prot;
    }

    public TeamInfo getTeamInfo() {
        return teamInfo;
    }

    public TeamGen getTeamGen() {
        return teamGen;
    }

    public List<Integer> getTraps() {
        return traps;
    }

    public Game getGame() {
        return game;
    }

}
