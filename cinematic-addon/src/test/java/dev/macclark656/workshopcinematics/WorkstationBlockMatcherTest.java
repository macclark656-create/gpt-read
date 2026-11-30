package dev.macclark656.workshopcinematics;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Registry-ID regression tests for the supported vanilla and modded workstation set. */
class WorkstationBlockMatcherTest {
    @Test
    void acceptsVerifiedVanillaWorkstations() {
        assertTrue(WorkstationBlockMatcher.supports("minecraft:crafting_table"));
        assertTrue(WorkstationBlockMatcher.supports("minecraft:loom"));
        assertTrue(WorkstationBlockMatcher.supports("minecraft:blast_furnace"));
    }

    @Test
    void acceptsVerifiedModdedWorkstations() {
        assertTrue(WorkstationBlockMatcher.supports("dndesires:hydraulic_press"));
        assertTrue(WorkstationBlockMatcher.supports("dndesires:gold_mixer"));
        assertTrue(WorkstationBlockMatcher.supports("dndesires:roll_table"));
        assertTrue(WorkstationBlockMatcher.supports("farmers_spell:cinderous_stove"));
        assertTrue(WorkstationBlockMatcher.supports("farmers_spell:alchemist_pot"));
        assertTrue(WorkstationBlockMatcher.supports("frostworks:compressor"));
        assertTrue(WorkstationBlockMatcher.supports("frostworks:cryo_infuser"));
        assertTrue(WorkstationBlockMatcher.supports("frostworks:expander"));
        assertTrue(WorkstationBlockMatcher.supports("irons_spellbooks:inscription_table"));
        assertTrue(WorkstationBlockMatcher.supports("irons_spellbooks:scroll_forge"));
        assertTrue(WorkstationBlockMatcher.supports("irons_spellbooks:arcane_anvil"));
        assertTrue(WorkstationBlockMatcher.supports("irons_spellbooks:alchemist_cauldron"));
        assertTrue(WorkstationBlockMatcher.supports("irons_spellbooks:pedestal"));
    }

    @Test
    void rejectsDecorativeAndUnknownBlocks() {
        assertFalse(WorkstationBlockMatcher.supports("interiors:blue_chair"));
        assertFalse(WorkstationBlockMatcher.supports("escalated:metal_narrow_walkway"));
        assertFalse(WorkstationBlockMatcher.supports("frostworks:vent"));
        assertFalse(WorkstationBlockMatcher.supports("frostworks:reservoir"));
        assertFalse(WorkstationBlockMatcher.supports("gnkinetics:chainable_cogwheel"));
        assertFalse(WorkstationBlockMatcher.supports("aeroworks:joystick"));
        assertFalse(WorkstationBlockMatcher.supports("unknown:workbench"));
        assertFalse(WorkstationBlockMatcher.supports(null));
    }
}
