package id.my.javrocksmp.javrockdungeonmobs.managers;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ItemManager {

    private final JavrockDungeonMobs plugin;
    public final NamespacedKey dropIdKey;
    public final NamespacedKey dungeonGearKey;

    public ItemManager(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
        this.dropIdKey = new NamespacedKey(plugin, "dungeon_drop_id");
        this.dungeonGearKey = new NamespacedKey(plugin, "dungeon_gear_tier");
    }

    public ItemStack createDropItem(String dropKey, int amount) {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("drops." + dropKey);
        if (sec == null) return null;

        Material mat = Material.matchMaterial(sec.getString("material", "GOLD_NUGGET"));
        if (mat == null) mat = Material.GOLD_NUGGET;

        ItemStack item = new ItemStack(mat, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.color(sec.getString("name", dropKey)));
            List<String> lore = new ArrayList<>();
            for (String line : sec.getStringList("lore")) {
                lore.add(plugin.color(line));
            }
            meta.setLore(lore);
            meta.getPersistentDataContainer().set(dropIdKey, PersistentDataType.STRING, dropKey);
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getDropId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(dropIdKey, PersistentDataType.STRING);
    }

    public boolean isDungeonGear(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(dungeonGearKey, PersistentDataType.INTEGER);
    }

    public int countDropInInventory(Player player, String dropKey) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && dropKey.equals(getDropId(item))) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public boolean consumeDrop(Player player, String dropKey, int required) {
        if (countDropInInventory(player, dropKey) < required) return false;
        int remaining = required;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (item != null && dropKey.equals(getDropId(item))) {
                int take = Math.min(remaining, item.getAmount());
                item.setAmount(item.getAmount() - take);
                if (item.getAmount() <= 0) {
                    contents[i] = null;
                }
                remaining -= take;
            }
        }
        player.getInventory().setContents(contents);
        return true;
    }

    public void equipStarterKit(Player player) {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("kit");
        if (sec == null) return;

        player.getInventory().setHelmet(buildConfiguredPiece(sec.getConfigurationSection("helmet"), 0));
        player.getInventory().setChestplate(buildConfiguredPiece(sec.getConfigurationSection("chestplate"), 0));
        player.getInventory().setLeggings(buildConfiguredPiece(sec.getConfigurationSection("leggings"), 0));
        player.getInventory().setBoots(buildConfiguredPiece(sec.getConfigurationSection("boots"), 0));

        ItemStack sword = buildConfiguredPiece(sec.getConfigurationSection("sword"), 0);
        if (sword != null) {
            player.getInventory().addItem(sword);
        }
        ItemStack shield = buildConfiguredPiece(sec.getConfigurationSection("shield"), 0);
        if (shield != null) {
            if (player.getInventory().getItemInOffHand().getType().isAir()) {
                player.getInventory().setItemInOffHand(shield);
            } else {
                player.getInventory().addItem(shield);
            }
        }
        int foodAmt = sec.getInt("food-amount", 32);
        if (foodAmt > 0) {
            player.getInventory().addItem(new ItemStack(Material.COOKED_BEEF, foodAmt));
        }
    }

    public ItemStack buildConfiguredPiece(ConfigurationSection sec, int tier) {
        if (sec == null) return null;
        Material mat = Material.matchMaterial(sec.getString("material", "IRON_CHESTPLATE"));
        if (mat == null) mat = Material.IRON_CHESTPLATE;
        return createEnchantedGear(mat, sec.getString("name", "&bDungeon Gear"), sec.getConfigurationSection("enchants"), tier);
    }

    public ItemStack createEnchantedGear(Material mat, String displayName, ConfigurationSection enchSec, int tier) {
        ItemStack item = new ItemStack(mat, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.color(displayName));
            List<String> lore = new ArrayList<>();
            lore.add(plugin.color("&8Tier Peralatan: &e" + (tier == 0 ? "Starter Kit" : "Tier " + tier)));
            lore.add(plugin.color("&7Kekuatan penuh hanya aktif di dalam Zona Dungeon."));
            meta.setLore(lore);

            applyConfiguredEnchants(meta, enchSec);
            meta.getPersistentDataContainer().set(dungeonGearKey, PersistentDataType.INTEGER, tier);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void applyConfiguredEnchants(ItemMeta meta, ConfigurationSection enchSec) {
        if (meta == null || enchSec == null) return;
        int maxCap = plugin.getConfig().getInt("settings.max-dungeon-enchant-level", 30);
        for (String key : enchSec.getKeys(false)) {
            Enchantment ench = Enchantment.getByName(key.toUpperCase());
            if (ench == null) {
                ench = Enchantment.getByKey(NamespacedKey.minecraft(key.toLowerCase()));
            }
            if (ench != null) {
                int lvl = Math.min(maxCap, enchSec.getInt(key, 1));
                meta.addEnchant(ench, lvl, true);
            }
        }
    }

    public Set<String> getAllDropKeys() {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("drops");
        return sec == null ? Set.of() : sec.getKeys(false);
    }
}
