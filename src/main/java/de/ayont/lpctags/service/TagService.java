package de.ayont.lpctags.service;

import de.ayont.lpctags.LPCTags;
import de.ayont.lpctags.config.TagsConfig;
import de.ayont.lpctags.format.PlaceholderBridge;
import de.ayont.lpctags.format.PlayerContext;
import de.ayont.lpctags.format.TagFormatEngine;
import de.ayont.lpctags.format.TeamNameBuilder;
import de.ayont.lpctags.luckperms.LuckPermsBridge;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

/**
 * Coordinates Tablist formatting, Header/Footer updates and Scoreboard-Team nametags/sorting.
 */
public final class TagService {

    private final LPCTags plugin;
    private final LuckPermsBridge luckPerms;
    private final TagFormatEngine engine;
    private final Map<UUID, String> playerTeams = new ConcurrentHashMap<>();

    private volatile TagsConfig config;
    private volatile boolean papiAvailable;
    private volatile NametagMode nametagMode = NametagMode.DISABLED_BY_CONFIG;
    private volatile String detectedConflictPlugin;
    private volatile boolean headerFooterWasEnabled;

    public TagService(LPCTags plugin, LuckPermsBridge luckPerms) {
        this.plugin = plugin;
        this.luckPerms = luckPerms;
        this.engine = new TagFormatEngine();
        reload();
    }

    /** Reloads configuration, re-checks plugin conflicts and restarts periodic tasks. */
    public void reload() {
        plugin.getScheduler().cancelAll();

        TagsConfig previous = this.config;
        boolean prevHeaderFooter = previous != null && previous.headerFooterEnabled();
        this.headerFooterWasEnabled = prevHeaderFooter;

        TagsConfig next = TagsConfig.from(plugin.getConfig());
        this.config = next;
        this.papiAvailable = isPluginActive("PlaceholderAPI");

        resolveNametagMode(next);

        if (nametagMode == NametagMode.ACTIVE) {
            plugin.getScheduler().run(this::cleanupOrphanedTeams);
        } else {
            clearAllManagedTeams();
        }

        startPeriodicTasks(next);
        refreshAllPlayers();
    }

    /** Refreshes Tablist, Header/Footer and Nametag for a single online player. */
    public void refreshPlayer(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        TagsConfig cfg = this.config;
        plugin.getScheduler().runOnEntity(player, () -> {
            if (!player.isOnline()) {
                return;
            }
            String worldName = player.getWorld().getName();
            if (cfg.isDisabledWorld(worldName)) {
                resetPlayerTablist(player);
                clearPlayerTeam(player.getUniqueId(), player.getName());
                return;
            }

            PlayerContext ctx = luckPerms.snapshot(player, worldName);
            Component displayName = player.displayName();
            UnaryOperator<String> papi = papiAvailable
                    ? text -> PlaceholderBridge.setPlaceholders(player, text)
                    : null;

            if (cfg.tablistEnabled()) {
                String format = cfg.tablistFormatFor(ctx.primaryGroup());
                Component tabComponent = engine.renderTemplate(format, ctx, displayName, papi);
                player.playerListName(tabComponent);
            } else {
                player.playerListName(null);
            }

            if (cfg.headerFooterEnabled()) {
                applyHeaderFooterOnEntity(player, cfg, ctx, displayName, papi);
            } else if (headerFooterWasEnabled) {
                player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
            }

            if (nametagMode == NametagMode.ACTIVE) {
                Component prefixComp = engine.renderTemplate(
                        cfg.nametagPrefixFor(ctx.primaryGroup()), ctx, displayName, papi);
                Component suffixComp = engine.renderTemplate(
                        cfg.nametagSuffixFor(ctx.primaryGroup()), ctx, displayName, papi);
                NamedTextColor nameColor = engine.resolveNamedTextColor(
                        cfg.nametagNameColorFor(ctx.primaryGroup()), prefixComp);
                String teamName = TeamNameBuilder.build(
                        ctx.uuid(), ctx.name(), ctx.weight(), cfg.sortByWeight());
                plugin.getScheduler().run(() -> applyScoreboardTeam(
                        ctx.uuid(), ctx.name(), teamName, prefixComp, suffixComp, nameColor));
            }
        });
    }

    /** Refreshes a player by UUID if currently online. */
    public void refreshPlayer(UUID uuid) {
        if (uuid == null) {
            return;
        }
        Player player = plugin.getServer().getPlayer(uuid);
        if (player != null && player.isOnline()) {
            refreshPlayer(player);
        }
    }

