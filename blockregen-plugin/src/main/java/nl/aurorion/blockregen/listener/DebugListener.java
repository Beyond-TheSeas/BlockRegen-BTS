package nl.aurorion.blockregen.listener;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.java.Log;
import nl.aurorion.blockregen.BlockRegenPlugin;
import nl.aurorion.blockregen.util.BukkitVersions;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Method;
import java.util.logging.Level;

/**
 * Log information about events.
 */
@Log
public class DebugListener implements Listener {

    private final BlockRegenPlugin plugin;

    @Getter
    @Setter
    private boolean registered = false;

    public DebugListener(BlockRegenPlugin plugin) {
        this.plugin = plugin;
    }

    private static void suppressThrows(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            log.log(Level.FINE, "DebugListener threw an exception: " + e.getMessage(), e);
        }
    }

    public void register() {
        setRegistered(true);

        this.plugin.getServer().getPluginManager().registerEvent(BlockBreakEvent.class, this, EventPriority.MONITOR,
                (listener, event) -> suppressThrows(() -> {
                    if (!(event instanceof BlockBreakEvent)) {
                        return;
                    }
                    BlockBreakEvent blockBreakEvent = (BlockBreakEvent) event;
                    log.fine(String.format("BlockBreakEvent: %s, %s", blockBreakEvent.isCancelled(), blockBreakEvent.getBlock().getType()));
                }), this.plugin);

        this.plugin.getServer().getPluginManager().registerEvent(EntitySpawnEvent.class, this, EventPriority.MONITOR,
                (listener, event) -> suppressThrows(() -> {
                    if (!(event instanceof EntitySpawnEvent)) {
                        return;
                    }
                    EntitySpawnEvent entitySpawnEvent = (EntitySpawnEvent) event;

                    Entity entity = entitySpawnEvent.getEntity();

                    if (!(entity instanceof Item)) {
                        return;
                    }

                    Item item = ((Item) entity);
                    ItemStack itemStack = item.getItemStack();

                    log.fine(String.format("EntitySpawnEvent: %s, %sx%d", entitySpawnEvent.isCancelled(), itemStack.getType(), itemStack.getAmount()));
                }), this.plugin);

        // BlockDropItemEvent added in 1.13
        if (BukkitVersions.isCurrentAbove("1.13", true)) {
            try {
                @SuppressWarnings("unchecked")
                Class<? extends org.bukkit.event.Event> eventClass = (Class<? extends org.bukkit.event.Event>) Class.forName("org.bukkit.event.block.BlockDropItemEvent");
                this.plugin.getServer().getPluginManager().registerEvent(eventClass, this, EventPriority.MONITOR,
                    (listener, event) -> suppressThrows(() -> {
                        try {
                            Method getBlockState = event.getClass().getMethod("getBlockState");
                            Object blockState = getBlockState.invoke(event);
                            Method getType = blockState.getClass().getMethod("getType");
                            boolean cancelled = event instanceof Cancellable && ((Cancellable) event).isCancelled();
                            log.fine(String.format("BlockDropItemEvent: %s, %s", cancelled, getType.invoke(blockState)));
                        } catch (ReflectiveOperationException e) {
                            throw new RuntimeException(e);
                        }
                    }), this.plugin);
            } catch (ClassNotFoundException ignored) {
                // BlockDropItemEvent is unavailable before Minecraft 1.13.
            }
        }
    }

    public void unregister() {
        this.setRegistered(false);
        HandlerList.unregisterAll(this);
        log.fine(() -> "Unregistered debug listener.");
    }
}
