package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GateToCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public GateToCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        String prefix = plugin.getConfig().getString("settings.prefix", "&8[&b&lᴅᴜɴɢᴇᴏɴ&8] &r");

        if (args.length < 1) {
            player.sendMessage(plugin.color(prefix + "&eGunakan: /gateto <2-20 | lobby | 1 | dungeon1>"));
            return true;
        }

        String arg = args[0].toLowerCase();
        Location loc = player.getLocation().clone();

        if (arg.equals("lobby")) {
            plugin.getZoneManager().setLobbyGateLocation(loc);
            player.sendMessage(plugin.color(prefix + "&a✔ Portal Nether Lobby (muncul saat Boss Lv.20 kalah -> /shopdg) diset menghadap arah pandangan Anda!"));
            return true;
        }

        if (arg.equals("1") || arg.equals("dungeon1") || arg.equals("dg1")) {
            plugin.getZoneManager().setPermanentDungeon1Gate(loc);
            plugin.getDungeonManager().ensurePermanentGate1Built();
            player.sendMessage(plugin.color(prefix + "&a✔ Portal Nether Permanen (/dg) diset menghadap arah pandangan Anda!"));
            return true;
        }

        int targetLvl;
        try {
            targetLvl = Integer.parseInt(arg);
        } catch (NumberFormatException e) {
            player.sendMessage(plugin.color(prefix + "&cArgumen tidak valid. Gunakan 2-20, lobby, atau 1."));
            return true;
        }

        if (targetLvl < 2 || targetLvl > 20) {
            player.sendMessage(plugin.color(prefix + "&cLevel gate harus 2-20 (atau gunakan lobby / 1)."));
            return true;
        }

        plugin.getZoneManager().setGateLocation(targetLvl, loc);
        player.sendMessage(plugin.color(prefix + "&a✔ Gate Portal Nether menuju Level " + targetLvl + " diset menghadap arah pandangan Anda!"));
        return true;
    }
}
