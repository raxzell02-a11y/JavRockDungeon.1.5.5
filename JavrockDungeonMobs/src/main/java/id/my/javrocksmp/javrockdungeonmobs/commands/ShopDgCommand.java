package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShopDgCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public ShopDgCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        Location lb = plugin.getZoneManager().getLobbyLocation();
        if (lb == null) {
            player.sendMessage(plugin.color("&cLobby/Shop Dungeon belum diatur oleh Admin (/setlb)."));
            return true;
        }
        if (!plugin.getZoneManager().isInAnyProtectedZone(player.getLocation())) {
            plugin.getPlayerDataManager().setPreDungeonLocation(player.getUniqueId(), player.getLocation());
        }
        player.teleport(lb);
        player.playSound(lb, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.1f);
        player.sendMessage(plugin.color("&bSelamat datang di &eʟᴏʙʙʏ / sʜᴏᴘ ᴅᴜɴɢᴇᴏɴ&b!"));
        return true;
    }
}