    /** Refreshes all currently online players. */
    public int refreshAllPlayers() {
        Collection<? extends Player> players = plugin.getServer().getOnlinePlayers();
        int count = 0;
        for (Player player : players) {
            refreshPlayer(player);
            count++;
        }
        return count;
    }

    /** Cleans up managed scoreboard team when a player disconnects. */
    public void handleQuit(Player player) {
        if (player == null) {
            return;
        }
        clearPlayerTeam(player.getUniqueId(), player.getName());
    }

    /** Removes all teams managed by LPC Tags during shutdown. */
    public void shutdown() {
        plugin.getScheduler().cancelAll();
        clearAllManagedTeamsSync();
    }

    public TagsConfig getConfig() {
        return config;
    }

    public boolean isPapiAvailable() {
        return papiAvailable;
    }

    public NametagMode getNametagMode() {
        return nametagMode;
    }

    public String getDetectedConflictPlugin() {
        return detectedConflictPlugin;
    }

    public int getActiveTeamCount() {
        return playerTeams.size();
    }

    private void resolveNametagMode(TagsConfig cfg) {
        this.detectedConflictPlugin = null;
        if (!cfg.nametagEnabled()) {
            this.nametagMode = NametagMode.DISABLED_BY_CONFIG;
            return;
        }
        if (cfg.autoDisableOnConflict()) {
            String conflict = findConflictPlugin(cfg.conflictPlugins());
            if (conflict != null) {
                this.detectedConflictPlugin = conflict;
                this.nametagMode = NametagMode.DISABLED_BY_CONFLICT;
                plugin.getLogger().info("Detected conflicting plugin '" + conflict
                        + "' — Scoreboard-Team nametags auto-disabled (Tablist prefixes remain active). "
                        + "Set nametag.auto-disable-on-conflict: false in config.yml to override.");
                return;
            }
        }
        if (!probeScoreboardSupport()) {
            this.nametagMode = NametagMode.UNAVAILABLE_PLATFORM;
            plugin.getLogger().info("Scoreboard API is not supported on this platform ("
                    + plugin.getServer().getName()
                    + ") — Scoreboard-Team nametags disabled; Tablist prefixes and Header/Footer remain active.");
            return;
        }
        this.nametagMode = NametagMode.ACTIVE;
    }

    private String findConflictPlugin(List<String> conflictPlugins) {
        PluginManager pm = plugin.getServer().getPluginManager();
        for (String name : conflictPlugins) {
            if (name == null || name.isBlank()) {
                continue;
            }
            Plugin found = pm.getPlugin(name);
            if (found != null && found.isEnabled()) {
                return found.getName();
            }
        }
        return null;
    }

    private boolean isPluginActive(String name) {
        Plugin found = plugin.getServer().getPluginManager().getPlugin(name);
        return found != null && found.isEnabled();
    }

    private boolean probeScoreboardSupport() {
        try {
            ScoreboardManager manager = plugin.getServer().getScoreboardManager();
            if (manager == null) {
                return false;
            }
            Scoreboard scoreboard = manager.getMainScoreboard();
            // Folia exposes getMainScoreboard() but throws UnsupportedOperationException on team registration.
            String probeName = TeamNameBuilder.TEAM_PREFIX + "probe";
            Team existing = scoreboard.getTeam(probeName);
            if (existing != null) {
                existing.unregister();
            }
            Team probe = scoreboard.registerNewTeam(probeName);
            probe.unregister();
            return true;
        } catch (UnsupportedOperationException unsupported) {
            return false;
        }
    }

    private void startPeriodicTasks(TagsConfig cfg) {
        if (cfg.headerFooterEnabled() && cfg.headerFooterIntervalTicks() > 0L) {
            long interval = Math.max(1L, cfg.headerFooterIntervalTicks());
            plugin.getScheduler().runTimer(this::refreshHeaderFooterAll, interval, interval);
        }
        if (cfg.tablistEnabled() && cfg.tablistRefreshIntervalTicks() > 0L) {
            long interval = Math.max(1L, cfg.tablistRefreshIntervalTicks());
            plugin.getScheduler().runTimer(this::refreshAllPlayers, interval, interval);
        }
    }

