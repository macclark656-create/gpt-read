package dev.macclark656.workshopcinematics.client;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Lightweight client-side camera beats for non-storage workstations.
 *
 * Existing screens are never cancelled or replaced. The camera effect is
 * deliberately short and stops if a screen opens, the player moves away,
 * changes dimension, or loses the target block.
 */
@EventBusSubscriber(modid = "workshop_cinematics", value = Dist.CLIENT)
public final class ClientCinematics {
    private static Session active;

    private ClientCinematics() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide()) return;
        Player player = event.getEntity();
        if (player == null || player.isSpectator()) return;

        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        String key = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        Profile profile = Profile.forBlockKey(key);
        if (profile == null) return;

        // Keep the interaction itself entirely vanilla; this only schedules a
        // short camera cue. Do not alter the event result or open/close screens.
        active = new Session(pos.immutable(), player.getYRot(), player.getXRot(), profile, 0);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (active == null) return;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.screen != null) {
            active = null;
            return;
        }

        if (player.blockPosition().distSqr(active.target) > 36.0
                || !minecraft.level.isLoaded(active.target)
                || minecraft.level.getBlockState(active.target).isAir()) {
            active = null;
            return;
        }

        active = active.withAge(active.age + 1);
        if (active.age >= active.profile.durationTicks) active = null;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Session session = active;
        if (session == null) return;

        float progress = Mth.clamp(session.age / (float) session.profile.durationTicks, 0.0F, 1.0F);
        // Ease in and out so the camera never snaps.
        float envelope = Mth.sin(progress * Mth.PI);
        float phase = progress * (float) (Math.PI * 2.0) + session.profile.phaseOffset;
        float yawOffset = Mth.sin(phase) * session.profile.yawAmplitude * envelope;
        float pitchOffset = Mth.sin(phase * 0.5F) * session.profile.pitchAmplitude * envelope;

        event.setYaw(session.baseYaw + yawOffset);
        event.setPitch(Mth.clamp(session.basePitch + pitchOffset, -85.0F, 85.0F));
    }

    private record Session(BlockPos target, float baseYaw, float basePitch, Profile profile, int age) {
        private Session withAge(int nextAge) {
            return new Session(target, baseYaw, basePitch, profile, nextAge);
        }
    }

    private record Profile(int durationTicks, float yawAmplitude, float pitchAmplitude, float phaseOffset) {
        private static Profile forBlockKey(String key) {
            String normalized = key.toLowerCase(Locale.ROOT);
            String path = normalized.substring(normalized.indexOf(':') + 1);

            // Storage is an explicit deny-list and always wins over broad
            // workstation-name matching.
            if (containsAny(path, "chest", "barrel", "drawer", "backpack", "shulker",
                    "crate", "storage", "sack", "bag", "trapped_chest")) {
                return null;
            }

            // Per-station camera signatures. These are intentionally subtle:
            // they add a short establishing motion without changing gameplay.
            if (path.contains("mechanical_crafter")) return new Profile(34, 3.2F, 1.4F, 0.0F);
            if (path.contains("mechanical_press")) return new Profile(30, 2.6F, 1.6F, 0.7F);
            if (path.contains("mechanical_mixer") || path.equals("mixer")) return new Profile(32, 3.0F, 1.1F, 1.4F);
            if (path.contains("deployer")) return new Profile(24, 1.8F, 1.8F, 2.1F);
            if (path.contains("millstone")) return new Profile(30, 2.4F, 1.0F, 2.8F);
            if (path.contains("saw")) return new Profile(28, 2.0F, 1.5F, 3.5F);
            if (path.contains("crushing_wheel")) return new Profile(26, 3.4F, 1.2F, 4.2F);
            if (path.contains("basin") || path.contains("spout")) return new Profile(30, 2.2F, 1.7F, 4.9F);
            if (path.contains("mechanical_drill")) return new Profile(24, 1.6F, 1.4F, 5.6F);

            if (containsAny(path, "crafting_table", "workbench")) return new Profile(28, 2.1F, 1.0F, 0.2F);
            if (containsAny(path, "smithing_table", "anvil", "grindstone")) return new Profile(26, 1.7F, 1.4F, 0.9F);
            if (containsAny(path, "cartography_table", "fletching_table", "loom")) return new Profile(30, 2.5F, 0.8F, 1.8F);
            if (containsAny(path, "stonecutter", "enchanting_table", "brewing_stand")) return new Profile(32, 2.0F, 1.3F, 2.7F);
            if (containsAny(path, "furnace", "smoker", "campfire")) return new Profile(24, 1.4F, 0.9F, 3.6F);

            // Generic modded crafting/processing names are a conservative fallback.
            if (containsAny(path, "crafting", "processing", "press", "mixer", "assembler",
                    "fabricator", "refinery", "crusher", "grinder", "sawmill")) {
                return new Profile(26, 2.0F, 1.0F, 0.0F);
            }
            return null;
        }

        private static boolean containsAny(String value, String... terms) {
            for (String term : terms) {
                if (value.contains(term)) return true;
            }
            return false;
        }
    }
}
