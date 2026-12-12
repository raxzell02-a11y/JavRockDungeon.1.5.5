package id.my.javrocksmp.javrockdungeonmobs.listeners;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import id.my.javrocksmp.javrockdungeonmobs.managers.GuiManager;
import id.my.javrocksmp.javrockdungeonmobs.managers.ItemManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class GuiNpcListener implements Listener {

    private final JavrockDungeonMobs plugin;
    public static final String NPC_TAG = "javrock_dungeon_npc";

    public GuiNpcListener(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onNpcInteract(PlayerInteractEntityEvent event) {
        Entity target = event.getRightClicked();
        if (target instanceof Villager) {
            NamespacedKey npcKey = new NamespacedKey(plugin, NPC_TAG);
            if (target.getPersistentDataContainer().has(npcKey, PersistentDataType.BYTE)) {
                event.setCancelled(true);
                plugin.getGuiManager().openNpcTradeMenu(event.getPlayer());
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();

        if (!title.equals(GuiManager.TITLE_DG_MENU)
                && !title.equals(GuiManager.TITLE_NPC_MENU)
                && !title.equals(GuiManager.TITLE_CATALOG)) {
            return;
        }

        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        GuiManager gm = plugin.getGuiManager();
        String action = clicked.getItemMeta().getPersistentDataContainer().get(gm.actionKey, PersistentDataType.STRING);
        String targetId = clicked.getItemMeta().getPersistentDataContainer().get(gm.targetIdKey, PersistentDataType.STRING);
        if (action == null) return;

        switch (action) {
            case "START" -> {
                player.closeInventory();
                Location startLoc = plugin.getZoneManager().getDungeonSpawn(1);
                if (startLoc == null) {
                    player.sendMessage(plugin.color("&cTitik spawn Dungeon Level 1 belum diatur oleh Admin (/setdg 1)."));
                    return;
                }
                if (!plugin.getZoneManager().isInAnyProtectedZone(player.getLocation())) {
                    plugin.getPlayerDataManager().setPreDungeonLocation(player.getUniqueId(), player.getLocation());
                }
                player.teleport(startLoc);
                player.playSound(startLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
            }
            case "CONTINUE" -> {
                player.closeInventory();
                int cp = plugin.getPlayerDataManager().getCheckpoint(player.getUniqueId());
                if (cp <= 0) cp = 1;
                Location cpLoc = plugin.getZoneManager().getDungeonSpawn(cp);
                if (cpLoc == null) {
                    player.sendMessage(plugin.color("&cTitik spawn Dungeon Level " + cp + " belum diatur oleh Admin."));
                    return;
                }
                if (!plugin.getZoneManager().isInAnyProtectedZone(player.getLocation())) {
                    plugin.getPlayerDataManager().setPreDungeonLocation(player.getUniqueId(), player.getLocation());
                }
                player.teleport(cpLoc);
                player.playSound(cpLoc, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
                player.sendMessage(plugin.color("&aMelanjutkan dari Checkpoint &eᴅᴜɴɢᴇᴏɴ ʟᴇᴠᴇʟ " + cp + "&a!"));
            }
            case "LEAVE" -> {
                player.closeInventory();
                handleLeaveDungeon(player);
            }
            case "TRADE_ITEM" -> handleTradeItem(player, targetId);
            case "UPGRADE_ARMOR" -> handleUpgradeArmor(player, Integer.parseInt(targetId));
            case "UPGRADE_WEAPON" -> handleUpgradeWeapon(player, Integer.parseInt(targetId));
        }
    }

    private void handleLeaveDungeon(Player player) {
        Location returnLoc = plugin.getPlayerDataManager().getPreDungeonLocation(player.getUniqueId());
        if (returnLoc != null && returnLoc.getWorld() != null) {
            player.teleport(returnLoc);
            plugin.getInventoryManager().switchToOutsideInventory(player);
            player.playSound(returnLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.9f);
            player.sendMessage(plugin.msg("leave-success"));
            return;
        }

        if (plugin.getConfig().getBoolean("settings.leave-menu.run-back-command", true)) {
            String backCmd = plugin.getConfig().getString("settings.leave-menu.back-command", "back");
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "sudo " + player.getName() + " " + backCmd);
            if (plugin.getZoneManager().isInAnyProtectedZone(player.getLocation())) {
                player.performCommand(backCmd);
            }
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!plugin.getZoneManager().isInAnyProtectedZone(player.getLocation())) {
                    plugin.getInventoryManager().switchToOutsideInventory(player);
                    player.sendMessage(plugin.msg("leave-success"));
                } else {
                    player.sendMessage(plugin.msg("no-return-location"));
                }
            }, 5L);
        } else {
            player.sendMessage(plugin.msg("no-return-location"));
        }
    }

    private void handleTradeItem(Player player, String tradeKey) {
        ConfigurationSection t = plugin.getConfig().getConfigurationSection("trades." + tradeKey);
        if (t == null) return;

        String costDrop = t.getString("cost-drop", "dungeon_coin");
        int costAmt = t.getInt("cost-amount", 1);
        ItemManager im = plugin.getItemManager();

        if (!im.consumeDrop(player, costDrop, costAmt)) {
            player.sendMessage(plugin.color("&cBahan drop Anda tidak mencukupi untuk penukaran ini!"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        Material mat = Material.matchMaterial(t.getString("result-material", "COOKED_BEEF"));
        if (mat == null) mat = Material.COOKED_BEEF;
        ItemStack reward = new ItemStack(mat, Math.max(1, t.getInt("result-amount", 1)));
        ItemMeta meta = reward.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.color(t.getString("name", tradeKey)));
            im.applyConfiguredEnchants(meta, t.getConfigurationSection("enchants"));
            if (t.contains("enchants")) {
                meta.getPersistentDataContainer().set(im.dungeonGearKey, PersistentDataType.INTEGER, 5);
            }
            reward.setItemMeta(meta);
        }
        player.getInventory().addItem(reward);
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1f, 1.2f);
        player.sendMessage(plugin.color("&aBerhasil menukar item: " + t.getString("name")));
    }

    private void handleUpgradeArmor(Player player, int tier) {
        ConfigurationSection aSec = plugin.getConfig().getConfigurationSection("armor-upgrades." + tier);
        if (aSec == null) return;

        String costDrop = aSec.getString("cost-drop", "moss_essence");
        int costAmt = aSec.getInt("cost-amount", 4);
        int coinCost = aSec.getInt("coin-cost", 5);
        ItemManager im = plugin.getItemManager();

        if (im.countDropInInventory(player, costDrop) < costAmt || im.countDropInInventory(player, "dungeon_coin") < coinCost) {
            player.sendMessage(plugin.color("&cBahan drop atau Koin Dungeon Anda belum cukup untuk Upgrade Armor Tier " + tier + "!"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        im.consumeDrop(player, costDrop, costAmt);
        im.consumeDrop(player, "dungeon_coin", coinCost);

        String tierName = aSec.getString("tier-name", "Armor Tier " + tier);
        ConfigurationSection ench = aSec.getConfigurationSection("enchants");

        Material hMat = Material.matchMaterial(aSec.getString("helmet", "DIAMOND_HELMET"));
        Material cMat = Material.matchMaterial(aSec.getString("chestplate", "DIAMOND_CHESTPLATE"));
        Material lMat = Material.matchMaterial(aSec.getString("leggings", "DIAMOND_LEGGINGS"));
        Material bMat = Material.matchMaterial(aSec.getString("boots", "DIAMOND_BOOTS"));

        player.getInventory().setHelmet(im.createEnchantedGear(hMat, tierName + " &7(Helm)", ench, tier));
        player.getInventory().setChestplate(im.createEnchantedGear(cMat, tierName + " &7(Zirah)", ench, tier));
        player.getInventory().setLeggings(im.createEnchantedGear(lMat, tierName + " &7(Celana)", ench, tier));
        player.getInventory().setBoots(im.createEnchantedGear(bMat, tierName + " &7(Boots)", ench, tier));

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1f, 1.2f);
        player.sendMessage(plugin.color("&a&lUPGRADE BERHASIL! &fAnda mengenakan " + tierName + "&f!"));
    }

    private void handleUpgradeWeapon(Player player, int tier) {
        ConfigurationSection wSec = plugin.getConfig().getConfigurationSection("weapon-upgrades." + tier);
        if (wSec == null) return;

        String costDrop = wSec.getString("cost-drop", "rusty_core");
        int costAmt = wSec.getInt("cost-amount", 4);
        int coinCost = wSec.getInt("coin-cost", 5);
        ItemManager im = plugin.getItemManager();

        if (im.countDropInInventory(player, costDrop) < costAmt || im.countDropInInventory(player, "dungeon_coin") < coinCost) {
            player.sendMessage(plugin.color("&cBahan drop atau Koin Dungeon Anda belum cukup untuk Upgrade Senjata Tier " + tier + "!"));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        im.consumeDrop(player, costDrop, costAmt);
        im.consumeDrop(player, "dungeon_coin", coinCost);

        String tierName = wSec.getString("tier-name", "Weapon Tier " + tier);
        Material mat = Material.matchMaterial(wSec.getString("material", "DIAMOND_SWORD"));
        ItemStack sword = im.createEnchantedGear(mat, tierName, wSec.getConfigurationSection("enchants"), tier);
        player.getInventory().addItem(sword);

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1f, 1.3f);
        player.sendMessage(plugin.color("&a&lUPGRADE SENJATA BERHASIL! &fAnda mendapatkan " + tierName + "&f!"));
    }
}
