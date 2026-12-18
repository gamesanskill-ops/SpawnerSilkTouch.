package ru.spawnersilktouch;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Управляет конфигурацией плагина и предоставляет
 * быстрый доступ к настройкам.
 */
public final class SpawnerManager {

    private final JavaPlugin plugin;

    private boolean enabled;
    private boolean requireSilkTouch;
    private boolean dropToInventory;
    private boolean preserveSpawnerType;
    private boolean dropOnFullInventory;

    private String prefix;
    private String noPermission;
    private String reloaded;

    public SpawnerManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration cfg = plugin.getConfig();

        enabled               = cfg.getBoolean("settings.enabled", true);
        requireSilkTouch      = cfg.getBoolean("settings.require-silk-touch", true);
        dropToInventory       = cfg.getBoolean("settings.drop-to-inventory", true);
        preserveSpawnerType   = cfg.getBoolean("settings.preserve-spawner-type", true);
        dropOnFullInventory   = cfg.getBoolean("settings.drop-on-full-inventory", true);

        prefix       = color(cfg.getString("messages.prefix", "&8[&bSpawnerSilkTouch&8] "));
        noPermission = color(cfg.getString("messages.no-permission", "&cУ вас нет прав."));
        reloaded     = color(cfg.getString("messages.reloaded", "&aКонфигурация перезагружена."));
    }

    public void reload() {
        load();
    }

    private String color(String s) {
        return s == null ? "" : ChatColor.translateAlternateColorCodes('&', s);
    }

    public boolean isEnabled()              { return enabled; }
    public boolean isRequireSilkTouch()     { return requireSilkTouch; }
    public boolean isDropToInventory()      { return dropToInventory; }
    public boolean isPreserveSpawnerType()  { return preserveSpawnerType; }
    public boolean isDropOnFullInventory()  { return dropOnFullInventory; }

    public String msg(String key) {
        return switch (key) {
            case "prefix"       -> prefix;
            case "no-permission" -> noPermission;
            case "reloaded"     -> reloaded;
            default             -> "";
        };
    }
}
