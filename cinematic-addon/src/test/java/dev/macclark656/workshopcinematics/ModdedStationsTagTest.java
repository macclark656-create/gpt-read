package dev.macclark656.workshopcinematics;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ModdedStationsTagTest {
    private static final String TAG_RESOURCE =
            "/data/cinematic_stations/tags/blocks/menu_scene.json";

    @Test
    void resourceMergesRatherThanReplacingUpstreamEntries() throws IOException {
        try (InputStream stream = getClass().getResourceAsStream(TAG_RESOURCE)) {
            assertNotNull(stream, "The Modded Stations block tag must be packaged in the JAR");
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(json.contains("\"replace\": false"));
            assertTrue(json.contains("\"farmers_spell:alchemist_pot\""));
            assertTrue(json.contains("\"irons_spellbooks:inscription_table\""));
            assertTrue(json.contains("\"irons_spellbooks:scroll_forge\""));
            assertFalse(json.contains("\"minecraft:crafting_table\""));
            assertFalse(json.contains("\"create:mechanical_press\""));
        }
    }
}
