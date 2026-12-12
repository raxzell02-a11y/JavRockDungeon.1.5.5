package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SafeZoneCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;
    private final int posIndex;

    public SafeZoneCommand(JavrockDungeonMobs plugin, int posIndex) {
        this.plugin = plugin;
        this.posIndex = posIndex;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        plugin.getZoneManager().setTempSafePos(player.getUniqueId(), posIndex, player.getLocation());
        player.sendMessage(plugin.color("&aPosisi " + posIndex + " untuk &eꜱᴀꜰᴇᴢᴏɴᴇ &aberhasil disimpan!"));
        if (plugin.getZoneManager().hasBothSafePos(player.getUniqueId())) {
            player.sendMessage(plugin.color("&b✔ Zona Safezone aktif (anti monster & isolasi inventory)."));
        }
        return true;
    }
}
