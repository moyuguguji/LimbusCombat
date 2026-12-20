package top.morenrx.limbuscombat.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.client.StaggerPopupStore;

public record S2CSpawnStaggerPopupPacket(
        int entityId,
        int amplifier,
        double x,
        double y,
        double z
) implements CustomPacketPayload {
    public static final Type<S2CSpawnStaggerPopupPacket> TYPE =
            new Type<>(LimbusCombat.id("spawn_stagger_popup"));

    public static final StreamCodec<FriendlyByteBuf, S2CSpawnStaggerPopupPacket> STREAM_CODEC =
            StreamCodec.of(S2CSpawnStaggerPopupPacket::write, S2CSpawnStaggerPopupPacket::read);

    private static void write(FriendlyByteBuf buf, S2CSpawnStaggerPopupPacket packet) {
        buf.writeVarInt(packet.entityId);
        buf.writeVarInt(packet.amplifier);
        buf.writeDouble(packet.x);
        buf.writeDouble(packet.y);
        buf.writeDouble(packet.z);
    }

    private static S2CSpawnStaggerPopupPacket read(FriendlyByteBuf buf) {
        return new S2CSpawnStaggerPopupPacket(
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(S2CSpawnStaggerPopupPacket packet, IPayloadContext context) {
        context.enqueueWork(() ->
                StaggerPopupStore.spawn(packet.entityId(), packet.amplifier(), packet.x(), packet.y(), packet.z()));
    }
}
