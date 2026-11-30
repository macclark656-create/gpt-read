package dev.macclark656.workshopcinematics;

import java.util.Locale;
import java.util.Set;

/**
 * Audit allowlist for the menu-backed blocks contributed to Modded Stations'
 * generic menu-scene tag. This is intentionally not a heuristic name matcher.
 */
public final class WorkstationBlockMatcher {
    private static final Set<String> SUPPORTED_BLOCK_IDS = Set.of(
            // Farmer's Spell 'n Spellbooks 1.0.7.1: opens AlchemistPotMenu.
            "farmers_spell:alchemist_pot",

            // Iron's Spells 'n Spellbooks 3.16.4: both blocks open normal menus.
            "irons_spellbooks:inscription_table",
            "irons_spellbooks:scroll_forge"
    );

    private WorkstationBlockMatcher() {}

    public static boolean supports(String blockKey) {
        return blockKey != null && SUPPORTED_BLOCK_IDS.contains(blockKey.toLowerCase(Locale.ROOT));
    }

    public static Set<String> supportedBlockIds() {
        return SUPPORTED_BLOCK_IDS;
    }
}
