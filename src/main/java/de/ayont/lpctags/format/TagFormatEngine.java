package de.ayont.lpctags.format;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Pure Adventure rendering engine for Tablist entries, Header/Footer lines and Nametag components.
 *
 * <p>Server-controlled templates, LuckPerms meta and PlaceholderAPI output are parsed with
 * MiniMessage (with legacy {@code &}/{@code §}/{@code &#RRGGBB} codes converted automatically).
 * Player usernames are always injected via {@link Placeholder#unparsed(String, String)} so they can
 * never inject MiniMessage tags.
 */
public final class TagFormatEngine {

    private static final String NAME_TAG = "lpc_name";
    private static final String DISPLAYNAME_TAG = "lpc_displayname";

    private static final Map<Character, NamedTextColor> LEGACY_CHAR_TO_COLOR = Map.ofEntries(
            Map.entry('0', NamedTextColor.BLACK),
            Map.entry('1', NamedTextColor.DARK_BLUE),
            Map.entry('2', NamedTextColor.DARK_GREEN),
            Map.entry('3', NamedTextColor.DARK_AQUA),
            Map.entry('4', NamedTextColor.DARK_RED),
            Map.entry('5', NamedTextColor.DARK_PURPLE),
            Map.entry('6', NamedTextColor.GOLD),
            Map.entry('7', NamedTextColor.GRAY),
            Map.entry('8', NamedTextColor.DARK_GRAY),
            Map.entry('9', NamedTextColor.BLUE),
            Map.entry('a', NamedTextColor.GREEN),
            Map.entry('b', NamedTextColor.AQUA),
            Map.entry('c', NamedTextColor.RED),
            Map.entry('d', NamedTextColor.LIGHT_PURPLE),
            Map.entry('e', NamedTextColor.YELLOW),
            Map.entry('f', NamedTextColor.WHITE)
    );

    private final MiniMessage miniMessage;

    public TagFormatEngine() {
        this(MiniMessage.miniMessage());
    }

    public TagFormatEngine(MiniMessage miniMessage) {
        this.miniMessage = miniMessage;
    }

    /**
     * Renders a configured template for the given player context.
     */
    public Component renderTemplate(
            String template,
            PlayerContext ctx,
            Component displayName,
            UnaryOperator<String> externalPlaceholders
    ) {
        if (template == null || template.isEmpty()) {
            return Component.empty();
        }
        String expanded = replaceContextPlaceholders(template, ctx);
        if (externalPlaceholders != null) {
            expanded = externalPlaceholders.apply(expanded);
        }
        String mini = LegacyColors.toMiniMessage(expanded);
        String withSafeTags = mini
                .replace("{name}", "<" + NAME_TAG + ">")
                .replace("{displayname}", "<" + DISPLAYNAME_TAG + ">");

        Component safeDisplay = displayName != null ? displayName : Component.text(ctx.name());
        TagResolver resolver = TagResolver.resolver(
                Placeholder.unparsed(NAME_TAG, ctx.name()),
                Placeholder.component(DISPLAYNAME_TAG, safeDisplay)
        );
        return miniMessage.deserialize(withSafeTags, resolver);
    }

    /**
     * Renders a multi-line Tablist header or footer block.
     */
    public Component renderHeaderFooter(
            List<String> lines,
            PlayerContext ctx,
            Component displayName,
            int online,
            int maxPlayers,
            UnaryOperator<String> externalPlaceholders
    ) {
        if (lines == null || lines.isEmpty()) {
            return Component.empty();
        }
        String onlineStr = Integer.toString(online);
        String maxStr = Integer.toString(maxPlayers);
        List<Component> rendered = new ArrayList<>(lines.size());
        for (String line : lines) {
            String raw = line == null ? "" : line
                    .replace("{online}", onlineStr)
                    .replace("{max_players}", maxStr);
            rendered.add(renderTemplate(raw, ctx, displayName, externalPlaceholders));
        }
        return Component.join(JoinConfiguration.newlines(), rendered);
    }

    /**
     * Resolves a configured {@code nametag.name-color} value into a Minecraft {@link NamedTextColor}.
     *
     * <p>Supports standard Adventure colour names ({@code white}, {@code gold}, {@code light_purple}),
     * legacy codes ({@code &7}, {@code §c}, {@code 7}), hex codes ({@code #B754F4}, {@code &#B754F4}),
     * and {@code auto} (picks the nearest Minecraft colour to the last colour in {@code renderedPrefix}).
     */
    public NamedTextColor resolveNamedTextColor(String rawSpec, Component renderedPrefix) {
        if (rawSpec == null || rawSpec.isBlank()) {
            return NamedTextColor.WHITE;
        }
        String trimmed = rawSpec.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.equals("auto")) {
            TextColor detected = findLastColor(renderedPrefix);
            return detected != null ? NamedTextColor.nearestTo(detected) : NamedTextColor.WHITE;
        }
        // Legacy prefix like &7, §c or single hex character
        String stripped = lower.replace('§', '&');
        if (stripped.length() == 2 && stripped.charAt(0) == '&') {
            NamedTextColor legacy = LEGACY_CHAR_TO_COLOR.get(stripped.charAt(1));
            if (legacy != null) {
                return legacy;
            }
        }
        if (stripped.length() == 1) {
            NamedTextColor legacy = LEGACY_CHAR_TO_COLOR.get(stripped.charAt(0));
            if (legacy != null) {
                return legacy;
            }
        }
        // Hex value (#RRGGBB or &#RRGGBB)
        String hexCandidate = stripped.startsWith("&#") ? stripped.substring(1) : stripped;
        if (hexCandidate.startsWith("#") && hexCandidate.length() == 7) {
            TextColor parsedHex = TextColor.fromHexString(hexCandidate);
            if (parsedHex != null) {
                return NamedTextColor.nearestTo(parsedHex);
            }
        }
        // Standard Adventure NamedTextColor name (allow hyphens or spaces)
        String normalized = lower.replace('-', '_').replace(' ', '_');
        NamedTextColor named = NamedTextColor.NAMES.value(normalized);
        return named != null ? named : NamedTextColor.WHITE;
    }

    private static String replaceContextPlaceholders(String template, PlayerContext ctx) {
        return template
                .replace("{prefix}", ctx.prefix())
                .replace("{suffix}", ctx.suffix())
                .replace("{prefixes}", ctx.prefixes())
                .replace("{suffixes}", ctx.suffixes())
                .replace("{username-color}", ctx.usernameColor())
                .replace("{group}", ctx.primaryGroup())
                .replace("{world}", ctx.worldName());
    }

    private static TextColor findLastColor(Component component) {
        if (component == null) {
            return null;
        }
        TextColor found = component.color();
        for (Component child : component.children()) {
            TextColor childColor = findLastColor(child);
            if (childColor != null) {
                found = childColor;
            }
        }
        return found;
    }
}
