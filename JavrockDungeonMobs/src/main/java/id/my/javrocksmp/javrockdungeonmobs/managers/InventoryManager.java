package id.my.javrocksmp.javrockdungeonmobs.managers;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class InventoryManager {

    private final JavrockDungeonMobs plugin;
    private final File folder;
    private final Set<UUID> inDungeonMode = new HashSet<>();

    public InventoryManager(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "inventories");
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    public boolean isInDungeonMode(UUID uuid) {
        return inDungeonMode.contains(uuid);
    }

    public void switchToDungeonInventory(Player player) {
        UUID uuid = player.getUniqueId();
        if (inDungeonMode.contains(uuid)) return;

        File f = new File(folder, uuid + ".yml");
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);

        cfg.set("outside.contents", player.getInventory().getContents());
        cfg.set("outside.armor", player.getInventory().getArmorContents());
        cfg.set("outside.offhand", player.getInventory().getItemInOffHand());

        player.getInventory().clear();
        if (cfg.contains("dungeon.contents")) {
            List<?> contents = cfg.getList("dungeon.contents");
            if (contents != null) {
                player.getInventory().setContents(contents.toArray(new ItemStack[0]));
            }
            List<?> armor = cfg.getList("dungeon.armor");
            if (armor != null) {
                player.getInventory().setArmorContents(armor.toArray(new ItemStack[0]));
            }
            ItemStack offhand = cfg.getItemStack("dungeon.offhand");
            if (offhand != null) {
                player.getInventory().setItemInOffHand(offhand);
            }
        }

        try {
            cfg.save(f);
        } catch (IOException e) {
            e.printStackTrace();
        }

        inDungeonMode.add(uuid);
        player.sendMessage(plugin.msg("inv-stored"));
    }

    public void switchToOutsideInventory(Player player) {
        UUID uuid = player.getUniqueId();
        if (!inDungeonMode.contains(uuid)) return;

        File f = new File(folder, uuid + ".yml");
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);

        cfg.set("dungeon.contents", player.getInventory().getContents());
        cfg.set("dungeon.armor", player.getInventory().getArmorContents());
        cfg.set("dungeon.offhand", player.getInventory().getItemInOffHand());

        player.getInventory().clear();
        if (cfg.contains("outside.contents")) {
            List<?> contents = cfg.getList("outside.contents");
            if (contents != null) {
                player.getInventory().setContents(contents.toArray(new ItemStack[0]));
            }
            List<?> armor = cfg.getList("outside.armor");
            if (armor != null) {
                player.getInventory().setArmorContents(armor.toArray(new ItemStack[0]));
            }
            ItemStack offhand = cfg.getItemStack("outside.offhand");
            if (offhand != null) {
                player.getInventory().setItemInOffHand(offhand);
            }
        }

        try {
            cfg.save(f);
        } catch (IOException e) {
            e.printStackTrace();
        }

        inDungeonMode.remove(uuid);
        player.sendMessage(plugin.msg("inv-restored"));
    }
}
