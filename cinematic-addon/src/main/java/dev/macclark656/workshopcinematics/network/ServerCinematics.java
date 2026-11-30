package dev.macclark656.workshopcinematics.network;

import dev.macclark656.workshopcinematics.WorkshopCinematics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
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
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(event.getPos()),
                new WorkstationAnimationPayload(event.getEntity().getId(), event.getPos().immutable()));
    }
}
