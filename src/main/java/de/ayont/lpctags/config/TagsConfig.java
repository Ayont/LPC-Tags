package de.ayont.lpctags.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Immutable, thread-safe snapshot of {@code config.yml}.
 */
public record TagsConfig(
        boolean tablistEnabled,
        String tablistFormat,
        boolean sortByWeight,
        long tablistRefreshIntervalTicks,
        boolean headerFooterEnabled,
        long headerFooterIntervalTicks,
        List<String> headerLines,
        List<String> footerLines,
        boolean nametagEnabled,
        boolean autoDisableOnConflict,
        List<String> conflictPlugins,
        String nametagPrefix,
        String nametagSuffix,
        String nametagNameColor,
        Map<String, GroupOverride> groupOverrides,
        Set<String> disabledWorlds,
        String noPermissionMessage,
        String reloadedMessage
) {

    public static final String DEFAULT_TABLIST_FORMAT = "{prefix}<gray>{name}</gray>{suffix}";
    public static final List<String> DEFAULT_CONFLICT_PLUGINS = List.of("TAB", "NametagEdit", "UnlimitedNameTags");

    public record GroupOverride(
            String tablistFormat,
            String nametagPrefix,
            String nametagSuffix,
            String nameColor
    ) {
    }

    public static TagsConfig from(FileConfiguration cfg) {
        boolean tabEnabled = cfg.getBoolean("tablist.enabled", true);
        String tabFormat = cfg.getString("tablist.format", DEFAULT_TABLIST_FORMAT);
        boolean sortByWeight = cfg.getBoolean("tablist.sort-by-weight", true);
        long tabRefresh = Math.max(0L, cfg.getLong("tablist.refresh-interval-ticks", 0L));

        boolean hfEnabled = cfg.getBoolean("tablist.header-footer.enabled", false);
        long hfInterval = Math.max(0L, cfg.getLong("tablist.header-footer.update-interval-ticks", 40L));
        List<String> header = List.copyOf(cfg.getStringList("tablist.header-footer.header"));
        List<String> footer = List.copyOf(cfg.getStringList("tablist.header-footer.footer"));

        boolean nametagEnabled = cfg.getBoolean("nametag.enabled", true);
        boolean autoDisable = cfg.getBoolean("nametag.auto-disable-on-conflict", true);
        List<String> rawConflicts = cfg.getStringList("nametag.conflict-plugins");
        List<String> conflicts = rawConflicts.isEmpty() ? DEFAULT_CONFLICT_PLUGINS : List.copyOf(rawConflicts);
        String ntPrefix = cfg.getString("nametag.prefix", "{prefix}");
        String ntSuffix = cfg.getString("nametag.suffix", "{suffix}");
        String ntColor = cfg.getString("nametag.name-color", "white");

        Map<String, GroupOverride> overrides = new HashMap<>();
        ConfigurationSection groupsSection = cfg.getConfigurationSection("groups");
        if (groupsSection != null) {
            for (String key : groupsSection.getKeys(false)) {
                ConfigurationSection g = groupsSection.getConfigurationSection(key);
                if (g == null) {
                    continue;
                }
                overrides.put(key.toLowerCase(Locale.ROOT), new GroupOverride(
                        g.getString("tablist-format"),
                        g.getString("nametag-prefix"),
                        g.getString("nametag-suffix"),
                        g.getString("name-color")
                ));
            }
        }

        Set<String> disabled = new HashSet<>();
        for (String world : cfg.getStringList("disabled-worlds")) {
            if (world != null && !world.isBlank()) {
                disabled.add(world.toLowerCase(Locale.ROOT));
            }
        }

        String noPerm = cfg.getString(
                "messages.no-permission",
                "<dark_gray>[<gradient:#B754F4:#FC00FF>LPC Tags</gradient>] <red>You do not have permission to use this command."
        );
        String reloaded = cfg.getString(
                "messages.reloaded",
                "<dark_gray>[<gradient:#B754F4:#FC00FF>LPC Tags</gradient>] <green>Configuration reloaded and tags refreshed for <white>{count}</white> online player(s)."
        );

        return new TagsConfig(
                tabEnabled,
                tabFormat != null ? tabFormat : DEFAULT_TABLIST_FORMAT,
                sortByWeight,
                tabRefresh,
                hfEnabled,
                hfInterval,
                header,
                footer,
                nametagEnabled,
                autoDisable,
                conflicts,
                ntPrefix != null ? ntPrefix : "{prefix}",
                ntSuffix != null ? ntSuffix : "{suffix}",
                ntColor != null ? ntColor : "white",
                Collections.unmodifiableMap(overrides),
                Collections.unmodifiableSet(disabled),
                noPerm,
                reloaded
        );
    }

    public String tablistFormatFor(String group) {
        GroupOverride ov = overrideFor(group);
        return ov != null && ov.tablistFormat() != null ? ov.tablistFormat() : tablistFormat;
    }

    public String nametagPrefixFor(String group) {
        GroupOverride ov = overrideFor(group);
        return ov != null && ov.nametagPrefix() != null ? ov.nametagPrefix() : nametagPrefix;
    }

    public String nametagSuffixFor(String group) {
        GroupOverride ov = overrideFor(group);
        return ov != null && ov.nametagSuffix() != null ? ov.nametagSuffix() : nametagSuffix;
    }

    public String nametagNameColorFor(String group) {
        GroupOverride ov = overrideFor(group);
        return ov != null && ov.nameColor() != null ? ov.nameColor() : nametagNameColor;
    }

    public boolean isDisabledWorld(String worldName) {
        return worldName != null && disabledWorlds.contains(worldName.toLowerCase(Locale.ROOT));
    }

    private GroupOverride overrideFor(String group) {
        if (group == null || group.isEmpty()) {
            return null;
        }
        return groupOverrides.get(group.toLowerCase(Locale.ROOT));
    }
}
