package dev.macclark656.workshopcinematics.network;

import dev.macclark656.workshopcinematics.WorkshopCinematics;
import dev.macclark656.workshopcinematics.client.ClientCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Small server-authoritative cue packet. It synchronizes only the cinematic
 * target and actor id; it never changes movement, inventory, or block state.
 */
public record WorkstationAnimationPayload(int playerId, BlockPos target)
        implements CustomPacketPayload {
    public static final Type<WorkstationAnimationPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(WorkshopCinematics.MOD_ID, "workstation_animation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkstationAnimationPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, WorkstationAnimationPayload::playerId,
                    BlockPos.STREAM_CODEC, WorkstationAnimationPayload::target,
                    WorkstationAnimationPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @EventBusSubscriber(modid = WorkshopCinematics.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {}

        @SubscribeEvent
        public static void register(RegisterPayloadHandlersEvent event) {
            PayloadRegistrar registrar = event.registrar("1");
            registrar.playToClient(TYPE, STREAM_CODEC, (payload, context) ->
                    context.enqueueWork(() -> ClientCinematics.startSynchronized(
                            payload.playerId(), payload.target())));
        }
    }
}