    private void refreshHeaderFooterAll() {
        TagsConfig cfg = this.config;
        if (!cfg.headerFooterEnabled()) {
            return;
        }
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            plugin.getScheduler().runOnEntity(player, () -> {
                if (!player.isOnline()) {
                    return;
                }
                String worldName = player.getWorld().getName();
                if (cfg.isDisabledWorld(worldName)) {
                    return;
                }
                PlayerContext ctx = luckPerms.snapshot(player, worldName);
                UnaryOperator<String> papi = papiAvailable
                        ? text -> PlaceholderBridge.setPlaceholders(player, text)
                        : null;
                applyHeaderFooterOnEntity(player, cfg, ctx, player.displayName(), papi);
            });
        }
    }

    private void applyHeaderFooterOnEntity(
            Player player,
            TagsConfig cfg,
            PlayerContext ctx,
            Component displayName,
            UnaryOperator<String> papi
    ) {
        int online = plugin.getServer().getOnlinePlayers().size();
        int maxPlayers = plugin.getServer().getMaxPlayers();
        Component header = engine.renderHeaderFooter(cfg.headerLines(), ctx, displayName, online, maxPlayers, papi);
        Component footer = engine.renderHeaderFooter(cfg.footerLines(), ctx, displayName, online, maxPlayers, papi);
        player.sendPlayerListHeaderAndFooter(header, footer);
    }

    private void resetPlayerTablist(Player player) {
        player.playerListName(null);
        if (config.headerFooterEnabled() || headerFooterWasEnabled) {
            player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
        }
    }

    private void applyScoreboardTeam(
            UUID uuid,
            String playerName,
            String targetTeamName,
            Component prefix,
            Component suffix,
            NamedTextColor nameColor
    ) {
        Scoreboard scoreboard = mainScoreboardOrNull();
        if (scoreboard == null) {
            return;
        }
        String previousTeamName = playerTeams.get(uuid);
        if (previousTeamName != null && !previousTeamName.equals(targetTeamName)) {
            unregisterTeamIfPresent(scoreboard, previousTeamName, playerName);
        }

        try {
            Team team = scoreboard.getTeam(targetTeamName);
            if (team == null) {
                team = scoreboard.registerNewTeam(targetTeamName);
            }
            team.prefix(prefix);
            team.suffix(suffix);
            team.color(nameColor);
            if (!team.hasEntry(playerName)) {
                team.addEntry(playerName);
            }
            playerTeams.put(uuid, targetTeamName);
        } catch (UnsupportedOperationException unsupported) {
            this.nametagMode = NametagMode.UNAVAILABLE_PLATFORM;
            playerTeams.clear();
            plugin.getLogger().info("Scoreboard teams are unsupported on this platform — disabled nametags cleanly.");
        }
    }

    private void clearPlayerTeam(UUID uuid, String playerName) {
        String teamName = playerTeams.remove(uuid);
        if (teamName == null) {
            return;
        }
        if (nametagMode != NametagMode.ACTIVE) {
            return;
        }
        plugin.getScheduler().run(() -> {
            Scoreboard scoreboard = mainScoreboardOrNull();
            if (scoreboard != null) {
                unregisterTeamIfPresent(scoreboard, teamName, playerName);
            }
        });
    }

    private void clearAllManagedTeams() {
        if (playerTeams.isEmpty()) {
            return;
        }
        if (!probeScoreboardSupport()) {
            playerTeams.clear();
            return;
        }
        plugin.getScheduler().run(this::clearAllManagedTeamsSync);
    }

    private void clearAllManagedTeamsSync() {
        Scoreboard scoreboard = mainScoreboardOrNull();
        List<String> tracked = new ArrayList<>(playerTeams.values());
        playerTeams.clear();
        if (scoreboard == null) {
            return;
        }
        for (String teamName : tracked) {
            Team team = scoreboard.getTeam(teamName);
            if (team != null) {
                team.unregister();
            }
        }
        cleanupOrphanedTeams();
    }

    private void cleanupOrphanedTeams() {
        Scoreboard scoreboard = mainScoreboardOrNull();
        if (scoreboard == null) {
            return;
        }
        List<Team> stale = new ArrayList<>();
        for (Team team : scoreboard.getTeams()) {
            if (TeamNameBuilder.isManagedTeamName(team.getName()) && !playerTeams.containsValue(team.getName())) {
                stale.add(team);
            }
        }
        for (Team team : stale) {
            team.unregister();
        }
    }

    private Scoreboard mainScoreboardOrNull() {
        try {
            ScoreboardManager manager = plugin.getServer().getScoreboardManager();
            return manager != null ? manager.getMainScoreboard() : null;
        } catch (UnsupportedOperationException unsupported) {
            return null;
        }
    }

    private static void unregisterTeamIfPresent(Scoreboard scoreboard, String teamName, String playerName) {
        Team oldTeam = scoreboard.getTeam(teamName);
        if (oldTeam == null) {
            return;
        }
        if (playerName != null) {
            oldTeam.removeEntry(playerName);
        }
        if (oldTeam.getEntries().isEmpty()) {
            oldTeam.unregister();
        }
    }
}
