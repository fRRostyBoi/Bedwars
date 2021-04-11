package me.thatonerr.bedwars.commands;

import me.thatonerr.bedwars.Main;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.List;

public abstract class Command implements TabExecutor {

    protected Main main;

    public Command(Main main, String name) {
        this.main = main;
        PluginCommand command = main.getCommand(name);
        command.setExecutor(this);
        command.setTabCompleter(this);
    };

    public abstract void execute(Player player, String[] args);

    @Override
    public boolean onCommand(CommandSender sender, org.bukkit.command.Command cmd, String alias, String[] args) {
        if (sender instanceof Player) {
            execute((Player) sender, args);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, org.bukkit.command.Command cmd, String alias, String[] args) {
        return null;
    }

}
