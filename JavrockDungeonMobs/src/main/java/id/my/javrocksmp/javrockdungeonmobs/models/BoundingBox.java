package id.my.javrocksmp.javrockdungeonmobs.models;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BoundingBox {
    private final String worldName;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;

    public BoundingBox(Location p1, Location p2) {
        this.worldName = p1.getWorld().getName();
        this.minX = Math.min(p1.getBlockX(), p2.getBlockX());
        this.minY = Math.min(p1.getBlockY(), p2.getBlockY());
        this.minZ = Math.min(p1.getBlockZ(), p2.getBlockZ());
        this.maxX = Math.max(p1.getBlockX(), p2.getBlockX());
        this.maxY = Math.max(p1.getBlockY(), p2.getBlockY());
        this.maxZ = Math.max(p1.getBlockZ(), p2.getBlockZ());
    }

    public BoundingBox(String worldName, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.worldName = worldName;
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    public boolean contains(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;
        if (!loc.getWorld().getName().equals(worldName)) return false;
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    /**
     * Memeriksa apakah titik (x, y, z) memiliki lantai pijakan FULL BLOCK solid minimal (2*radius+1) x (2*radius+1),
     * menolak karpet, slab, tangga, trapdoor, fence, atau blok tidak penuh meskipun ukurannya 3x3.
     */
    public boolean isValidSpawnPlatform(World w, int x, int y, int z, int radius) {
        if (w == null) return false;
        if (y - 1 < minY || y + 2 > maxY) return false;
        if (x - radius < minX || x + radius > maxX || z - radius < minZ || z + radius > maxZ) return false;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                Block floorBlock = w.getBlockAt(x + dx, y - 1, z + dz);
                if (!isStrictFullSolidBlock(floorBlock)) {
                    return false;
                }
                Block feetBlock = w.getBlockAt(x + dx, y, z + dz);
                Block headBlock = w.getBlockAt(x + dx, y + 1, z + dz);
                if (feetBlock.getType().isSolid() || headBlock.getType().isSolid()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isStrictFullSolidBlock(Block b) {
        if (b == null) return false;
        Material m = b.getType();
        if (m.isAir() || b.isLiquid() || !m.isOccluding()) return false;

        String name = m.name();
        if (name.endsWith("_SLAB") || name.endsWith("_CARPET") || name.endsWith("_STAIRS")
                || name.endsWith("_FENCE") || name.endsWith("_FENCE_GATE") || name.endsWith("_WALL")
                || name.endsWith("_TRAPDOOR") || name.endsWith("_PRESSURE_PLATE") || name.endsWith("_BUTTON")
                || name.contains("SNOW") || name.contains("GLASS") || name.contains("LEAVES")
                || name.contains("FARMLAND") || name.contains("PATH") || name.contains("CHEST")
                || name.contains("BED") || name.contains("CANDLE") || name.contains("CAKE")) {
            return false;
        }

        BlockData data = b.getBlockData();
        return data != null && b.getBoundingBox().getWidthX() >= 0.99
                && b.getBoundingBox().getHeight() >= 0.99
                && b.getBoundingBox().getWidthZ() >= 0.99;
    }

    public Location findValidPlatformPoint(int radius, int maxAttempts, Location blockedSafeCheckCenter) {
        World w = Bukkit.getWorld(worldName);
        if (w == null) return null;

        int spanX = Math.max(1, (maxX - radius) - (minX + radius) + 1);
        int spanZ = Math.max(1, (maxZ - radius) - (minZ + radius) + 1);

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int rx = (minX + radius) + ThreadLocalRandom.current().nextInt(spanX);
            int rz = (minZ + radius) + ThreadLocalRandom.current().nextInt(spanZ);

            for (int ry = maxY - 2; ry >= minY + 1; ry--) {
                if (isValidSpawnPlatform(w, rx, ry, rz, radius)) {
                    return new Location(w, rx + 0.5, ry, rz + 0.5);
                }
            }
        }

        List<Location> candidates = new ArrayList<>();
        for (int x = minX + radius; x <= maxX - radius; x += 2) {
            for (int z = minZ + radius; z <= maxZ - radius; z += 2) {
                for (int y = maxY - 2; y >= minY + 1; y--) {
                    if (isValidSpawnPlatform(w, x, y, z, radius)) {
                        candidates.add(new Location(w, x + 0.5, y, z + 0.5));
                    }
                }
            }
        }
        if (!candidates.isEmpty()) {
            return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        }
        return null;
    }

    public Location getRandomFloorPoint(int targetY) {
        World w = Bukkit.getWorld(worldName);
        if (w == null) return null;
        int rx = minX + (int) (Math.random() * Math.max(1, maxX - minX + 1));
        int rz = minZ + (int) (Math.random() * Math.max(1, maxZ - minZ + 1));
        int ry = Math.max(minY + 1, Math.min(maxY - 2, targetY));
        return new Location(w, rx + 0.5, ry, rz + 0.5);
    }

    public Location getCenter() {
        World w = Bukkit.getWorld(worldName);
        if (w == null) return null;
        return new Location(w, (minX + maxX) / 2.0 + 0.5, minY + 1.5, (minZ + maxZ) / 2.0 + 0.5);
    }

    public Location clampLocation(Location loc) {
        World w = Bukkit.getWorld(worldName);
        if (w == null) return loc;
        double cx = Math.max(minX + 1.0, Math.min(maxX - 1.0, loc.getX()));
        double cy = Math.max(minY + 1.0, Math.min(maxY - 2.0, loc.getY()));
        double cz = Math.max(minZ + 1.0, Math.min(maxZ - 1.0, loc.getZ()));
        return new Location(w, cx, cy, cz, loc.getYaw(), loc.getPitch());
    }

    public int getMinY() { return minY; }
    public int getMaxY() { return maxY; }
    public String getWorldName() { return worldName; }

    public void save(ConfigurationSection sec) {
        sec.set("world", worldName);
        sec.set("minX", minX);
        sec.set("minY", minY);
        sec.set("minZ", minZ);
        sec.set("maxX", maxX);
        sec.set("maxY", maxY);
        sec.set("maxZ", maxZ);
    }

    public static BoundingBox load(ConfigurationSection sec) {
        if (sec == null || !sec.contains("world")) return null;
        return new BoundingBox(
                sec.getString("world"),
                sec.getInt("minX"),
                sec.getInt("minY"),
                sec.getInt("minZ"),
                sec.getInt("maxX"),
                sec.getInt("maxY"),
                sec.getInt("maxZ")
        );
    }
}
