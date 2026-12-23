package de.ayont.lpctags.format;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class LegacyColorsTest {

    @Test
    void convertsStandardAmpersandAndSectionCodes() {
        assertEquals("<red><bold>Admin</bold> <gray>", LegacyColors.toMiniMessage("&c&lAdmin</bold> §7"));
        assertEquals("<dark_purple>VIP", LegacyColors.toMiniMessage("&5VIP"));
        assertEquals("<green>OK", LegacyColors.toMiniMessage("&AOK"));
    }

    @Test
    void convertsHexFormats() {
        assertEquals("<#b754f4>[Owner]", LegacyColors.toMiniMessage("&#B754F4[Owner]"));
        assertEquals("<#fc00ff>Name", LegacyColors.toMiniMessage("&x&F&C&0&0&F&FName"));
        assertEquals("<#112233>Test", LegacyColors.toMiniMessage("§x§1§1§2§2§3§3Test"));
    }

    @Test
    void preservesExistingMiniMessageAndHandlesNullOrEmpty() {
        String mm = "<gradient:#B754F4:#FC00FF>[Owner]</gradient> ";
        assertEquals(mm, LegacyColors.toMiniMessage(mm));
        assertEquals("", LegacyColors.toMiniMessage(""));
        assertEquals("", LegacyColors.toMiniMessage(null));
    }
}
