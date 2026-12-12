package id.my.javrocksmp.javrockdungeonmobs;

import id.my.javrocksmp.javrockdungeonmobs.commands.*;
import id.my.javrocksmp.javrockdungeonmobs.listeners.*;
import id.my.javrocksmp.javrockdungeonmobs.managers.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public class JavrockDungeonMobs extends JavaPlugin {

    private static JavrockDungeonMobs instance;
    private ZoneManager zoneManager;
    private InventoryManager inventoryManager;
    private PlayerDataManager playerDataManager;
    private ItemManager itemManager;
    private DungeonManager dungeonManager;
    private GuiManager guiManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.zoneManager = new ZoneManager(this);
        this.inventoryManager = new InventoryManager(this);
        this.playerDataManager = new PlayerDataManager(this);
        this.itemManager = new ItemManager(this);
        this.dungeonManager = new DungeonManager(this);
        this.guiManager = new GuiManager(this);

        getCommand("dgpos1").setExecutor(new ZoneCommand(this, 1));
        getCommand("dgpos2").setExecutor(new ZoneCommand(this, 2));
        getCommand("safepos1").setExecutor(new SafeZoneCommand(this, 1));
        getCommand("safepos2").setExecutor(new SafeZoneCommand(this, 2));
        getCommand("setdg").setExecutor(new SetDgCommand(this));
        getCommand("gateto").setExecutor(new GateToCommand(this));
        getCommand("setlb").setExecutor(new SetLbCommand(this));
        getCommand("shopdg").setExecutor(new ShopDgCommand(this));
        getCommand("dg").setExecutor(new DgCommand(this));
        getCommand("dgkit").setExecutor(new DgKitCommand(this));
        getCommand("dgnpc").setExecutor(new DgNpcCommand(this));
        getCommand("dungeon").setExecutor(new DungeonCatalogCommand(this));
        getCommand("dgadmin").setExecutor(new DgAdminCommand(this));

        Bukkit.getPluginManager().registerEvents(new ZoneProtectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new DungeonCombatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new GuiNpcListener(this), this);

        dungeonManager.startTasks();

        getLogger().info("JavrockDungeonMobs v1.4.0 berhasil diaktifkan untuk JavRock SMP!");
    }

    @Override
    public void onDisable() {
        if (dungeonManager != null) {
            dungeonManager.cleanupAll();
        }
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        if (zoneManager != null) {
            zoneManager.saveLocations();
        }
    }

    public static JavrockDungeonMobs getInstance() {
        return instance;
    }

    public ZoneManager getZoneManager() { return zoneManager; }
    public InventoryManager getInventoryManager() { return inventoryManager; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public ItemManager getItemManager() { return itemManager; }
    public DungeonManager getDungeonManager() { return dungeonManager; }
    public GuiManager getGuiManager() { return guiManager; }

    public String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg == null ? "" : msg);
    }

    public String msg(String path) {
        String prefix = getConfig().getString("settings.prefix", "&8[&b&lᴅᴜɴɢᴇᴏɴ&8] &r");
        String body = getConfig().getString("messages." + path, path);
        return color(prefix + body);
    }
}
