package id.my.javrocksmp.javrockdungeonmobs.managers;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {

    private final JavrockDungeonMobs plugin;
    private final File file;
    private YamlConfiguration data;

    private final Map<UUID, Integer> checkpoints = new HashMap<>();
    private final Map<UUID, Boolean> enteredBefore = new HashMap<>();
    private final Map<UUID, Long> kitCooldowns = new HashMap<>();
    private final Map<UUID, Location> preDungeonLocations = new HashMap<>();

    public PlayerDataManager(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "playerdata.yml");
        loadAll();
    }

    public void loadAll() {
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        data = YamlConfiguration.loadConfiguration(file);
        checkpoints.clear();
        enteredBefore.clear();

        if (data.contains("players")) {
            for (String key : data.getConfigurationSection("players").getKeys(false)) {
                UUID uuid = UUID.fromString(key);
                checkpoints.put(uuid, data.getInt("players." + key + ".checkpoint", 0));
                enteredBefore.put(uuid, data.getBoolean("players." + key + ".entered", false));
            }
        }
    }

    public void saveAll() {
        data = new YamlConfiguration();
        for (UUID uuid : enteredBefore.keySet()) {
            data.set("players." + uuid + ".checkpoint", checkpoints.getOrDefault(uuid, 0));
            data.set("players." + uuid + ".entered", enteredBefore.getOrDefault(uuid, false));
        }
        try {
            data.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void markEntered(UUID uuid) {
        enteredBefore.put(uuid, true);
        saveAll();
    }

    public boolean hasEnteredBefore(UUID uuid) {
        return enteredBefore.getOrDefault(uuid, false);
    }

    public int getCheckpoint(UUID uuid) {
        return checkpoints.getOrDefault(uuid, 0);
    }

    public boolean hasCheckpoint(UUID uuid) {
        return getCheckpoint(uuid) > 0;
    }

    public void checkAndGrantCheckpoint(UUID uuid, int level) {
        List<Integer> cpLevels = plugin.getConfig().getIntegerList("settings.checkpoint-levels");
        if (cpLevels.contains(level)) {
            int current = getCheckpoint(uuid);
            if (level > current) {
                checkpoints.put(uuid, level);
                saveAll();
            }
        }
    }

    public void resetCheckpoint(UUID uuid) {
        checkpoints.put(uuid, 0);
        saveAll();
    }

    public void setPreDungeonLocation(UUID uuid, Location loc) {
        if (loc != null) {
            preDungeonLocations.put(uuid, loc.clone());
        }
    }

    public Location getPreDungeonLocation(UUID uuid) {
        return preDungeonLocations.get(uuid);
    }

    public long getRemainingKitCooldown(UUID uuid) {
        long cdMillis = plugin.getConfig().getLong("settings.kit-cooldown-seconds", 300L) * 1000L;
        long last = kitCooldowns.getOrDefault(uuid, 0L);
        long diff = (last + cdMillis) - System.currentTimeMillis();
        return Math.max(0L, diff / 1000L);
    }

    public void setKitUsed(UUID uuid) {
        kitCooldowns.put(uuid, System.currentTimeMillis());
    }
}
