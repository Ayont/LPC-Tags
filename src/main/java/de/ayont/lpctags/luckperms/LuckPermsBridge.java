package de.ayont.lpctags.luckperms;

import de.ayont.lpctags.format.PlayerContext;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.event.EventSubscription;
import net.luckperms.api.event.group.GroupDataRecalculateEvent;
import net.luckperms.api.event.user.UserDataRecalculateEvent;
import net.luckperms.api.model.group.Group;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.SortedMap;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Isolates all LuckPerms API reads and event subscriptions.
 */
public final class LuckPermsBridge {

    private final LuckPerms luckPerms;

    public LuckPermsBridge() {
        this.luckPerms = LuckPermsProvider.get();
    }

    /** Captures a player's current LuckPerms prefixes, suffixes, primary group and weight. */
    public PlayerContext snapshot(Player player, String worldName) {
        CachedMetaData meta = luckPerms.getPlayerAdapter(Player.class).getMetaData(player);
        String primaryGroup = meta.getPrimaryGroup();
        if (primaryGroup == null || primaryGroup.isEmpty()) {
            primaryGroup = "default";
        }
        int weight = resolveGroupWeight(primaryGroup);

        String prefix = nonNull(meta.getPrefix());
        String suffix = nonNull(meta.getSuffix());
        String prefixes = joinSortedDesc(meta.getPrefixes());
        String suffixes = joinSortedDesc(meta.getSuffixes());
        String usernameColor = nonNull(meta.getMetaValue("username-color"));

        return new PlayerContext(
                player.getUniqueId(),
                player.getName(),
                primaryGroup,
                weight,
                prefix,
                suffix,
                prefixes,
                suffixes,
                usernameColor,
                worldName
        );
    }

    /** Subscribes to live user and group recalculation events for instant rank updates. */
    public List<EventSubscription<?>> subscribe(
            Plugin plugin,
            Consumer<UUID> onUserRecalculate,
            Runnable onGroupRecalculate
    ) {
        EventSubscription<UserDataRecalculateEvent> userSub = luckPerms.getEventBus()
                .subscribe(plugin, UserDataRecalculateEvent.class, event ->
                        onUserRecalculate.accept(event.getUser().getUniqueId()));
        EventSubscription<GroupDataRecalculateEvent> groupSub = luckPerms.getEventBus()
                .subscribe(plugin, GroupDataRecalculateEvent.class, event ->
                        onGroupRecalculate.run());
        return List.of(userSub, groupSub);
    }

    private int resolveGroupWeight(String groupName) {
        Group group = luckPerms.getGroupManager().getGroup(groupName);
        if (group == null) {
            return 0;
        }
        return group.getWeight().orElse(0);
    }

    private static String joinSortedDesc(SortedMap<Integer, String> entries) {
        if (entries == null || entries.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String value : entries.values()) {
            if (value != null) {
                sb.append(value);
            }
        }
        return sb.toString();
    }

    private static String nonNull(String value) {
        return value == null ? "" : value;
    }
}
