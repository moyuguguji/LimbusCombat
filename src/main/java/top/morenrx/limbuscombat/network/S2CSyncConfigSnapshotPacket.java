package top.morenrx.limbuscombat.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.client.ClientCombatCache;
import top.morenrx.limbuscombat.init.LCConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record S2CSyncConfigSnapshotPacket(
        double[] defaultResistances,
        Map<ResourceLocation, double[]> entityResistances,
        List<LCConfig.ThresholdSpec> defaultThresholds,
        Map<ResourceLocation, List<LCConfig.ThresholdSpec>> entityThresholds,
        double[] staggerMultipliers
) implements CustomPacketPayload {

    public static final Type<S2CSyncConfigSnapshotPacket> TYPE =
            new Type<>(LimbusCombat.id("sync_config_snapshot"));

    public static final StreamCodec<FriendlyByteBuf, S2CSyncConfigSnapshotPacket> STREAM_CODEC =
            StreamCodec.of(S2CSyncConfigSnapshotPacket::write, S2CSyncConfigSnapshotPacket::read);

    public static S2CSyncConfigSnapshotPacket fromConfig() {
        LCConfig cfg = LCConfig.INSTANCE;
        return new S2CSyncConfigSnapshotPacket(
                new double[]{
                        cfg.defaultSlashResistance.get(),
                        cfg.defaultPierceResistance.get(),
                        cfg.defaultBluntResistance.get()
                },
                cfg.getParsedEntityResistances(),
                cfg.getParsedDefaultThresholds(),
                cfg.getParsedEntityThresholds(),
                new double[]{
                        cfg.staggerMultiplier1.get(),
                        cfg.staggerMultiplier2.get(),
                        cfg.staggerMultiplier3.get()
                }
        );
    }

    private static void write(FriendlyByteBuf buf, S2CSyncConfigSnapshotPacket packet) {
        for (int i = 0; i < 3; i++) {
            buf.writeDouble(packet.defaultResistances[i]);
        }
        buf.writeVarInt(packet.entityResistances.size());
        for (Map.Entry<ResourceLocation, double[]> e : packet.entityResistances.entrySet()) {
            buf.writeResourceLocation(e.getKey());
            for (int i = 0; i < 3; i++) {
                buf.writeDouble(e.getValue()[i]);
            }
        }
        writeThresholdList(buf, packet.defaultThresholds);
        buf.writeVarInt(packet.entityThresholds.size());
        for (Map.Entry<ResourceLocation, List<LCConfig.ThresholdSpec>> e : packet.entityThresholds.entrySet()) {
            buf.writeResourceLocation(e.getKey());
            writeThresholdList(buf, e.getValue());
        }
        for (int i = 0; i < 3; i++) {
            buf.writeDouble(packet.staggerMultipliers[i]);
        }
    }

    private static void writeThresholdList(FriendlyByteBuf buf, List<LCConfig.ThresholdSpec> list) {
        buf.writeVarInt(list.size());
        for (LCConfig.ThresholdSpec spec : list) {
            buf.writeFloat(spec.value());
            buf.writeBoolean(spec.isPercentage());
        }
    }

    private static List<LCConfig.ThresholdSpec> readThresholdList(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<LCConfig.ThresholdSpec> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            float val = buf.readFloat();
            boolean pct = buf.readBoolean();
            list.add(new LCConfig.ThresholdSpec(val, pct));
        }
        return list;
    }

    private static S2CSyncConfigSnapshotPacket read(FriendlyByteBuf buf) {
        double[] defRes = new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()};
        int resCount = buf.readVarInt();
        Map<ResourceLocation, double[]> entRes = new HashMap<>(resCount);
        for (int i = 0; i < resCount; i++) {
            ResourceLocation id = buf.readResourceLocation();
            entRes.put(id, new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()});
        }
        List<LCConfig.ThresholdSpec> defThr = readThresholdList(buf);
        int thrCount = buf.readVarInt();
        Map<ResourceLocation, List<LCConfig.ThresholdSpec>> entThr = new HashMap<>(thrCount);
        for (int i = 0; i < thrCount; i++) {
            ResourceLocation id = buf.readResourceLocation();
            entThr.put(id, readThresholdList(buf));
        }
        double[] staggerMults = new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()};
        return new S2CSyncConfigSnapshotPacket(defRes, entRes, defThr, entThr, staggerMults);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(S2CSyncConfigSnapshotPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientCombatCache.updateConfigSnapshot(
                packet.defaultResistances(),
                packet.entityResistances(),
                packet.defaultThresholds(),
                packet.entityThresholds(),
                packet.staggerMultipliers()
        ));
    }
}
