package de.ayont.lpctags.scheduler;

import org.bukkit.entity.Entity;

/**
 * Cross-platform task scheduler abstraction for Paper, Purpur and Folia.
 */
public interface Scheduler {

    /** Runs a task on the global region / main thread. */
    void run(Runnable task);

    /** Runs a task asynchronously, outside the server tick loop. */
    void runAsync(Runnable task);

    /** Runs a task on the global region / main thread after the specified delay in ticks. */
    void runDelayed(Runnable task, long delayTicks);

    /** Runs a repeating task on the global region / main thread. */
    void runTimer(Runnable task, long initialDelayTicks, long periodTicks);

    /** Runs a task on the region that owns the given entity (Folia-safe). */
    void runOnEntity(Entity entity, Runnable task);

    /** Cancels all scheduled tasks owned by the plugin. */
    void cancelAll();
}
