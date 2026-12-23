package de.ayont.lpctags.format;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

final class TagFormatEngineTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();
    private final TagFormatEngine engine = new TagFormatEngine();

    private static PlayerContext sampleContext(String name, String prefix, String suffix) {
        return new PlayerContext(
                UUID.fromString("11111111-2222-3333-4444-555555555555"),
                name,
                "admin",
                100,
                prefix,
                suffix,
                prefix,
                suffix,
                "<white>",
                "world"
        );
    }

    @Test
    void rendersMiniMessageAndLegacyPrefixesSafely() {
        PlayerContext ctx = sampleContext("Ayont", "<gradient:#B754F4:#FC00FF>[Owner]</gradient> ", " &#FFD700★");
        Component result = engine.renderTemplate("{prefix}<gray>{name}</gray>{suffix}", ctx, null, null);
        assertEquals("[Owner] Ayont ★", PLAIN.serialize(result));
    }

    @Test
    void convertsLegacyPrefixCodesWithoutBreakingName() {
        PlayerContext ctx = sampleContext("Steve", "&5[VIP] ", " &a[PRO]");
        Component result = engine.renderTemplate("{prefix}<gray>{name}</gray>{suffix}", ctx, null, null);
        assertEquals("[VIP] Steve [PRO]", PLAIN.serialize(result));
    }

    @Test
    void playerNameCannotInjectMiniMessageTags() {
        PlayerContext ctx = sampleContext("<red><click:run_command:/op>Bad", "&a[Player] ", "");
        Component result = engine.renderTemplate("{prefix}{name}", ctx, null, null);
        assertEquals("[Player] <red><click:run_command:/op>Bad", PLAIN.serialize(result));
        assertFalse(result.toString().contains("ClickEvent"), "Name must never create click events");
    }

    @Test
    void rendersMultiLineHeaderAndFooterWithBuiltInAndExternalPlaceholders() {
        PlayerContext ctx = sampleContext("Lena", "<red>[Admin] ", "");
        Component header = engine.renderHeaderFooter(
                List.of("<gradient:#B754F4:#FC00FF>Veylor.NET</gradient>", "<gray>Online: {online}/{max_players} (%custom%)"),
                ctx,
                null,
                12,
                100,
                text -> text.replace("%custom%", "&eSurvival")
        );
        assertEquals("Veylor.NET\nOnline: 12/100 (Survival)", PLAIN.serialize(header));
    }

    @Test
    void resolvesNamedLegacyHexAndAutoColors() {
        Component redPrefix = engine.renderTemplate("<red>[Admin] ", sampleContext("A", "", ""), null, null);
        assertEquals(NamedTextColor.GOLD, engine.resolveNamedTextColor("gold", redPrefix));
        assertEquals(NamedTextColor.LIGHT_PURPLE, engine.resolveNamedTextColor("light-purple", redPrefix));
        assertEquals(NamedTextColor.GRAY, engine.resolveNamedTextColor("&7", redPrefix));
        assertEquals(NamedTextColor.AQUA, engine.resolveNamedTextColor("§b", redPrefix));
        assertEquals(NamedTextColor.RED, engine.resolveNamedTextColor("auto", redPrefix));
        assertNotNull(engine.resolveNamedTextColor("#B754F4", redPrefix));
        assertEquals(NamedTextColor.WHITE, engine.resolveNamedTextColor("unknown-colour", redPrefix));
    }
}
