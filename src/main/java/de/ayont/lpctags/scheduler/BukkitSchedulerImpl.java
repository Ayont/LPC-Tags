package de.ayont.lpctags.scheduler;

import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Fallback implementation backed by the Bukkit scheduler.
 */
public final class BukkitSchedulerImpl implements Scheduler {

    private final JavaPlugin plugin;

    public BukkitSchedulerImpl(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run(Runnable task) {
        plugin.getServer().getScheduler().runTask(plugin, task);
    }

    @Override
    public void runAsync(Runnable task) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, task);
    }

    @Override
    public void runDelayed(Runnable task, long delayTicks) {
        plugin.getServer().getScheduler().runTaskLater(plugin, task, Math.max(1L, delayTicks));
    }

    @Override
    public void runTimer(Runnable task, long initialDelayTicks, long periodTicks) {
        plugin.getServer().getScheduler().runTaskTimer(plugin, task, Math.max(1L, initialDelayTicks), Math.max(1L, periodTicks));
    }

    @Override
    public void runOnEntity(Entity entity, Runnable task) {
        run(task);
    }

    @Override
    public void cancelAll() {
        plugin.getServer().getScheduler().cancelTasks(plugin);
    }
}
