package de.ayont.lpctags.scheduler;

import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Paper and Folia implementation backed by the threaded-region schedulers.
 */
public final class PaperSchedulerImpl implements Scheduler {

    private final JavaPlugin plugin;

    public PaperSchedulerImpl(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run(Runnable task) {
        plugin.getServer().getGlobalRegionScheduler().run(plugin, scheduledTask -> task.run());
    }

    @Override
    public void runAsync(Runnable task) {
        plugin.getServer().getAsyncScheduler().runNow(plugin, scheduledTask -> task.run());
    }

    @Override
    public void runDelayed(Runnable task, long delayTicks) {
        long safeDelay = Math.max(1L, delayTicks);
        plugin.getServer().getGlobalRegionScheduler().runDelayed(plugin, scheduledTask -> task.run(), safeDelay);
    }

    @Override
    public void runTimer(Runnable task, long initialDelayTicks, long periodTicks) {
        long safeDelay = Math.max(1L, initialDelayTicks);
        long safePeriod = Math.max(1L, periodTicks);
        plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin, scheduledTask -> task.run(), safeDelay, safePeriod);
    }

    @Override
    public void runOnEntity(Entity entity, Runnable task) {
        entity.getScheduler().run(plugin, scheduledTask -> task.run(), null);
    }

    @Override
    public void cancelAll() {
        plugin.getServer().getAsyncScheduler().cancelTasks(plugin);
        plugin.getServer().getGlobalRegionScheduler().cancelTasks(plugin);
    }
}
