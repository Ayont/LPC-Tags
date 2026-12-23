package de.ayont.lpctags.format;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts legacy Minecraft colour/format codes ({@code &a}, {@code §b}, {@code &#RRGGBB} and
 * Spigot {@code &x&R&R&G&G&B&B}) into their MiniMessage tag equivalents.
 */
public final class LegacyColors {

    public static final Map<String, String> LEGACY_TO_MINIMESSAGE;

    private static final Pattern BUNGEE_HEX = Pattern.compile(
            "&[xX]&([0-9A-Fa-f])&([0-9A-Fa-f])&([0-9A-Fa-f])&([0-9A-Fa-f])&([0-9A-Fa-f])&([0-9A-Fa-f])");
    private static final Pattern AMPERSAND_HEX = Pattern.compile("&#([0-9A-Fa-f]{6})");
    private static final Pattern LEGACY_CODE = Pattern.compile("&([0-9A-Fa-fK-ORk-or])");

    static {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("&0", "<black>");
        map.put("&1", "<dark_blue>");
        map.put("&2", "<dark_green>");
        map.put("&3", "<dark_aqua>");
        map.put("&4", "<dark_red>");
        map.put("&5", "<dark_purple>");
        map.put("&6", "<gold>");
        map.put("&7", "<gray>");
        map.put("&8", "<dark_gray>");
        map.put("&9", "<blue>");
        map.put("&a", "<green>");
        map.put("&b", "<aqua>");
        map.put("&c", "<red>");
        map.put("&d", "<light_purple>");
        map.put("&e", "<yellow>");
        map.put("&f", "<white>");
        map.put("&l", "<bold>");
        map.put("&o", "<italic>");
        map.put("&n", "<underlined>");
        map.put("&m", "<strikethrough>");
        map.put("&k", "<obfuscated>");
        map.put("&r", "<reset>");
        LEGACY_TO_MINIMESSAGE = Map.copyOf(map);
    }

    private LegacyColors() {
    }

    /**
     * Rewrites legacy colour/format codes and legacy hex patterns inside {@code input} to
     * MiniMessage tags while preserving existing MiniMessage tags untouched.
     */
    public static String toMiniMessage(String input) {
        if (input == null || input.isEmpty()) {
            return input == null ? "" : "";
        }
        String out = input.replace('§', '&');
        out = replaceHex(BUNGEE_HEX, out, true);
        out = replaceHex(AMPERSAND_HEX, out, false);
        out = LEGACY_CODE.matcher(out).replaceAll(match -> {
            String code = "&" + match.group(1).toLowerCase(Locale.ROOT);
            return LEGACY_TO_MINIMESSAGE.getOrDefault(code, match.group(0));
        });
        return out;
    }

    private static String replaceHex(Pattern pattern, String input, boolean bungee) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length() + 16);
        matcher.reset();
        while (matcher.find()) {
            String hex = bungee
                    ? matcher.group(1) + matcher.group(2) + matcher.group(3)
                    + matcher.group(4) + matcher.group(5) + matcher.group(6)
                    : matcher.group(1);
            matcher.appendReplacement(sb, "<#" + hex.toLowerCase(Locale.ROOT) + ">");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
