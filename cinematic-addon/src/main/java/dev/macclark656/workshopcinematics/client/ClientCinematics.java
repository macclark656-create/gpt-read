package dev.macclark656.workshopcinematics.client;

import java.util.Locale;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Client-side workstation animation cues. These animate the first-person arm
 * and the local player's third-person model while preserving vanilla block use
 * and any screen opened by the target block.
 */
@EventBusSubscriber(modid = "workshop_cinematics", value = Dist.CLIENT)
public final class ClientCinematics {
    private static Session active;
    private static final Map<Integer, Session> synchronizedSessions = new HashMap<>();

    private ClientCinematics() {}

    /** Shared workstation check used by both client animation and server cue filtering. */
    public static boolean supportsBlockKey(String blockKey) {
        return blockKey != null && Profile.forBlockKey(blockKey) != null;
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getEntity();
        if (player == null || player.isSpectator()) return;

        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        String key = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        Profile profile = Profile.forBlockKey(key);
        if (profile == null) return;

        // Do not cancel, delay, or replace the block's normal interaction.
        active = new Session(pos.immutable(), player.getYRot(), player.getXRot(), profile, 0);
        synchronizedSessions.put(player.getId(), active);
    }

    /** Called by the server payload on the client main thread. */
    public static void startSynchronized(int playerId, BlockPos target) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.level.isLoaded(target)) return;
        var entity = minecraft.level.getEntity(playerId);
        if (!(entity instanceof Player player)) return;
        Profile profile = Profile.forBlockKey(BuiltInRegistries.BLOCK
                .getKey(minecraft.level.getBlockState(target).getBlock()).toString());
        if (profile == null) return;
        Session session = new Session(target.immutable(), player.getYRot(), player.getXRot(), profile, 0);
        synchronizedSessions.put(playerId, session);
        if (minecraft.player == player) active = session;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            active = null;
            synchronizedSessions.clear();
            return;
        }

        if (active != null) {
            Player player = minecraft.player;
            if (player == null
                    || player.blockPosition().distSqr(active.target) > 36.0
                    || !minecraft.level.isLoaded(active.target)
                    || minecraft.level.getBlockState(active.target).isAir()) {
                active = null;
            } else {
                active = active.withAge(active.age + 1);
            }
            if (active != null && active.age >= active.profile.durationTicks) active = null;
        }

        Iterator<Map.Entry<Integer, Session>> iterator = synchronizedSessions.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Session> entry = iterator.next();
            var entity = minecraft.level.getEntity(entry.getKey());
            Session session = entry.getValue();
            if (!(entity instanceof Player player) || !minecraft.level.isLoaded(session.target)
                    || minecraft.level.getBlockState(session.target).isAir()
                    || player.blockPosition().distSqr(session.target) > 36.0
                    || session.age + 1 >= session.profile.durationTicks) {
                iterator.remove();
            } else {
                entry.setValue(session.withAge(session.age + 1));
            }
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Session session = active;
        if (session == null || Minecraft.getInstance().screen != null) return;

        float progress = progress(session, 0.0F);
        float envelope = Mth.sin(progress * Mth.PI);
        float phase = progress * (float) (Math.PI * 2.0) + session.profile.phaseOffset;
        float yawOffset = Mth.sin(phase) * session.profile.yawAmplitude * envelope;
        float pitchOffset = Mth.sin(phase * 0.5F) * session.profile.pitchAmplitude * envelope;

        // Ease the view toward the actual workstation during the opening beat,
        // then release it before the interaction ends. This is camera-only:
        // it never changes the player's rotation or server-side movement state.
        Player player = Minecraft.getInstance().player;
        float focus = smoothstep(progress / 0.22F)
                * (1.0F - smoothstep((progress - 0.78F) / 0.22F));
        if (player != null && focus > 0.0F) {
            double dx = session.target.getX() + 0.5D - player.getX();
            double dy = session.target.getY() + 0.5D - (player.getY() + player.getEyeHeight());
            double dz = session.target.getZ() + 0.5D - player.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            float targetPitch = (float) -(Mth.atan2(dy, horizontal) * (180.0D / Math.PI));
            yawOffset += Mth.wrapDegrees(targetYaw - event.getYaw()) * focus;
            pitchOffset += (targetPitch - event.getPitch()) * focus;
        }

        event.setYaw(event.getYaw() + yawOffset);
        event.setPitch(Mth.clamp(event.getPitch() + pitchOffset, -85.0F, 85.0F));
    }

    /**
     * First-person arm pose. This is a real render transform, not just a
     * camera shake, and is visible for blocks that do not immediately cover
     * the world with a screen.
     */
    @SubscribeEvent
    public static void onRenderFirstPersonArm(RenderArmEvent event) {
        Session session = active;
        Minecraft minecraft = Minecraft.getInstance();
        if (session == null || minecraft.screen != null || event.getPlayer() != minecraft.player) return;

        float progress = progress(session, 0.0F);
        float envelope = Mth.sin(progress * Mth.PI);
        float phase = progress * (float) (Math.PI * 2.0) + session.profile.phaseOffset;
        float beat = Mth.sin(phase) * envelope;
        float side = event.getArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1.0F : -1.0F;

        event.getPoseStack().translate(side * 0.018F, -0.012F + Math.abs(beat) * 0.018F,
                -0.025F + session.profile.reach * envelope);
        event.getPoseStack().mulPose(Axis.XP.rotationDegrees(-session.profile.handPitch * envelope
                + beat * session.profile.handPitch * 0.35F));
        event.getPoseStack().mulPose(Axis.YP.rotationDegrees(side * beat * session.profile.handYaw));
        event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(side * session.profile.handRoll * envelope));

        // Add workstation-specific hand choreography on top of the shared
        // cinematic reach: a short lever pull, a careful depot placement, or
        // a small spell-table tracing gesture. The actual block interaction
        // and held-item rendering remain untouched.
        String workstationPath = BuiltInRegistries.BLOCK.getKey(
                minecraft.level.getBlockState(session.target).getBlock()).getPath();
        float workBeat = Mth.sin(phase * 2.0F) * envelope;
        if (Profile.containsAny(workstationPath, "cog_lever", "hand_crank", "lever")) {
            event.getPoseStack().translate(0.0F, -0.018F * envelope, -0.012F * envelope);
            event.getPoseStack().mulPose(Axis.XP.rotationDegrees(12.0F * workBeat));
            event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(side * 8.0F * envelope));
        } else if (Profile.containsAny(workstationPath, "depot", "item_vault_interface")) {
            event.getPoseStack().translate(0.0F, -0.025F * envelope, -0.035F * envelope);
            event.getPoseStack().mulPose(Axis.XP.rotationDegrees(-9.0F * envelope + 5.0F * workBeat));
        } else if (Profile.containsAny(workstationPath, "spell_table", "spellcraft",
                "spell_binding", "inscription_table", "scroll_forge")) {
            event.getPoseStack().mulPose(Axis.YP.rotationDegrees(side * 10.0F * workBeat));
            event.getPoseStack().mulPose(Axis.XP.rotationDegrees(-7.0F * envelope));
            event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(side * 5.0F * workBeat));
        }

        // The held stack follows the animated arm, so add a small tool-specific
        // wrist action instead of replacing or hiding the actual item render.
        if (event.getArm() == minecraft.player.getMainArm()) {
            String held = BuiltInRegistries.ITEM.getKey(minecraft.player.getMainHandItem().getItem()).getPath();
            if (Profile.containsAny(held, "wrench", "spanner", "screwdriver")) {
                event.getPoseStack().mulPose(Axis.YP.rotationDegrees(12.0F * beat));
                event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(9.0F * envelope));
            } else if (Profile.containsAny(held, "hammer", "mallet", "chisel")) {
                event.getPoseStack().mulPose(Axis.XP.rotationDegrees(14.0F * beat));
                event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(7.0F * envelope));
            } else if (Profile.containsAny(held, "bucket", "bottle", "flask", "tongs")) {
                event.getPoseStack().mulPose(Axis.XP.rotationDegrees(-10.0F * envelope));
                event.getPoseStack().mulPose(Axis.YP.rotationDegrees(8.0F * beat));
            } else if (Profile.containsAny(held, "pickaxe", "shovel", "hoe", "saw", "drill", "brush", "wand", "staff")) {
                event.getPoseStack().mulPose(Axis.XP.rotationDegrees(10.0F * beat));
                event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(6.0F * envelope));
            }
        }
    }

    /**
     * Third-person body animation for the local player. The model is rebuilt
     * by vanilla every frame, so these per-frame offsets do not accumulate.
     */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        Session session = event.getEntity() == minecraft.player ? active
                : synchronizedSessions.get(event.getEntity().getId());
        if (session == null || minecraft.level == null || !minecraft.level.isLoaded(session.target)) return;
        String blockPath = BuiltInRegistries.BLOCK.getKey(
                minecraft.level.getBlockState(session.target).getBlock()).getPath();

        var model = event.getRenderer().getModel();
        float progress = progress(session, event.getPartialTick());
        float envelope = Mth.sin(progress * Mth.PI);
        float phase = progress * (float) (Math.PI * 2.0) + session.profile.phaseOffset;
        float reach = Mth.sin(phase) * envelope;

        // Three readable beats: a brief walk-in-place cue, focused work,
        // and a release/weight-shift. This is render-only staging; it never
        // changes the player's actual world coordinates.
        float approach = 1.0F - Mth.clamp(progress / 0.22F, 0.0F, 1.0F);
        float release = Mth.clamp((progress - 0.82F) / 0.18F, 0.0F, 1.0F);
        float walkBeat = Mth.sin(progress * 30.0F) * approach;
        float workBeat = Mth.sin(phase * 2.0F);
        float lean = envelope * (0.10F + 0.045F * workBeat) + 0.08F * approach;

        model.body.xRot += lean;
        model.body.yRot += 0.035F * reach;
        model.body.zRot += 0.025F * Mth.sin(phase) * envelope;

        model.head.xRot += -lean * 0.45F + 0.035F * workBeat * envelope;
        model.head.yRot += -0.045F * reach;
        model.head.zRot += -0.025F * Mth.sin(phase) * envelope;

        model.rightArm.xRot += -0.82F * envelope + reach * 0.30F
                + 0.10F * workBeat * envelope;
        model.rightArm.yRot += -0.14F + reach * 0.18F;
        model.rightArm.zRot += -0.17F * envelope;
        String held = BuiltInRegistries.ITEM.getKey(event.getEntity().getMainHandItem().getItem()).getPath();
        if (Profile.containsAny(held, "wrench", "spanner", "screwdriver")) {
            model.rightArm.xRot += 0.16F * workBeat * envelope;
            model.rightArm.yRot += 0.12F * envelope;
            model.rightArm.zRot += 0.10F * workBeat * envelope;
        } else if (Profile.containsAny(held, "hammer", "mallet", "chisel")) {
            model.rightArm.xRot += 0.22F * workBeat * envelope;
            model.rightArm.zRot += 0.08F * envelope;
        } else if (Profile.containsAny(held, "bucket", "bottle", "flask", "tongs")) {
            model.rightArm.xRot += -0.12F * envelope;
            model.leftArm.xRot += -0.10F * envelope;
        } else if (Profile.containsAny(held, "pickaxe", "shovel", "hoe", "saw", "drill", "brush", "wand", "staff")) {
            model.rightArm.xRot += 0.18F * workBeat * envelope;
            model.rightArm.zRot += 0.06F * workBeat * envelope;
        }
        // Distinct third-person hand actions mirror the first-person cues,
        // so nearby players can read what the workstation user is doing.
        if (Profile.containsAny(blockPath, "cog_lever", "hand_crank", "lever")) {
            model.rightArm.xRot += 0.18F * workBeat * envelope;
            model.rightArm.yRot += 0.10F * envelope;
            model.rightArm.zRot += -0.08F * workBeat * envelope;
        } else if (Profile.containsAny(blockPath, "depot", "item_vault_interface")) {
            model.rightArm.xRot += -0.16F * envelope + 0.08F * workBeat * envelope;
            model.rightArm.yRot += -0.06F * envelope;
        } else if (Profile.containsAny(blockPath, "spell_table", "spellcraft",
                "spell_binding", "inscription_table", "scroll_forge")) {
            model.rightArm.xRot += -0.10F * envelope + 0.10F * workBeat * envelope;
            model.rightArm.yRot += 0.16F * workBeat * envelope;
            model.rightArm.zRot += 0.08F * workBeat * envelope;
            model.leftArm.xRot += -0.08F * envelope;
            model.leftArm.yRot += -0.08F * workBeat * envelope;
        }

        model.leftArm.xRot += -0.50F * envelope - reach * 0.20F
                - 0.07F * workBeat * envelope;
        model.leftArm.yRot += 0.11F - reach * 0.13F;
        model.leftArm.zRot += 0.13F * envelope;

        // A small weight shift and bent-knee counter pose make the movement
        // read as a whole-body lean rather than detached moving arms.
        boolean seatedWork = Profile.containsAny(blockPath, "loom", "cartography", "enchanting",
                "brewing", "cooking_pot", "cooking_station", "arcane", "alchemical", "ritual");
        float seated = seatedWork ? envelope : 0.0F;
        if (seatedWork) {
            // A render-only seated/low-work pose. It never mounts the player or
            // changes collision, movement input, or server-side position.
            model.body.y += 1.2F * seated;
            model.body.xRot += 0.08F * seated;
        }

        model.rightLeg.xRot += 0.12F * envelope + 0.045F * workBeat * envelope
                + 0.42F * walkBeat + 0.08F * release - 0.92F * seated;
        model.leftLeg.xRot += -0.07F * envelope - 0.035F * workBeat * envelope
                - 0.42F * walkBeat - 0.05F * release - 0.92F * seated;
        model.rightLeg.yRot += 0.035F * reach;
        model.leftLeg.yRot += 0.025F * reach;
        model.rightLeg.zRot += -0.025F * envelope + 0.035F * walkBeat;
        model.leftLeg.zRot += 0.025F * envelope - 0.035F * walkBeat;
        model.body.xRot += 0.025F * release;
        model.body.yRot += 0.018F * release;
    }

    private static float progress(Session session, float partialTick) {
        return Mth.clamp((session.age + partialTick) / (float) session.profile.durationTicks, 0.0F, 1.0F);
    }

    private static float smoothstep(float value) {
        float t = Mth.clamp(value, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private record Session(BlockPos target, float baseYaw, float basePitch, Profile profile, int age) {
        private Session withAge(int nextAge) {
            return new Session(target, baseYaw, basePitch, profile, nextAge);
        }
    }

    private record Profile(int durationTicks, float yawAmplitude, float pitchAmplitude, float phaseOffset,
            float handPitch, float handYaw, float handRoll, float reach) {
        private static Profile forBlockKey(String key) {
            String normalized = key.toLowerCase(Locale.ROOT);
            String path = normalized.substring(normalized.indexOf(':') + 1);

            // Storage is an explicit deny-list and always wins over broad
            // workstation-name matching.
            if (containsAny(path, "chest", "barrel", "drawer", "backpack", "shulker",
                    "crate", "storage", "sack", "bag", "trapped_chest", "ender_chest", "sophisticated", "locker", "cabinet", "safe", "mailbox", "shipping_container")) {
                return null;
            }

            // Different hand/camera signatures make each supported station
            // feel distinct without replacing its vanilla interaction.
            // Create and its installed addon ecosystem. Match workstation-like block paths,
            // never a namespace alone, so decorative blocks remain untouched.
            if (containsAny(path, "mechanical_crafter", "sequenced_assembly")) return profile(36, 3.2F, 1.4F, 0.0F, 42, 18, 14, -0.045F);
            if (containsAny(path, "mechanical_press", "pressing", "stamping")) return profile(30, 2.6F, 1.6F, 0.7F, 58, 8, 20, -0.060F);
            if (containsAny(path, "mechanical_mixer", "mixer", "mixing")) return profile(34, 3.0F, 1.1F, 1.4F, 35, 24, 8, -0.035F);
            if (containsAny(path, "deployer", "applicator", "assembler")) return profile(28, 1.8F, 1.8F, 2.1F, 64, 12, 24, -0.075F);
            if (containsAny(path, "depot", "item_vault_interface")) return profile(32, 2.1F, 1.2F, 2.45F, 46, 18, 12, -0.050F);
            if (containsAny(path, "millstone", "mill", "grinder")) return profile(32, 2.4F, 1.0F, 2.8F, 38, 30, 12, -0.040F);
            if (containsAny(path, "saw", "sawmill", "cutting")) return profile(30, 2.0F, 1.5F, 3.5F, 52, 4, 28, -0.055F);
            if (containsAny(path, "crushing_wheel", "crusher", "crushing")) return profile(28, 3.4F, 1.2F, 4.2F, 44, 28, 18, -0.050F);
            if (containsAny(path, "basin", "spout", "casting", "foundry", "coke_oven",
                    "distillation_tower", "industrial_crucible", "industrial_blasting",
                    "steel_mill", "blast_furnace")) return profile(32, 2.2F, 1.7F, 4.9F, 48, 16, 10, -0.065F);
            if (containsAny(path, "mechanical_drill", "drill", "borer")) return profile(26, 1.6F, 1.4F, 5.6F, 62, 5, 26, -0.070F);
            if (containsAny(path, "blaze_burner", "heater", "boiler", "steam_engine")) return profile(28, 1.5F, 1.1F, 1.1F, 30, 8, 8, -0.025F);
            if (containsAny(path, "fluid_tank", "tank", "pump", "pipe")) return profile(26, 1.7F, 1.0F, 2.2F, 34, 14, 8, -0.030F);

            if (containsAny(path, "cog_lever", "hand_crank", "lever")) return profile(24, 1.5F, 1.8F, 0.55F, 52, 26, 18, -0.065F);
            if (containsAny(path, "spell_table", "spellcraft", "spell_binding")) return profile(34, 2.3F, 1.4F, 2.35F, 38, 22, 16, -0.045F);
            if (containsAny(path, "crafting_table", "workbench")) return profile(28, 2.1F, 1.0F, 0.2F, 46, 12, 10, -0.050F);
            if (containsAny(path, "smithing_table", "anvil", "grindstone", "tinker", "workstation")) return profile(26, 1.7F, 1.4F, 0.9F, 60, 3, 22, -0.060F);
            if (containsAny(path, "cartography_table", "fletching_table", "loom")) return profile(30, 2.5F, 0.8F, 1.8F, 32, 20, 8, -0.035F);
            if (containsAny(path, "stonecutter", "enchanting_table", "brewing_stand", "arcane", "alchemical", "infusion", "ritual",
                    "inscription_table", "scroll_forge", "arcane_anvil", "alchemist_cauldron")) return profile(32, 2.0F, 1.3F, 2.7F, 40, 14, 12, -0.045F);
            if (containsAny(path, "furnace", "smoker", "campfire", "kiln", "smelter", "blast_furnace", "crucible")) return profile(24, 1.4F, 0.9F, 3.6F, 28, 8, 8, -0.030F);

            // Farmer's Delight family: namespace-aware profiles ensure these
            // stations are covered even when their registry paths are short.
            if (normalized.startsWith("farmersdelight:") || normalized.startsWith("culturaldelights:")
                    || normalized.startsWith("siftsdelight:")) {
                if (containsAny(path, "cooking_pot", "cooking_station", "skillet", "stove"))
                    return profile(38, 2.8F, 1.3F, 1.15F, 42, 22, 12, -0.050F);
                if (containsAny(path, "cutting_board", "knife_block", "food_prep"))
                    return profile(30, 2.1F, 1.6F, 2.35F, 56, 8, 24, -0.060F);
                if (containsAny(path, "basket", "sack", "crate", "storage", "cabinet"))
                    return null;
            }

            // Farmer's Delight and food-production workstations.
            if (containsAny(path, "cooking_pot", "cutting_board", "skillet", "stove",
                    "cooking_station", "chef_station", "food_prep", "food_processor"))
                return profile(34, 2.4F, 1.2F, 1.25F, 38, 20, 10, -0.045F);

            // Create: Big Cannons and heavy manufacturing stations.
            if (containsAny(path, "cannon_builder", "cannon_mount", "boring_machine",
                    "cannon_drill", "autocannon", "built_up", "casting_spot", "melting_pot"))
                return profile(34, 2.8F, 1.7F, 2.15F, 60, 8, 22, -0.065F);

            // The Factory Must Grow and other industrial production blocks.
            if (containsAny(path, "lathe", "industrial_mixer", "industrial_fan",
                    "electric_furnace", "industrial_furnace", "chemical_reactor",
                    "extractor", "centrifuge", "industrial_crucible", "vat",
                    "refinery", "distiller", "pressurizer", "rolling_mill"))
                return profile(32, 2.5F, 1.5F, 3.05F, 50, 16, 18, -0.055F);

            // Sifting, milling, and farm-processing stations.
            if (containsAny(path, "sifter", "sieve", "thresher", "flour_mill",
                    "grain_mill", "juicer", "squeezer", "presser", "fermenter",
                    "composter", "seed_oil"))
                return profile(30, 2.2F, 1.0F, 4.1F, 42, 18, 12, -0.040F);

            // Spellcraft, inscription, and alchemical workbenches from the
            // Iron's Spells ecosystem and its addons.
            if (containsAny(path, "scribes_table", "alchemy_table", "alchemist_table",
                    "imbuement", "arcane_workbench", "spell_table", "spell_binding",
                    "inscription_table", "scroll_forge", "rune_altar", "ritual_altar"))
                return profile(36, 2.4F, 1.5F, 5.0F, 40, 24, 16, -0.050F);

            // Pastel-style ritual, crystal, and tinkering stations.
            if (containsAny(path, "tinkering_table", "crystal_workbench", "crystal_altar",
                    "pedestal", "ritual_table", "altar_of", "altar"))
                return profile(34, 2.1F, 1.3F, 5.7F, 36, 18, 14, -0.045F);

            // Conservative fallback: match recognizable workstations and processing
            // blocks, but do not treat every block called "machine", "industrial",
            // "generator", or "mill" as an interaction station.
            if (containsAny(path, "crafting_table", "workbench", "processing",
                    "press", "mixer", "assembler", "fabricator", "refinery",
                    "crusher", "grinder", "sawmill", "kiln", "smelter", "foundry",
                    "furnace", "compressor", "centrifuge", "extruder", "rolling_mill",
                    "casting", "washer", "cutting_board", "cooking_pot", "stove",
                    "frying", "infuser", "squeezer", "mechanical_harvester",
                    "mechanical_plough", "thresher", "dryer", "pressurizer",
                    "arcane_workbench", "spell_table", "enchanting", "alchemy",
                    "distillery", "mortar", "pestle", "mixing_cauldron",
                    "cooking_station", "chef_station", "mechanical_crafter",
                    "mechanical_press", "mechanical_mixer", "mechanical_saw",
                    "industrial_mixer", "distillation", "coke_oven", "steel_mill",
                    "inscription_table", "scroll_forge", "sifter", "sieve",
                    "grain_mill", "flour_mill", "juicer", "fermenter",
                    "lathe", "rolling", "vat", "extractor", "melting_pot",
                    "cannon_builder", "boring_machine", "gunsmithing",
                    "scribes_table", "imbuement", "rune_altar", "ritual_altar")) {
                return profile(26, 2.0F, 1.0F, 0.0F, 42, 16, 12, -0.045F);
            }
            return null;
        }

        private static Profile profile(int duration, float yaw, float pitch, float phase,
                float handPitch, float handYaw, float handRoll, float reach) {
            return new Profile(duration, yaw, pitch, phase, handPitch, handYaw, handRoll, reach);
        }

        private static boolean containsAny(String value, String... terms) {
            for (String term : terms) {
                if (value.contains(term)) return true;
            }
            return false;
        }
    }
}
