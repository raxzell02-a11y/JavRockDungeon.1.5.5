package id.my.javrocksmp.javrockdungeonmobs.listeners;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import id.my.javrocksmp.javrockdungeonmobs.managers.ItemManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DungeonCombatListener implements Listener {

    private final JavrockDungeonMobs plugin;

    public DungeonCombatListener(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMobDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Integer lvl = entity.getPersistentDataContainer().get(plugin.getDungeonManager().mobLevelKey, PersistentDataType.INTEGER);
        if (lvl == null) return;

        Byte bossFlag = entity.getPersistentDataContainer().get(plugin.getDungeonManager().isBossKey, PersistentDataType.BYTE);
        boolean isBoss = bossFlag != null && bossFlag == 1;

        event.getDrops().clear();

        List<ItemStack> generatedDrops = new ArrayList<>();
        ItemManager im = plugin.getItemManager();
        ConfigurationSection dropsSec = plugin.getConfig().getConfigurationSection("drops");
        if (dropsSec != null) {
            for (String key : dropsSec.getKeys(false)) {
                ConfigurationSection d = dropsSec.getConfigurationSection(key);
                if (d == null) continue;

                boolean bossOnly = d.getBoolean("boss-only", false);
                if (bossOnly && !isBoss) continue;

                int minLvl = d.getInt("min-level", 1);
                if (lvl < minLvl) continue;

                double chance = d.getDouble("chance", 0.5);
                if (isBoss && !bossOnly) {
                    chance = Math.min(1.0, chance * 1.5);
                }

                if (ThreadLocalRandom.current().nextDouble() <= chance) {
                    int minAmt = d.getInt("min-amount", 1);
                    int maxAmt = d.getInt("max-amount", 1);
                    int amt = minAmt >= maxAmt ? minAmt : ThreadLocalRandom.current().nextInt(minAmt, maxAmt + 1);
                    if (isBoss && !bossOnly) amt += 1;

                    ItemStack dropItem = im.createDropItem(key, amt);
                    if (dropItem != null) {
                        generatedDrops.add(dropItem);
                    }
                }
            }
        }

        // Auto-inventory drop to killer; overflow drops to ground
        Player killer = entity.getKiller();
        List<ItemStack> remaining = new ArrayList<>();
        for (ItemStack drop : generatedDrops) {
            if (drop == null || drop.getType().isAir()) continue;
            if (killer != null) {
                HashMap<Integer, ItemStack> overflow = killer.getInventory().addItem(drop);
                if (!overflow.isEmpty()) {
                    remaining.addAll(overflow.values());
                }
            } else {
                remaining.add(drop);
            }
        }
        event.getDrops().addAll(remaining);

        plugin.getDungeonManager().onDungeonMobDeath(entity, killer);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerPortal(PlayerPortalEvent event) {
        var zm = plugin.getZoneManager();
        var from = event.getFrom();
        if (from.getWorld() == null) return;
        if (zm.isInAnyProtectedZone(from) || from.getWorld().getName().toLowerCase().contains("dungeon")) {
            event.setCancelled(true);
            return;
        }
        var g1 = zm.getPermanentDungeon1Gate();
        if (g1 != null && g1.getWorld() != null && g1.getWorld().equals(from.getWorld()) && g1.distanceSquared(from) <= 64.0) {
            event.setCancelled(true);
            return;
        }
        var lg = zm.getLobbyGateLocation();
        if (lg != null && lg.getWorld() != null && lg.getWorld().equals(from.getWorld()) && lg.distanceSquared(from) <= 64.0) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeathInDungeon(PlayerDeathEvent event) {
        Player p = event.getEntity();
        var zm = plugin.getZoneManager();
        if (zm.getDungeonLevelAt(p.getLocation()) != -1 || zm.isInSafeZone(p.getLocation())) {
            event.setKeepInventory(true);
            event.getDrops().clear();
            event.setKeepLevel(true);
            event.setDroppedExp(0);
        }
    }
}
