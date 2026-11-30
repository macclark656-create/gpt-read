package dev.macclark656.workshopcinematics;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Regression tests for the verified menu-backed stations only. */
class WorkstationBlockMatcherTest {
    @Test
    void acceptsVerifiedMenuBackedStations() {
        assertTrue(WorkstationBlockMatcher.supports("farmers_spell:alchemist_pot"));
        assertTrue(WorkstationBlockMatcher.supports("irons_spellbooks:inscription_table"));
        assertTrue(WorkstationBlockMatcher.supports("irons_spellbooks:scroll_forge"));
    }

    @Test
    void rejectsVanillaStationsHandledByTheBaseMod() {
        assertFalse(WorkstationBlockMatcher.supports("minecraft:crafting_table"));
        assertFalse(WorkstationBlockMatcher.supports("minecraft:furnace"));
        assertFalse(WorkstationBlockMatcher.supports("minecraft:anvil"));
    }

    @Test
    void rejectsBlocksWithoutVerifiedMenuSceneSupport() {
        assertFalse(WorkstationBlockMatcher.supports("farmers_spell:cinderous_stove"));
        assertFalse(WorkstationBlockMatcher.supports("irons_spellbooks:pedestal"));
        assertFalse(WorkstationBlockMatcher.supports("irons_spellbooks:alchemist_cauldron"));
        assertFalse(WorkstationBlockMatcher.supports("create:mechanical_press"));
        assertFalse(WorkstationBlockMatcher.supports("dndesires:hydraulic_press"));
        assertFalse(WorkstationBlockMatcher.supports("frostworks:compressor"));
        assertFalse(WorkstationBlockMatcher.supports("interiors:blue_chair"));
        assertFalse(WorkstationBlockMatcher.supports("unknown:workbench"));
        assertFalse(WorkstationBlockMatcher.supports(null));
    }

    @Test
    void matchingIsCaseInsensitiveButDoesNotGuess() {
        assertTrue(WorkstationBlockMatcher.supports("FARMERS_SPELL:ALCHEMIST_POT"));
        assertFalse(WorkstationBlockMatcher.supports("farmers_spell:some_other_pot"));
    }
}
