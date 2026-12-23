package de.ayont.lpctags.format;

import java.util.UUID;

/**
 * Immutable snapshot of the LuckPerms and player metadata required to render a player's tag.
 */
public record PlayerContext(
        UUID uuid,
        String name,
        String primaryGroup,
        int weight,
        String prefix,
        String suffix,
        String prefixes,
        String suffixes,
        String usernameColor,
        String worldName
) {
    public PlayerContext {
        name = safe(name);
        primaryGroup = primaryGroup == null || primaryGroup.isEmpty() ? "default" : primaryGroup;
        prefix = safe(prefix);
        suffix = safe(suffix);
        prefixes = safe(prefixes);
        suffixes = safe(suffixes);
        usernameColor = safe(usernameColor);
        worldName = safe(worldName);
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
