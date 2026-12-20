package top.morenrx.limbuscombat.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.data.EntityStaggerData;
import top.morenrx.limbuscombat.init.LCAttachments;

public record S2CSyncEntityStaggerPacket(
        int entityId,
        int brokenMask,
        int staggerRemainingTicks,
        int staggerAmplifier
) implements CustomPacketPayload {
    public static final Type<S2CSyncEntityStaggerPacket> TYPE =
            new Type<>(LimbusCombat.id("sync_entity_stagger"));

    public static final StreamCodec<FriendlyByteBuf, S2CSyncEntityStaggerPacket> STREAM_CODEC =
            StreamCodec.of(S2CSyncEntityStaggerPacket::write, S2CSyncEntityStaggerPacket::read);

    private static void write(FriendlyByteBuf buf, S2CSyncEntityStaggerPacket packet) {
        buf.writeVarInt(packet.entityId);
        buf.writeVarInt(packet.brokenMask);
        buf.writeVarInt(packet.staggerRemainingTicks);
        buf.writeVarInt(packet.staggerAmplifier);
    }

    private static S2CSyncEntityStaggerPacket read(FriendlyByteBuf buf) {
        return new S2CSyncEntityStaggerPacket(
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(S2CSyncEntityStaggerPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() == null) return;
            Entity entity = context.player().level().getEntity(packet.entityId());
            if (entity != null) {
                EntityStaggerData data = entity.getData(LCAttachments.ENTITY_STAGGER_DATA);
                data.setBrokenThresholdMask(packet.brokenMask());
                data.setStaggerState(packet.staggerRemainingTicks(), packet.staggerAmplifier());
            }
        });
    }
}
