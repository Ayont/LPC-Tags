package de.ayont.lpctags.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TagsConfigTest {

    @Test
    void loadsDefaultConfigWithSensibleZeroConfigDefaults() {
        var stream = getClass().getClassLoader().getResourceAsStream("config.yml");
        assertNotNull(stream, "Default config.yml must be on test classpath");
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(
                new InputStreamReader(stream, StandardCharsets.UTF_8));
        TagsConfig cfg = TagsConfig.from(yaml);

        assertTrue(cfg.tablistEnabled());
        assertTrue(cfg.sortByWeight());
        assertFalse(cfg.headerFooterEnabled());
        assertTrue(cfg.nametagEnabled());
        assertTrue(cfg.autoDisableOnConflict());
        assertTrue(cfg.conflictPlugins().contains("TAB"));
        assertEquals("white", cfg.nametagNameColor());
    }

    @Test
    void resolvesCaseInsensitiveGroupOverridesAndDisabledWorlds() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("tablist.format", "{prefix}{name}");
        yaml.set("nametag.name-color", "gray");
        yaml.set("groups.Admin.tablist-format", "<red>[ADMIN]</red> {name}");
        yaml.set("groups.Admin.name-color", "red");
        yaml.set("disabled-worlds", java.util.List.of("world_event"));

        TagsConfig cfg = TagsConfig.from(yaml);
        assertEquals("<red>[ADMIN]</red> {name}", cfg.tablistFormatFor("admin"));
        assertEquals("red", cfg.nametagNameColorFor("ADMIN"));
        assertEquals("{prefix}{name}", cfg.tablistFormatFor("default"));
        assertEquals("gray", cfg.nametagNameColorFor("default"));
        assertTrue(cfg.isDisabledWorld("WORLD_EVENT"));
        assertFalse(cfg.isDisabledWorld("world"));
    }
}
