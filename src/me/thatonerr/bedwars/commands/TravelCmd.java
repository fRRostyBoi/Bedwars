package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import static me.thatonerr.bedwars.Utils.msgPlayer;

public class TravelCmd extends Command {

    public TravelCmd(Main main) {
        super(main, "travel");
    }

    @Override
    public void execute(Player player, String[] args) {
        if (args.length == 0) {
            msgPlayer(player, "&fInvalid command arguments!");
            return;
        }
        World world = Bukkit.createWorld(new WorldCreator(args[0]));
        player.teleport(world.getSpawnLocation());
        msgPlayer(player, "&fTravelled to &d" + world.getName());
    }

}
