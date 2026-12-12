package id.my.javrocksmp.javrockdungeonmobs.listeners;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import id.my.javrocksmp.javrockdungeonmobs.models.BoundingBox;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;

public class ZoneProtectionListener implements Listener {

    private final JavrockDungeonMobs plugin;

    public ZoneProtectionListener(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    private boolean isAdminBypass(Player player) {
        return player != null && (player.isOp() || player.hasPermission("javrockdungeon.admin"));
    }

    // =========================================================================
    // PROTEKSI BLOK DI SAFEZONE & ZONA DUNGEON (PRIORITAS HIGHEST MENGALAHKAN WORLDGUARD)
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        Player player = event.getPlayer();
        if (isAdminBypass(player)) return;

        if (plugin.getZoneManager().isInAnyProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("block-protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        Player player = event.getPlayer();
        if (isAdminBypass(player)) return;

        if (plugin.getZoneManager().isInAnyProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("block-protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        Player player = event.getPlayer();
        if (isAdminBypass(player)) return;

        Location target = event.getBlockClicked().getRelative(event.getBlockFace()).getLocation();
        if (plugin.getZoneManager().isInAnyProtectedZone(target)) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("block-protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBucketFill(PlayerBucketFillEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        Player player = event.getPlayer();
        if (isAdminBypass(player)) return;

        if (plugin.getZoneManager().isInAnyProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("block-protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onHangingBreak(HangingBreakByEntityEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        if (event.getRemover() instanceof Player player && isAdminBypass(player)) return;

        if (plugin.getZoneManager().isInAnyProtectedZone(event.getEntity().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onHangingPlace(HangingPlaceEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        Player player = event.getPlayer();
        if (isAdminBypass(player)) return;

        if (plugin.getZoneManager().isInAnyProtectedZone(event.getEntity().getLocation())) {
            event.setCancelled(true);
            if (player != null) player.sendMessage(plugin.msg("block-protected"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        event.blockList().removeIf(b -> plugin.getZoneManager().isInAnyProtectedZone(b.getLocation()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        event.blockList().removeIf(b -> plugin.getZoneManager().isInAnyProtectedZone(b.getLocation()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockBurn(BlockBurnEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        if (plugin.getZoneManager().isInAnyProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockIgnite(BlockIgniteEvent event) {
        if (!plugin.getConfig().getBoolean("settings.protect-zone-blocks", true)) return;
        if (event.getPlayer() != null && isAdminBypass(event.getPlayer())) return;
        if (plugin.getZoneManager().isInAnyProtectedZone(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    // =========================================================================
    // ATURAN PVP: MATI DI SAFEZONE, AKTIF DI ZONA DUNGEON (OVERRIDE WORLDGUARD)
    // =========================================================================

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPvpInZones(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;

        Player attacker = null;
        if (event.getDamager() instanceof Player p) {
            attacker = p;
        } else if (event.getDamager() instanceof Projectile proj && proj.getShooter() instanceof Player p) {
            attacker = p;
        }
        if (attacker == null || attacker.equals(victim)) return;

        boolean victimInSafe = plugin.getZoneManager().isInSafeZone(victim.getLocation());
        boolean attackerInSafe = plugin.getZoneManager().isInSafeZone(attacker.getLocation());

        // 1. SafeZone: Player dilarang keras saling hit / PvP
        if (plugin.getConfig().getBoolean("settings.disable-pvp-in-safezone", true) && (victimInSafe || attackerInSafe)) {
            event.setCancelled(true);
            attacker.sendMessage(plugin.msg("safezone-pvp-blocked"));
            return;
        }

        // 2. Zona Dungeon: Izinkan PvP antar player meskipun region luar WorldGuard memblokir PvP
        if (plugin.getConfig().getBoolean("settings.allow-pvp-in-dungeon-zone", true)) {
            int victimDg = plugin.getZoneManager().getDungeonLevelAt(victim.getLocation());
            int attackerDg = plugin.getZoneManager().getDungeonLevelAt(attacker.getLocation());
            if (victimDg != -1 && attackerDg != -1) {
                event.setCancelled(false);
            }
        }
    }

    // =========================================================================
    // PROTEKSI COMMAND, MOB SPAWN, TELEPORT & NERF ENCHANT LUAR ZONA
    // =========================================================================

    // Blokir SEMUA command dari plugin manapun saat player non-OP berada di dalam zona dungeon
    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (isAdminBypass(player)) {
            return;
        }
        int dgLvl = plugin.getZoneManager().getDungeonLevelAt(player.getLocation());
        if (dgLvl != -1) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("command-blocked"));
        }
    }

    // Matikan spawn mob natural di dalam zona Safezone DAN zona Dungeon
    @EventHandler(priority = EventPriority.HIGH)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) return;

        if (plugin.getConfig().getBoolean("settings.block-natural-spawn-in-safezone", true)
                && plugin.getZoneManager().isInSafeZone(event.getLocation())) {
            event.setCancelled(true);
            return;
        }

        if (plugin.getConfig().getBoolean("settings.block-natural-spawn-in-dungeon", true)
                && plugin.getZoneManager().getDungeonLevelAt(event.getLocation()) != -1) {
            event.setCancelled(true);
        }
    }

    // Cegah Enderman / mob dungeon berteleportasi keluar dari zona dungeon atau berpindah ke zona lain
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMobTeleport(EntityTeleportEvent event) {
        if (!plugin.getConfig().getBoolean("settings.prevent-mob-teleport", true)) return;
        Entity entity = event.getEntity();

        Integer assignedLvl = entity.getPersistentDataContainer().get(plugin.getDungeonManager().mobLevelKey, PersistentDataType.INTEGER);
        if (assignedLvl != null) {
            BoundingBox assignedBox = plugin.getZoneManager().getDungeonZone(assignedLvl);
            if (assignedBox == null || event.getTo() == null || !assignedBox.contains(event.getTo())) {
                event.setCancelled(true);
            }
            return;
        }

        // Jika mob non-dungeon berada di dalam zona dungeon, cegah teleport keluar/masuk zona
        int fromLvl = plugin.getZoneManager().getDungeonLevelAt(event.getFrom());
        int toLvl = event.getTo() != null ? plugin.getZoneManager().getDungeonLevelAt(event.getTo()) : -1;
        if (fromLvl != toLvl) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        if (plugin.getInventoryManager().isInDungeonMode(p.getUniqueId())) {
            plugin.getInventoryManager().switchToOutsideInventory(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDamageOutsideZone(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (plugin.getZoneManager().isInAnyProtectedZone(player.getLocation())) return;

        ItemStack weapon = player.getInventory().getItemInMainHand();
        if (plugin.getItemManager().isDungeonGear(weapon)) {
            stripOverleveledEnchants(weapon);
            player.sendMessage(plugin.msg("outside-enchant-nerf"));
        }
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            if (plugin.getItemManager().isDungeonGear(armor)) {
                stripOverleveledEnchants(armor);
            }
        }
    }

    @EventHandler
    public void onDropOutside(PlayerDropItemEvent event) {
        Player p = event.getPlayer();
        if (!plugin.getZoneManager().isInAnyProtectedZone(p.getLocation())) {
            ItemStack item = event.getItemDrop().getItemStack();
            if (plugin.getItemManager().isDungeonGear(item)) {
                stripOverleveledEnchants(item);
            }
        }
    }

    private void stripOverleveledEnchants(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        Map<Enchantment, Integer> copy = new HashMap<>(meta.getEnchants());
        for (Map.Entry<Enchantment, Integer> e : copy.entrySet()) {
            int vanillaMax = e.getKey().getMaxLevel();
            if (e.getValue() > vanillaMax) {
                meta.removeEnchant(e.getKey());
                meta.addEnchant(e.getKey(), vanillaMax, true);
            }
        }
        item.setItemMeta(meta);
    }
}
