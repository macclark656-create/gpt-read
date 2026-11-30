package dev.macclark656.workshopcinematics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class ModdedStationsTagTest {
    private static final String RESOURCE =
            "/data/cinematic_stations/tags/block/menu_scene.json";

    @Test
    void packagedTagIsValidAndMergesUpstreamValues() throws IOException {
        try (InputStream stream = getClass().getResourceAsStream(RESOURCE)) {
            assertNotNull(stream, "The Modded Stations block tag must be packaged in the JAR");

            JsonObject root = JsonParser.parseReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();

            assertFalse(root.get("replace").getAsBoolean(),
                    "The add-on must not replace Modded Stations' built-in scene list");

            JsonArray values = root.getAsJsonArray("values");
            Map<String, Boolean> entries = IntStream.range(0, values.size())
                    .mapToObj(i -> values.get(i).getAsJsonObject())
                    .collect(Collectors.toMap(
                            entry -> entry.get("id").getAsString(),
                            entry -> entry.get("required").getAsBoolean()));

            assertEquals(Map.of(
                    "farmers_spell:alchemist_pot", false,
                    "irons_spellbooks:inscription_table", false,
                    "irons_spellbooks:scroll_forge", false), entries);
            assertTrue(entries.values().stream().noneMatch(Boolean::booleanValue),
                    "Optional compatibility entries must not break packs missing those mods");
        }
    }
}
