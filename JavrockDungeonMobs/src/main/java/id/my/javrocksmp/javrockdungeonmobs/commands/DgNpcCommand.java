package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import id.my.javrocksmp.javrockdungeonmobs.listeners.GuiNpcListener;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;

public class DgNpcCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public DgNpcCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;
        Villager v = (Villager) player.getWorld().spawnEntity(player.getLocation(), EntityType.VILLAGER);
        v.setCustomName(plugin.color("&6&lᴘᴀɴᴅᴀɪ ʙᴇsɪ & ᴘᴇɴᴜᴋᴀʀ ᴅᴜɴɢᴇᴏɴ"));
        v.setCustomNameVisible(true);
        v.setAI(false);
        v.setInvulnerable(true);
        v.setSilent(true);
        v.setProfession(Villager.Profession.WEAPONSMITH);
        v.getPersistentDataContainer().set(new NamespacedKey(plugin, GuiNpcListener.NPC_TAG), PersistentDataType.BYTE, (byte) 1);

        player.sendMessage(plugin.color("&a✔ NPC Trading & Upgrade Dungeon berhasil di-spawn di lokasi Anda!"));
        return true;
    }
}
