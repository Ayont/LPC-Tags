package de.ayont.lpctags.listener;

import de.ayont.lpctags.service.TagService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Keeps Tablist and Nametags synchronised on join, quit and world changes.
 */
public final class PlayerTagListener implements Listener {

    private final TagService tagService;

    public PlayerTagListener(TagService tagService) {
        this.tagService = tagService;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoin(PlayerJoinEvent event) {
        tagService.refreshPlayer(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        tagService.handleQuit(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        tagService.refreshPlayer(event.getPlayer());
    }
}
