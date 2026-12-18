package ru.spawnersilktouch;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

/**
 * Обрабатывает добычу и установку спавнеров.
 * При добыче спавнера киркой с Silk Touch создаёт предмет спавнера,
 * сохраняя тип моба в PersistentDataContainer (PDC).
 * При установке извлекает тип моба из PDC и применяет его к блоку.
 */
public final class SpawnerListener implements Listener {

    private static final String PDC_KEY = "spawner_type";

    private final JavaPlugin plugin;
    private final SpawnerManager manager;
    private final NamespacedKey typeKey;

    public SpawnerListener(JavaPlugin plugin, SpawnerManager manager) {
        this.plugin = plugin;
        this.manager = manager;
        this.typeKey = new NamespacedKey(plugin, PDC_KEY);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!manager.isEnabled()) return;

        Block block = event.getBlock();
        if (block.getType() != Material.SPAWNER) return;

        Player player = event.getPlayer();
        if (!player.hasPermission("spawnersilktouch.use")) return;
        if (manager.isRequireSilkTouch() && !hasSilkTouch(player)) return;

        CreatureSpawner spawner = (CreatureSpawner) block.getState();
        EntityType entityType = spawner.getSpawnedType();

        event.setDropItems(false);
        event.setExpToDrop(0);

        ItemStack spawnerItem = createSpawnerItem(entityType);
        giveOrDrop(player, spawnerItem);
    }

    private boolean hasSilkTouch(Player player) {
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool == null || tool.getType().isAir()) return false;
        return tool.getEnchantments().containsKey(Enchantment.SILK_TOUCH);
    }

    private ItemStack createSpawnerItem(EntityType entityType) {
        ItemStack item = new ItemStack(Material.SPAWNER);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        if (manager.isPreserveSpawnerType() && entityType != null) {
            meta.getPersistentDataContainer().set(
                    typeKey, PersistentDataType.STRING, entityType.name()
            );
        }

        item.setItemMeta(meta);
        return item;
    }

    private void giveOrDrop(Player player, ItemStack item) {
        if (manager.isDropToInventory()) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
            if (leftover.isEmpty()) return;

            if (manager.isDropOnFullInventory()) {
                leftover.values().forEach(stack ->
                        player.getWorld().dropItemNaturally(player.getLocation(), stack)
                );
            }
        } else {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!manager.isEnabled()) return;

        Block block = event.getBlockPlaced();
        if (block.getType() != Material.SPAWNER) return;

        ItemStack item = event.getItemInHand();
        if (item == null || item.getItemMeta() == null) return;

        ItemMeta meta = item.getItemMeta();
        String storedType = meta.getPersistentDataContainer().get(
                typeKey, PersistentDataType.STRING
        );

        if (storedType == null) return;

        EntityType entityType;
        try {
            entityType = EntityType.valueOf(storedType);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Неизвестный тип моба в спавнере: " + storedType);
            return;
        }

        if (block.getState() instanceof CreatureSpawner spawner) {
            spawner.setSpawnedType(entityType);
            spawner.update();
        }
    }
}
