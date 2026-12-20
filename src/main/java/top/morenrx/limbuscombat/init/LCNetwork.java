package top.morenrx.limbuscombat.init;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import top.morenrx.limbuscombat.network.S2CSpawnStaggerPopupPacket;
import top.morenrx.limbuscombat.network.S2CSyncBossBarThresholdsPacket;
import top.morenrx.limbuscombat.network.S2CSyncConfigSnapshotPacket;
import top.morenrx.limbuscombat.network.S2CSyncEntityStaggerPacket;
import top.morenrx.limbuscombat.network.S2CSyncPlayerKnowledgePacket;

public class LCNetwork {
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LCNetwork::registerPayloads);
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                S2CSyncPlayerKnowledgePacket.TYPE,
                S2CSyncPlayerKnowledgePacket.STREAM_CODEC,
                S2CSyncPlayerKnowledgePacket::handle
        );
        registrar.playToClient(
                S2CSyncEntityStaggerPacket.TYPE,
                S2CSyncEntityStaggerPacket.STREAM_CODEC,
                S2CSyncEntityStaggerPacket::handle
        );
        registrar.playToClient(
                S2CSyncConfigSnapshotPacket.TYPE,
                S2CSyncConfigSnapshotPacket.STREAM_CODEC,
                S2CSyncConfigSnapshotPacket::handle
        );
        registrar.playToClient(
                S2CSyncBossBarThresholdsPacket.TYPE,
                S2CSyncBossBarThresholdsPacket.STREAM_CODEC,
                S2CSyncBossBarThresholdsPacket::handle
        );
        registrar.playToClient(
                S2CSpawnStaggerPopupPacket.TYPE,
                S2CSpawnStaggerPopupPacket.STREAM_CODEC,
                S2CSpawnStaggerPopupPacket::handle
        );
    }
}
