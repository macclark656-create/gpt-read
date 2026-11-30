package dev.macclark656.workshopcinematics.network;

import dev.macclark656.workshopcinematics.WorkstationBlockMatcher;

import dev.macclark656.workshopcinematics.WorkshopCinematics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.world.level.ChunkPos;

/** Broadcasts workstation animation cues to players tracking the same chunk. */
@EventBusSubscriber(modid = WorkshopCinematics.MOD_ID)
public final class ServerCinematics {
    private ServerCinematics() {}


    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getLevel() instanceof ServerLevel level) || event.getEntity().isSpectator()) return;
        String blockKey = BuiltInRegistries.BLOCK.getKey(level.getBlockState(event.getPos()).getBlock()).toString();
        // Only broadcast cues for blocks the client animation system recognizes.
        if (!WorkstationBlockMatcher.supports(blockKey)) return;
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(event.getPos()),
                new WorkstationAnimationPayload(event.getEntity().getId(), event.getPos().immutable()));
    }
}
