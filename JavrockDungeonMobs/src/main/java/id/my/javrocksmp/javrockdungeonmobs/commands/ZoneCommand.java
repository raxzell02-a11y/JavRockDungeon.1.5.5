package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ZoneCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;
    private final int posIndex;

    public ZoneCommand(JavrockDungeonMobs plugin, int posIndex) {
        this.plugin = plugin;
        this.posIndex = posIndex;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        if (args.length < 1) {
            player.sendMessage(plugin.color("&cGunakan: /dgpos" + posIndex + " dungeon1 .. dungeon20"));
            return true;
        }
        String arg = args[0].toLowerCase().replace("dungeon", "");
        int level;
        try {
            level = Integer.parseInt(arg);
        } catch (NumberFormatException e) {
            player.sendMessage(plugin.color("&cFormat salah! Contoh: /dgpos" + posIndex + " dungeon1"));
            return true;
        }
        if (level < 1 || level > 20) {
            player.sendMessage(plugin.color("&cLevel dungeon harus antara 1 sampai 20."));
            return true;
        }

        plugin.getZoneManager().setTempDgPos(player.getUniqueId(), level, posIndex, player.getLocation());
        player.sendMessage(plugin.color("&aPosisi " + posIndex + " untuk &eᴅᴜɴɢᴇᴏɴ " + level + " &aberhasil disimpan!"));
        if (plugin.getZoneManager().hasBothDgPos(player.getUniqueId(), level)) {
            player.sendMessage(plugin.color("&b✔ Zona Dungeon Level " + level + " aktif & siap memunculkan monster!"));
        }
        return true;
    }
}
