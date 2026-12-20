package top.morenrx.limbuscombat.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.client.ClientCombatCache;

import java.util.UUID;

public record S2CSyncBossBarThresholdsPacket(UUID bossEventId, float[] activeRatios) implements CustomPacketPayload {
    public static final Type<S2CSyncBossBarThresholdsPacket> TYPE =
            new Type<>(LimbusCombat.id("sync_boss_bar_thresholds"));

    public static final StreamCodec<FriendlyByteBuf, S2CSyncBossBarThresholdsPacket> STREAM_CODEC =
            StreamCodec.of(S2CSyncBossBarThresholdsPacket::write, S2CSyncBossBarThresholdsPacket::read);

    private static void write(FriendlyByteBuf buf, S2CSyncBossBarThresholdsPacket packet) {
        buf.writeUUID(packet.bossEventId);
        buf.writeVarInt(packet.activeRatios.length);
        for (float ratio : packet.activeRatios) {
            buf.writeFloat(ratio);
        }
    }

    private static S2CSyncBossBarThresholdsPacket read(FriendlyByteBuf buf) {
        UUID id = buf.readUUID();
        int len = buf.readVarInt();
        float[] ratios = new float[len];
        for (int i = 0; i < len; i++) {
            ratios[i] = buf.readFloat();
        }
        return new S2CSyncBossBarThresholdsPacket(id, ratios);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(S2CSyncBossBarThresholdsPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientCombatCache.updateBossBarThresholds(packet.bossEventId(), packet.activeRatios()));
    }
}
