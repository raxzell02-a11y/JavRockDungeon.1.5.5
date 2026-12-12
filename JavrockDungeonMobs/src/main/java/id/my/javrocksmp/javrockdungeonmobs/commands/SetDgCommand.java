package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetDgCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public SetDgCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        if (args.length < 1) {
            player.sendMessage(plugin.color("&cGunakan: /setdg <1..20>"));
            return true;
        }
        int level;
        try {
            level = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            player.sendMessage(plugin.color("&cMasukkan angka 1 sampai 20."));
            return true;
        }
        if (level < 1 || level > 20) {
            player.sendMessage(plugin.color("&cLevel harus 1 sampai 20."));
            return true;
        }
        plugin.getZoneManager().setDungeonSpawn(level, player.getLocation());
        player.sendMessage(plugin.color("&aTitik spawn player untuk &eᴅᴜɴɢᴇᴏɴ ʟᴇᴠᴇʟ " + level + " &aberhasil diatur!"));
        return true;
    }
}
