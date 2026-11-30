package dev.macclark656.workshopcinematics;

import net.neoforged.fml.common.Mod;

/**
 * Data-driven compatibility pack for Cinematic Interactions: Modded Stations.
 *
 * The actual first-person scenes, inventory handling, and player movement are
 * provided by the required upstream mods. This addon contributes only verified
 * menu-backed block IDs through the upstream block tag resource.
 */
@Mod(WorkshopCinematics.MOD_ID)
public final class WorkshopCinematics {
    public static final String MOD_ID = "workshop_cinematics";

    public WorkshopCinematics() {
        // Compatibility is registered through data/cinematic_stations block tags.
    }
}
