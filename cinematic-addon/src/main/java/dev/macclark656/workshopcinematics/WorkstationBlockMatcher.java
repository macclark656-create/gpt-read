package dev.macclark656.workshopcinematics;

import java.util.Locale;
import java.util.Set;

/**
 * Exact registry allowlist shared by the client animation and server cue filter.
 * Unknown modded blocks are deliberately ignored until their registry IDs are verified.
 */
public final class WorkstationBlockMatcher {
    private static final Set<String> SUPPORTED_BLOCK_IDS = Set.of(
            // Vanilla workstations and cooking stations.
            "minecraft:crafting_table",
            "minecraft:smithing_table",
            "minecraft:anvil",
            "minecraft:chipped_anvil",
            "minecraft:damaged_anvil",
            "minecraft:grindstone",
            "minecraft:cartography_table",
            "minecraft:fletching_table",
            "minecraft:loom",
            "minecraft:stonecutter",
            "minecraft:enchanting_table",
            "minecraft:brewing_stand",
            "minecraft:furnace",
            "minecraft:smoker",
            "minecraft:blast_furnace",
            "minecraft:campfire",
            "minecraft:soul_campfire",

            // Create 6 workstation/process blocks.
            "create:mechanical_crafter",
            "create:mechanical_press",
            "create:mechanical_mixer",
            "create:deployer",
            "create:depot",
            "create:millstone",
            "create:mechanical_saw",
            "create:crushing_wheel",
            "create:basin",
            "create:spout",
            "create:mechanical_drill",
            "create:blaze_burner",

            // Farmer's Delight 1.3.4 (Minecraft 1.21.1); source registry: ModBlocks.
            "farmersdelight:stove",
            "farmersdelight:cooking_pot",
            "farmersdelight:skillet",
            "farmersdelight:cutting_board",

            // Create: Frostworks 1.1.0 (Minecraft 1.21.1).
            "frostworks:compressor",
            "frostworks:cryo_infuser",
            "frostworks:expander",

            // Iron's Spells 'n Spellbooks 3.16.4 (Minecraft 1.21.1).
            "irons_spellbooks:inscription_table",
            "irons_spellbooks:scroll_forge",
            "irons_spellbooks:arcane_anvil",
            "irons_spellbooks:alchemist_cauldron",
            "irons_spellbooks:pedestal"
    );

    private WorkstationBlockMatcher() {}

    public static boolean supports(String blockKey) {
        return blockKey != null && SUPPORTED_BLOCK_IDS.contains(blockKey.toLowerCase(Locale.ROOT));
    }
}
