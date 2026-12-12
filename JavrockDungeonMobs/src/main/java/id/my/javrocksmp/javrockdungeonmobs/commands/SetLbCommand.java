package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetLbCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public SetLbCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        plugin.getZoneManager().setLobbyLocation(player.getLocation());
        player.sendMessage(plugin.color("&aLokasi Lobby/Shop Dungeon (/shopdg) berhasil diatur!"));
        return true;
    }
}
