package de.ayont.lpctags.format;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

/**
 * Isolated PlaceholderAPI adapter so {@code PlaceholderAPI} is never class-loaded when absent.
 */
public final class PlaceholderBridge {

    private PlaceholderBridge() {
    }

    public static String setPlaceholders(Player player, String input) {
        if (input == null || input.isEmpty() || input.indexOf('%') < 0) {
            return input;
        }
        return PlaceholderAPI.setPlaceholders(player, input);
    }
}
