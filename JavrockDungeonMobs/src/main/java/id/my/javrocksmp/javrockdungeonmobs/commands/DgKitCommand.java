package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DgKitCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public DgKitCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        if (!plugin.getZoneManager().isInAnyProtectedZone(player.getLocation())) {
            player.sendMessage(plugin.color("&cKit Dungeon (/dgkit) hanya dapat diambil di dalam Zona Dungeon atau Safezone!"));
            return true;
        }
        long rem = plugin.getPlayerDataManager().getRemainingKitCooldown(player.getUniqueId());
        if (rem > 0 && !player.hasPermission("javrockdungeon.admin")) {
            player.sendMessage(plugin.color("&cTunggu &e" + rem + " detik &clagi untuk mengambil /dgkit kembali."));
            return true;
        }
        plugin.getItemManager().equipStarterKit(player);
        plugin.getPlayerDataManager().setKitUsed(player.getUniqueId());
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_IRON, 1f, 1f);
        player.sendMessage(plugin.color("&a✔ Kit Awal Dungeon (Full Iron Protection III-IV) berhasil dipasang!"));
        return true;
    }
}
