package dev.macclark656.workshopcinematics.client;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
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

        active.age++;
        if (active.age >= active.profile.durationTicks) active = null;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Session session = active;
        if (session == null) return;

        float progress = Mth.clamp(session.age / (float) session.profile.durationTicks, 0.0F, 1.0F);
        // Ease in and out so the camera never snaps.
        float envelope = Mth.sin(progress * Mth.PI);
        float phase = progress * Mth.TWO_PI;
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

    private record Profile(int durationTicks, float yawAmplitude, float pitchAmplitude) {
        private static Profile forBlockKey(String key) {
            String normalized = key.toLowerCase(Locale.ROOT);
            String path = normalized.substring(normalized.indexOf(':') + 1);

            // Storage is an explicit deny-list and always wins over broad
            // workstation-name matching.
            if (containsAny(path, "chest", "barrel", "drawer", "backpack", "shulker",
                    "crate", "storage", "sack", "bag", "trapped_chest")) {
                return null;
            }

            // Vanilla stations and processing blocks with recognizable use.
            if (containsAny(path, "crafting_table", "workbench", "smithing_table",
                    "cartography_table", "fletching_table", "loom", "stonecutter",
                    "grindstone", "anvil", "enchanting_table", "brewing_stand",
                    "furnace", "blast_furnace", "smoker", "campfire", "saw",
                    "millstone", "mechanical_press", "mechanical_mixer",
                    "mechanical_crafter", "deployer", "crushing_wheel",
                    "basin", "spout", "mechanical_saw", "mechanical_drill",
                    "mechanical_harvester", "mechanical_plough", "mechanical_roller")) {
                if (containsAny(path, "furnace", "campfire", "crushing_wheel", "mechanical_drill")) {
                    return new Profile(24, 1.7F, 1.0F);
                }
                if (containsAny(path, "saw", "millstone", "mechanical_press", "mechanical_mixer",
                        "deployer", "mechanical_crafter", "basin", "spout")) {
                    return new Profile(30, 2.8F, 1.3F);
                }
                return new Profile(26, 2.1F, 1.1F);
            }

            // Conservative generic compatibility for clearly named modded
            // crafting/processing blocks. GUI-bearing blocks remain untouched
            // because the session is cancelled as soon as a screen opens.
            if (containsAny(path, "crafting", "processing", "press", "mixer", "assembler",
                    "fabricator", "refinery", "crusher", "grinder", "sawmill")) {
                return new Profile(26, 2.0F, 1.0F);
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
