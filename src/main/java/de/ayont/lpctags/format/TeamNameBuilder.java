package de.ayont.lpctags.format;

import java.util.Locale;
import java.util.UUID;

/**
 * Builds deterministic, lexicographically sortable Scoreboard team names for LPC Tags.
 *
 * <p>Minecraft orders the Tablist ascending by Scoreboard team name. Inverting the LuckPerms
 * group weight places higher-weight ranks at the top of the Tablist while breaking ties
 * alphabetically by player name.
 */
public final class TeamNameBuilder {

    public static final String TEAM_PREFIX = "lt_";
    private static final int MIN_WEIGHT = -99_999;
    private static final int MAX_WEIGHT = 899_999;

    private TeamNameBuilder() {
    }

    /**
     * Builds the managed team name for a player.
     *
     * @param uuid         player UUID (short hex suffix avoids collisions on non-ASCII/Bedrock names)
     * @param playerName   player username (used for alphabetical tie-breaking)
     * @param weight       LuckPerms primary group weight (higher sorts first when {@code sortByWeight} is true)
     * @param sortByWeight whether to sort by LuckPerms weight before alphabetical name order
     * @return a team name guaranteed to start with {@link #TEAM_PREFIX}
     */
    public static String build(UUID uuid, String playerName, int weight, boolean sortByWeight) {
        String safeName = sanitizeName(playerName);
        String shortId = shortUuid(uuid);
        if (!sortByWeight) {
            return TEAM_PREFIX + "n_" + safeName + "_" + shortId;
        }
        int clamped = Math.max(MIN_WEIGHT, Math.min(MAX_WEIGHT, weight));
        int inverted = MAX_WEIGHT - clamped;
        return String.format(Locale.ROOT, "%s%06d_%s_%s", TEAM_PREFIX, inverted, safeName, shortId);
    }

    /** @return whether the given Scoreboard team name belongs to LPC Tags. */
    public static boolean isManagedTeamName(String name) {
        return name != null && name.startsWith(TEAM_PREFIX);
    }

    private static String sanitizeName(String playerName) {
        if (playerName == null || playerName.isEmpty()) {
            return "player";
        }
        StringBuilder sb = new StringBuilder(Math.min(playerName.length(), 16));
        String lower = playerName.toLowerCase(Locale.ROOT);
        for (int i = 0; i < lower.length() && sb.length() < 16; i++) {
            char c = lower.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        return sb.isEmpty() ? "player" : sb.toString();
    }

    private static String shortUuid(UUID uuid) {
        if (uuid == null) {
            return "0000";
        }
        long bits = uuid.getMostSignificantBits() ^ uuid.getLeastSignificantBits();
        return String.format(Locale.ROOT, "%04x", (int) (bits & 0xFFFFL));
    }
}
