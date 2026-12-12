package id.my.javrocksmp.javrockdungeonmobs.managers;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class GuiManager {

    private final JavrockDungeonMobs plugin;
    public final NamespacedKey actionKey;
    public final NamespacedKey targetIdKey;

    public static final String TITLE_DG_MENU = "§8§l[§b§lᴅᴜɴɢᴇᴏɴ ᴍᴇɴᴜ§8§l]";
    public static final String TITLE_NPC_MENU = "§8§l[§6§lᴛʀᴀᴅɪɴɢ & ᴜᴘɢʀᴀᴅᴇ ᴅᴜɴɢᴇᴏɴ§8§l]";
    public static final String TITLE_CATALOG = "§8§l[§e§lᴋᴀᴛᴀʟᴏɢ ᴅʀᴏᴘ & ᴜᴘɢʀᴀᴅᴇ§8§l]";

    public GuiManager(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
        this.actionKey = new NamespacedKey(plugin, "gui_action");
        this.targetIdKey = new NamespacedKey(plugin, "gui_target_id");
    }

    // Menu /dg: Tombol Start / Continue + Tombol Leave (Keluar Dungeon)
    public void openDgStartMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, TITLE_DG_MENU);
        fillGlass(inv);

        PlayerDataManager pdm = plugin.getPlayerDataManager();
        int cp = pdm.getCheckpoint(player.getUniqueId());
        boolean hasCp = cp > 0;
        boolean leaveEnabled = plugin.getConfig().getBoolean("settings.leave-menu.enabled", true);

        ItemStack mainBtn = new ItemStack(hasCp ? Material.ENDER_EYE : Material.IRON_SWORD);
        ItemMeta meta = mainBtn.getItemMeta();
        if (meta != null) {
            if (hasCp) {
                meta.setDisplayName(plugin.color("&a&lᴄᴏɴᴛɪɴᴜᴇ &7(ʟᴇᴠᴇʟ " + cp + ")"));
                meta.setLore(List.of(
                        plugin.color("&7Anda memiliki checkpoint aktif di &eʟᴇᴠᴇʟ " + cp + "&7."),
                        plugin.color("&eKlik untuk melanjutkan petualangan dungeon!")
                ));
                meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, "CONTINUE");
            } else {
                meta.setDisplayName(plugin.color("&b&lꜱᴛᴀʀᴛ ᴅᴜɴɢᴇᴏɴ &7(ʟᴇᴠᴇʟ 1)"));
                meta.setLore(List.of(
                        plugin.color("&7Mulai penjelajahan dari &eᴅᴜɴɢᴇᴏɴ ʟᴇᴠᴇʟ 1&7."),
                        plugin.color("&7Auto Checkpoint aktif di &eLv. 5, 10, & 15&7."),
                        plugin.color("&eKlik untuk masuk ke Dungeon!")
                ));
                meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, "START");
            }
            mainBtn.setItemMeta(meta);
        }

        if (leaveEnabled) {
            inv.setItem(11, mainBtn);

            Material leaveMat = Material.matchMaterial(plugin.getConfig().getString("settings.leave-menu.button-material", "BARRIER"));
            if (leaveMat == null) leaveMat = Material.BARRIER;
            ItemStack leaveBtn = new ItemStack(leaveMat);
            ItemMeta lMeta = leaveBtn.getItemMeta();
            if (lMeta != null) {
                lMeta.setDisplayName(plugin.color(plugin.getConfig().getString("settings.leave-menu.button-name", "&c&lʟᴇᴀᴠᴇ ᴅᴜɴɢᴇᴏɴ &7(ᴋᴇʟᴜᴀʀ)")));
                List<String> lLore = new ArrayList<>();
                for (String line : plugin.getConfig().getStringList("settings.leave-menu.button-lore")) {
                    lLore.add(plugin.color(line));
                }
                lMeta.setLore(lLore);
                lMeta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, "LEAVE");
                leaveBtn.setItemMeta(lMeta);
            }
            inv.setItem(15, leaveBtn);
        } else {
            inv.setItem(13, mainBtn);
        }

        player.openInventory(inv);
    }

    // Menu NPC Trading (termasuk Elytra, Mace, Fireworks, Totem, EGAP, Makanan) & 5 Tier Upgrade
    public void openNpcTradeMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE_NPC_MENU);
        fillGlass(inv);

        int[] tradeSlots = {9, 10, 11, 12, 13, 14, 15, 16, 17, 21, 23};
        ConfigurationSection tradesSec = plugin.getConfig().getConfigurationSection("trades");
        if (tradesSec != null) {
            int idx = 0;
            for (String key : tradesSec.getKeys(false)) {
                if (idx >= tradeSlots.length) break;
                ConfigurationSection t = tradesSec.getConfigurationSection(key);
                Material mat = Material.matchMaterial(t.getString("result-material", "COOKED_BEEF"));
                if (mat == null) mat = Material.COOKED_BEEF;
                String costDrop = t.getString("cost-drop", "dungeon_coin");
                int costAmt = t.getInt("cost-amount", 1);
                String costName = plugin.getConfig().getString("drops." + costDrop + ".name", costDrop);

                ItemStack icon = new ItemStack(mat, Math.max(1, t.getInt("result-amount", 1)));
                ItemMeta meta = icon.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName(plugin.color(t.getString("name", key)));
                    List<String> lore = new ArrayList<>();
                    ConfigurationSection ench = t.getConfigurationSection("enchants");
                    if (ench != null) {
                        for (String eKey : ench.getKeys(false)) {
                            lore.add(plugin.color("  &b• " + eKey + " " + ench.getInt(eKey)));
                        }
                    }
                    lore.add(plugin.color("&7Biaya Tukar: &e" + costAmt + "x " + costName));
                    lore.add(plugin.color("&aKlik untuk menukar item!"));
                    meta.setLore(lore);
                    plugin.getItemManager().applyConfiguredEnchants(meta, ench);
                    meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, "TRADE_ITEM");
                    meta.getPersistentDataContainer().set(targetIdKey, PersistentDataType.STRING, key);
                    icon.setItemMeta(meta);
                }
                inv.setItem(tradeSlots[idx++], icon);
            }
        }

        // Baris 3 (Slot 29..33): 5 Tier Upgrade Armor
        for (int tier = 1; tier <= 5; tier++) {
            ConfigurationSection aSec = plugin.getConfig().getConfigurationSection("armor-upgrades." + tier);
            if (aSec == null) continue;
            Material mat = Material.matchMaterial(aSec.getString("chestplate", "DIAMOND_CHESTPLATE"));
            if (mat == null) mat = Material.DIAMOND_CHESTPLATE;
            String costDrop = aSec.getString("cost-drop", "moss_essence");
            int costAmt = aSec.getInt("cost-amount", 4);
            int coinCost = aSec.getInt("coin-cost", 5);
            String costName = plugin.getConfig().getString("drops." + costDrop + ".name", costDrop);
            String coinName = plugin.getConfig().getString("drops.dungeon_coin.name", "Koin Dungeon");

            ItemStack icon = new ItemStack(mat);
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(plugin.color(aSec.getString("tier-name", "Armor Tier " + tier)));
                List<String> lore = new ArrayList<>();
                lore.add(plugin.color("&7Memberikan 1 Set Full Armor:"));
                ConfigurationSection ench = aSec.getConfigurationSection("enchants");
                if (ench != null) {
                    for (String eKey : ench.getKeys(false)) {
                        lore.add(plugin.color("  &b• " + eKey + " " + ench.getInt(eKey)));
                    }
                }
                lore.add(plugin.color("&7Syarat Bahan:"));
                lore.add(plugin.color("  &e- " + costAmt + "x " + costName));
                lore.add(plugin.color("  &e- " + coinCost + "x " + coinName));
                lore.add(plugin.color("&aKlik untuk Upgrade Armor!"));
                meta.setLore(lore);
                meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, "UPGRADE_ARMOR");
                meta.getPersistentDataContainer().set(targetIdKey, PersistentDataType.STRING, String.valueOf(tier));
                icon.setItemMeta(meta);
            }
            inv.setItem(28 + tier, icon);
        }

        // Baris 4 (Slot 38..42): 5 Tier Upgrade Senjata / Tools
        for (int tier = 1; tier <= 5; tier++) {
            ConfigurationSection wSec = plugin.getConfig().getConfigurationSection("weapon-upgrades." + tier);
            if (wSec == null) continue;
            Material mat = Material.matchMaterial(wSec.getString("material", "DIAMOND_SWORD"));
            if (mat == null) mat = Material.DIAMOND_SWORD;
            String costDrop = wSec.getString("cost-drop", "rusty_core");
            int costAmt = wSec.getInt("cost-amount", 4);
            int coinCost = wSec.getInt("coin-cost", 5);
            String costName = plugin.getConfig().getString("drops." + costDrop + ".name", costDrop);
            String coinName = plugin.getConfig().getString("drops.dungeon_coin.name", "Koin Dungeon");

            ItemStack icon = new ItemStack(mat);
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(plugin.color(wSec.getString("tier-name", "Weapon Tier " + tier)));
                List<String> lore = new ArrayList<>();
                lore.add(plugin.color("&7Menempa Senjata Dungeon:"));
                ConfigurationSection ench = wSec.getConfigurationSection("enchants");
                if (ench != null) {
                    for (String eKey : ench.getKeys(false)) {
                        lore.add(plugin.color("  &c• " + eKey + " " + ench.getInt(eKey)));
                    }
                }
                lore.add(plugin.color("&7Syarat Bahan:"));
                lore.add(plugin.color("  &e- " + costAmt + "x " + costName));
                lore.add(plugin.color("  &e- " + coinCost + "x " + coinName));
                lore.add(plugin.color("&aKlik untuk Upgrade Senjata!"));
                meta.setLore(lore);
                meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, "UPGRADE_WEAPON");
                meta.getPersistentDataContainer().set(targetIdKey, PersistentDataType.STRING, String.valueOf(tier));
                icon.setItemMeta(meta);
            }
            inv.setItem(37 + tier, icon);
        }

        player.openInventory(inv);
    }

    public void openCatalogMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE_CATALOG);
        fillGlass(inv);

        ItemManager im = plugin.getItemManager();
        int slot = 0;
        for (String dropKey : im.getAllDropKeys()) {
            if (slot >= 18) break;
            ItemStack item = im.createDropItem(dropKey, 1);
            if (item != null) {
                ItemMeta meta = item.getItemMeta();
                List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
                int minLvl = plugin.getConfig().getInt("drops." + dropKey + ".min-level", 1);
                double chance = plugin.getConfig().getDouble("drops." + dropKey + ".chance", 0.5) * 100.0;
                lore.add(plugin.color("&8Muncul mulai: &bLv." + minLvl + " &7(" + String.format("%.0f", chance) + "%)"));
                meta.setLore(lore);
                item.setItemMeta(meta);
                inv.setItem(slot++, item);
            }
        }

        for (int tier = 1; tier <= 5; tier++) {
            ConfigurationSection aSec = plugin.getConfig().getConfigurationSection("armor-upgrades." + tier);
            if (aSec == null) continue;
            Material mat = Material.matchMaterial(aSec.getString("chestplate", "DIAMOND_CHESTPLATE"));
            ItemStack icon = new ItemStack(mat != null ? mat : Material.DIAMOND_CHESTPLATE);
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName(plugin.color(aSec.getString("tier-name")));
            List<String> lore = new ArrayList<>();
            ConfigurationSection ench = aSec.getConfigurationSection("enchants");
            if (ench != null) {
                for (String eKey : ench.getKeys(false)) {
                    lore.add(plugin.color("&b• " + eKey + " " + ench.getInt(eKey)));
                }
            }
            meta.setLore(lore);
            icon.setItemMeta(meta);
            inv.setItem(28 + tier, icon);
        }

        for (int tier = 1; tier <= 5; tier++) {
            ConfigurationSection wSec = plugin.getConfig().getConfigurationSection("weapon-upgrades." + tier);
            if (wSec == null) continue;
            Material mat = Material.matchMaterial(wSec.getString("material", "DIAMOND_SWORD"));
            ItemStack icon = new ItemStack(mat != null ? mat : Material.DIAMOND_SWORD);
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName(plugin.color(wSec.getString("tier-name")));
            List<String> lore = new ArrayList<>();
            ConfigurationSection ench = wSec.getConfigurationSection("enchants");
            if (ench != null) {
                for (String eKey : ench.getKeys(false)) {
                    lore.add(plugin.color("&c• " + eKey + " " + ench.getInt(eKey)));
                }
            }
            meta.setLore(lore);
            icon.setItemMeta(meta);
            inv.setItem(37 + tier, icon);
        }

        player.openInventory(inv);
    }

    private void fillGlass(Inventory inv) {
        ItemStack pane = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            pane.setItemMeta(meta);
        }
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, pane);
        }
    }
}
