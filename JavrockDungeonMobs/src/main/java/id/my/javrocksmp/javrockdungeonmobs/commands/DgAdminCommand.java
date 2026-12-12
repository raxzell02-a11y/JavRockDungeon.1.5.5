package id.my.javrocksmp.javrockdungeonmobs.commands;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import id.my.javrocksmp.javrockdungeonmobs.listeners.GuiNpcListener;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

public class DgAdminCommand implements CommandExecutor {

    private final JavrockDungeonMobs plugin;

    public DgAdminCommand(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
    }

    private int parseLevel(String raw) {
        try {
            int lvl = Integer.parseInt(raw);
            return (lvl >= 1 && lvl <= 20) ? lvl : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String prefix = plugin.getConfig().getString("settings.prefix", "&8[&b&lᴅᴜɴɢᴇᴏɴ&8] &r");

        try {
            if (args.length == 0) {
                sender.sendMessage(plugin.color("&e&lJavrockDungeonMobs Admin Commands:"));
                sender.sendMessage(plugin.color("&7/dgadmin reload &f- Muat ulang config.yml & locations.yml"));
                sender.sendMessage(plugin.color("&7/dgadmin spawnwave <1..20> &f- Paksa spawn wave mob level tertentu"));
                sender.sendMessage(plugin.color("&7/dgadmin skip <1..20> &f- Skip kroco & langsung spawn boss level tertentu"));
                sender.sendMessage(plugin.color("&7/dgadmin spawnboss <1..20> &f- Paksa spawn boss dungeon level tertentu"));
                sender.sendMessage(plugin.color("&7/dgadmin openportal <2..20> &f- Buka portal menuju level tertentu"));
                sender.sendMessage(plugin.color("&7/dgadmin clearportal &f- Tutup semua portal aktif"));
                sender.sendMessage(plugin.color("&7/dgadmin resetcp <player> &f- Reset checkpoint player"));
                sender.sendMessage(plugin.color("&7/dgadmin removenpc &f- Hapus NPC Dungeon terdekat (radius 4 blok)"));
                return true;
            }

            switch (args[0].toLowerCase()) {
                case "reload" -> {
                    plugin.reloadConfig();
                    plugin.getZoneManager().loadLocations();
                    sender.sendMessage(plugin.color(prefix + "&a✔ Konfigurasi JavrockDungeonMobs berhasil dimuat ulang!"));
                }
                case "spawnwave" -> {
                    if (args.length < 2) {
                        sender.sendMessage(plugin.color(prefix + "&cGunakan: /dgadmin spawnwave <1-20>"));
                        return true;
                    }
                    int lvl = parseLevel(args[1]);
                    if (lvl == -1) {
                        sender.sendMessage(plugin.color(prefix + "&cLevel harus 1-20."));
                        return true;
                    }
                    boolean ok = plugin.getDungeonManager().spawnMinionWave(lvl);
                    if (ok) {
                        sender.sendMessage(plugin.color(prefix + "&a✔ Gelombang monster Dungeon Level " + lvl + " dimunculkan!"));
                    } else {
                        sender.sendMessage(plugin.color(prefix + "&c✖ Gagal spawn wave Level " + lvl + ". Pastikan zona (/dgpos1 & /dgpos2) & lantai solid 3x3 sudah diset."));
                    }
                }
                case "skip" -> {
                    if (args.length < 2) {
                        sender.sendMessage(plugin.color(prefix + "&cGunakan: /dgadmin skip <1-20>"));
                        return true;
                    }
                    int lvl = parseLevel(args[1]);
                    if (lvl == -1) {
                        sender.sendMessage(plugin.color(prefix + "&cLevel harus 1-20."));
                        return true;
                    }
                    boolean ok = plugin.getDungeonManager().skipMinionsToBoss(lvl);
                    if (ok) {
                        sender.sendMessage(plugin.color(prefix + "&a✔ Kroco Level " + lvl + " di-skip! Boss langsung di-spawn."));
                    } else {
                        sender.sendMessage(plugin.color(prefix + "&c✖ Gagal skip ke Boss Level " + lvl + ". Pastikan /dgpos1 & /dgpos2 atau /setdg " + lvl + " sudah diset!"));
                    }
                }
                case "spawnboss" -> {
                    if (args.length < 2) {
                        sender.sendMessage(plugin.color(prefix + "&cGunakan: /dgadmin spawnboss <1-20>"));
                        return true;
                    }
                    int lvl = parseLevel(args[1]);
                    if (lvl == -1) {
                        sender.sendMessage(plugin.color(prefix + "&cLevel harus 1-20."));
                        return true;
                    }
                    boolean ok = plugin.getDungeonManager().spawnDungeonBoss(lvl);
                    if (ok) {
                        sender.sendMessage(plugin.color(prefix + "&a✔ Boss Dungeon Level " + lvl + " dimunculkan!"));
                    } else {
                        sender.sendMessage(plugin.color(prefix + "&c✖ Gagal spawn Boss Level " + lvl + ". Pastikan /dgpos1 & /dgpos2 atau /setdg " + lvl + " sudah diset!"));
                    }
                }
                case "openportal" -> {
                    if (args.length < 2) {
                        sender.sendMessage(plugin.color(prefix + "&cGunakan: /dgadmin openportal <2-20>"));
                        return true;
                    }
                    int lvl = parseLevel(args[1]);
                    if (lvl < 2) {
                        sender.sendMessage(plugin.color(prefix + "&cLevel harus 2-20."));
                        return true;
                    }
                    plugin.getDungeonManager().openPortal(lvl);
                    sender.sendMessage(plugin.color(prefix + "&a✔ Portal menuju Level " + lvl + " dibuka!"));
                }
                case "clearportal" -> {
                    plugin.getDungeonManager().closeAllPortals();
                    sender.sendMessage(plugin.color(prefix + "&a✔ Semua portal aktif ditutup."));
                }
                case "resetcp" -> {
                    if (args.length < 2) {
                        sender.sendMessage(plugin.color(prefix + "&cGunakan: /dgadmin resetcp <player>"));
                        return true;
                    }
                    Player target = Bukkit.getPlayer(args[1]);
                    if (target != null) {
                        plugin.getPlayerDataManager().resetCheckpoint(target.getUniqueId());
                        sender.sendMessage(plugin.color(prefix + "&a✔ Checkpoint milik " + target.getName() + " telah direset."));
                    }
                }
                case "removenpc" -> {
                    if (!(sender instanceof Player player)) return true;
                    NamespacedKey npcKey = new NamespacedKey(plugin, GuiNpcListener.NPC_TAG);
                    boolean removed = false;
                    for (Entity entity : player.getNearbyEntities(4.0, 4.0, 4.0)) {
                        if (entity.getPersistentDataContainer().has(npcKey, PersistentDataType.BYTE)) {
                            entity.remove();
                            removed = true;
                            break;
                        }
                    }
                    if (removed) {
                        player.sendMessage(plugin.msg("npc-removed"));
                    } else {
                        player.sendMessage(plugin.msg("npc-not-found"));
                    }
                }
                default -> sender.sendMessage(plugin.color(prefix + "&cSubcommand tidak dikenal. Ketik /dgadmin untuk bantuan."));
            }
        } catch (Exception ex) {
            sender.sendMessage(plugin.color(prefix + "&c✖ Terjadi kesalahan: &f" + ex.getClass().getSimpleName() + " - " + ex.getMessage()));
            ex.printStackTrace();
        }
        return true;
    }
}
