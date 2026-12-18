package ru.spawnersilktouch;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Главный класс плагина SpawnerSilkTouch.
 * Отвечает за инициализацию менеджера, регистрацию слушателя
 * и обработку административной команды.
 */
public final class SpawnerSilkTouch extends JavaPlugin {

    private SpawnerManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.manager = new SpawnerManager(this);
        this.manager.load();

        getServer().getPluginManager().registerEvents(
                new SpawnerListener(this, manager), this
        );

        getLogger().info("SpawnerSilkTouch включён.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SpawnerSilkTouch выключен.");
    }

    @Override
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        if (args.length == 0 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(manager.msg("prefix")
                    + "§eИспользование: /spawnersilktouch reload");
            return true;
        }

        if (!sender.hasPermission("spawnersilktouch.admin")) {
            sender.sendMessage(manager.msg("no-permission"));
            return true;
        }

        manager.reload();
        sender.sendMessage(manager.msg("reloaded"));
        return true;
    }
}
