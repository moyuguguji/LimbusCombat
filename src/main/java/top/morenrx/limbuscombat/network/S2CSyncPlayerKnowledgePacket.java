package top.morenrx.limbuscombat.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.client.ClientCombatCache;
import top.morenrx.limbuscombat.init.LCAttachments;

import java.util.HashMap;
import java.util.Map;

public record S2CSyncPlayerKnowledgePacket(Map<ResourceLocation, Byte> unlockedMap) implements CustomPacketPayload {
    public static final Type<S2CSyncPlayerKnowledgePacket> TYPE =
            new Type<>(LimbusCombat.id("sync_player_knowledge"));

    public static final StreamCodec<FriendlyByteBuf, S2CSyncPlayerKnowledgePacket> STREAM_CODEC =
            StreamCodec.of(S2CSyncPlayerKnowledgePacket::write, S2CSyncPlayerKnowledgePacket::read);

    private static void write(FriendlyByteBuf buf, S2CSyncPlayerKnowledgePacket packet) {
        buf.writeVarInt(packet.unlockedMap.size());
        for (Map.Entry<ResourceLocation, Byte> entry : packet.unlockedMap.entrySet()) {
            buf.writeResourceLocation(entry.getKey());
            buf.writeByte(entry.getValue());
        }
    }

    private static S2CSyncPlayerKnowledgePacket read(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        Map<ResourceLocation, Byte> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            ResourceLocation id = buf.readResourceLocation();
            byte mask = buf.readByte();
            map.put(id, mask);
        }
        return new S2CSyncPlayerKnowledgePacket(map);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(S2CSyncPlayerKnowledgePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientCombatCache.updateKnowledge(packet.unlockedMap());
            if (context.player() != null) {
                context.player().getData(LCAttachments.PLAYER_KNOWLEDGE).replaceFrom(packet.unlockedMap());
            }
        });
    }
}
