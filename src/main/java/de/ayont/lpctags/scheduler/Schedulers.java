package de.ayont.lpctags.scheduler;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Factory for creating the appropriate {@link Scheduler} for the running platform.
 */
public final class Schedulers {

    private Schedulers() {
    }

    public static Scheduler create(JavaPlugin plugin) {
        try {
            Class.forName("io.papermc.paper.threadedregions.scheduler.AsyncScheduler");
            return new PaperSchedulerImpl(plugin);
        } catch (ClassNotFoundException ignored) {
            return new BukkitSchedulerImpl(plugin);
        }
    }
}
