package dev.macclark656.workshopcinematics;

import net.neoforged.fml.common.Mod;

/**
 * Data-only compatibility add-on.
 *
 * Workstation scenes, inventory interaction, camera movement, and menu handling
 * are provided by Cinematic Interactions and Cinematic Interactions: Modded Stations.
 * This mod contributes only verified block-tag entries.
 */
@Mod(WorkshopCinematics.MOD_ID)
public final class WorkshopCinematics {
    public static final String MOD_ID = "workshop_cinematics";

    public WorkshopCinematics() {
        // The compatibility data is packaged under src/main/resources/data.
    }
}
