package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DungeonCatalogCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public DungeonCatalogCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        plugin.getGuiManager().openCatalogMenu(player);
        return true;
    }
}
