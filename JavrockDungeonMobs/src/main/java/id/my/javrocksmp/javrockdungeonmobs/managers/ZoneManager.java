package id.my.javrocksmp.javrockdungeonmobs.managers;

import id.my.javrocksmp.javrockdungeonmobs.JavrockDungeonMobs;
import id.my.javrocksmp.javrockdungeonmobs.models.BoundingBox;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ZoneManager {

    private final JavrockDungeonMobs plugin;
    private final File file;
    private YamlConfiguration data;

    private final Map<UUID, Map<Integer, Location>> tempDgPos1 = new HashMap<>();
    private final Map<UUID, Map<Integer, Location>> tempDgPos2 = new HashMap<>();
    private final Map<UUID, Location> tempSafePos1 = new HashMap<>();
    private final Map<UUID, Location> tempSafePos2 = new HashMap<>();

    private final Map<Integer, BoundingBox> dungeonZones = new HashMap<>();
    private BoundingBox safeZone;
    private final Map<Integer, Location> dungeonSpawns = new HashMap<>();
    private final Map<Integer, Location> gateLocations = new HashMap<>();
    private Location lobbyLocation;
    private Location lobbyGateLocation;
    private Location permanentDungeon1Gate;

    public ZoneManager(JavrockDungeonMobs plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "locations.yml");
        loadLocations();
    }

    public void loadLocations() {
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        data = YamlConfiguration.loadConfiguration(file);
        dungeonZones.clear();
        dungeonSpawns.clear();
        gateLocations.clear();

        for (int i = 1; i <= 20; i++) {
            BoundingBox bb = BoundingBox.load(data.getConfigurationSection("zones.dungeon" + i));
            if (bb != null) dungeonZones.put(i, bb);

            Location sp = deserializeLoc(data.getString("spawns.level" + i));
            if (sp != null) dungeonSpawns.put(i, sp);

            if (i >= 2) {
                Location gt = deserializeLoc(data.getString("gates.to" + i));
                if (gt != null) gateLocations.put(i, gt);
            }
        }
        safeZone = BoundingBox.load(data.getConfigurationSection("safezone"));
        lobbyLocation = deserializeLoc(data.getString("lobby"));
        lobbyGateLocation = deserializeLoc(data.getString("gates.lobby"));
        permanentDungeon1Gate = deserializeLoc(data.getString("gates.dungeon1"));
    }

    public void saveLocations() {
        data = new YamlConfiguration();
        for (Map.Entry<Integer, BoundingBox> entry : dungeonZones.entrySet()) {
            entry.getValue().save(data.createSection("zones.dungeon" + entry.getKey()));
        }
        if (safeZone != null) {
            safeZone.save(data.createSection("safezone"));
        }
        for (Map.Entry<Integer, Location> entry : dungeonSpawns.entrySet()) {
            data.set("spawns.level" + entry.getKey(), serializeLoc(entry.getValue()));
        }
        for (Map.Entry<Integer, Location> entry : gateLocations.entrySet()) {
            data.set("gates.to" + entry.getKey(), serializeLoc(entry.getValue()));
        }
        if (lobbyLocation != null) {
            data.set("lobby", serializeLoc(lobbyLocation));
        }
        if (lobbyGateLocation != null) {
            data.set("gates.lobby", serializeLoc(lobbyGateLocation));
        }
        if (permanentDungeon1Gate != null) {
            data.set("gates.dungeon1", serializeLoc(permanentDungeon1Gate));
        }
        try {
            data.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setTempDgPos(UUID uuid, int level, int posIndex, Location loc) {
        if (posIndex == 1) {
            tempDgPos1.computeIfAbsent(uuid, k -> new HashMap<>()).put(level, loc);
        } else {
            tempDgPos2.computeIfAbsent(uuid, k -> new HashMap<>()).put(level, loc);
        }
        Location p1 = tempDgPos1.getOrDefault(uuid, Map.of()).get(level);
        Location p2 = tempDgPos2.getOrDefault(uuid, Map.of()).get(level);
        if (p1 != null && p2 != null && p1.getWorld().equals(p2.getWorld())) {
            dungeonZones.put(level, new BoundingBox(p1, p2));
            saveLocations();
        }
    }

    public void setTempSafePos(UUID uuid, int posIndex, Location loc) {
        if (posIndex == 1) {
            tempSafePos1.put(uuid, loc);
        } else {
            tempSafePos2.put(uuid, loc);
        }
        Location p1 = tempSafePos1.get(uuid);
        Location p2 = tempSafePos2.get(uuid);
        if (p1 != null && p2 != null && p1.getWorld().equals(p2.getWorld())) {
            safeZone = new BoundingBox(p1, p2);
            saveLocations();
        }
    }

    public boolean hasBothDgPos(UUID uuid, int level) {
        return tempDgPos1.getOrDefault(uuid, Map.of()).containsKey(level)
                && tempDgPos2.getOrDefault(uuid, Map.of()).containsKey(level);
    }

    public boolean hasBothSafePos(UUID uuid) {
        return tempSafePos1.containsKey(uuid) && tempSafePos2.containsKey(uuid);
    }

    public int getDungeonLevelAt(Location loc) {
        if (loc == null) return -1;
        for (Map.Entry<Integer, BoundingBox> entry : dungeonZones.entrySet()) {
            if (entry.getValue().contains(loc)) {
                return entry.getKey();
            }
        }
        return -1;
    }

    public boolean isInSafeZone(Location loc) {
        return safeZone != null && safeZone.contains(loc);
    }

    public boolean isInAnyProtectedZone(Location loc) {
        return getDungeonLevelAt(loc) != -1 || isInSafeZone(loc);
    }

    public BoundingBox getDungeonZone(int level) { return dungeonZones.get(level); }
    public BoundingBox getSafeZone() { return safeZone; }

    public void setDungeonSpawn(int level, Location loc) {
        dungeonSpawns.put(level, loc);
        saveLocations();
    }

    public Location getDungeonSpawn(int level) {
        return dungeonSpawns.get(level);
    }

    public void setGateLocation(int targetLevel, Location loc) {
        gateLocations.put(targetLevel, loc);
        saveLocations();
    }

    public Location getGateLocation(int targetLevel) {
        return gateLocations.get(targetLevel);
    }

    public void setLobbyLocation(Location loc) {
        this.lobbyLocation = loc;
        saveLocations();
    }

    public Location getLobbyLocation() {
        return lobbyLocation;
    }

    public void setLobbyGateLocation(Location loc) {
        this.lobbyGateLocation = loc.clone();
        saveLocations();
    }

    public Location getLobbyGateLocation() {
        return lobbyGateLocation;
    }

    public void setPermanentDungeon1Gate(Location loc) {
        this.permanentDungeon1Gate = loc.clone();
        saveLocations();
    }

    public Location getPermanentDungeon1Gate() {
        return permanentDungeon1Gate;
    }

    private String serializeLoc(Location loc) {
        if (loc == null || loc.getWorld() == null) return null;
        return loc.getWorld().getName() + "," + loc.getX() + "," + loc.getY() + "," + loc.getZ() + "," + loc.getYaw() + "," + loc.getPitch();
    }

    private Location deserializeLoc(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        String[] p = raw.split(",");
        if (p.length < 6) return null;
        World w = Bukkit.getWorld(p[0]);
        if (w == null) return null;
        return new Location(w, Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]), Float.parseFloat(p[4]), Float.parseFloat(p[5]));
    }
}
