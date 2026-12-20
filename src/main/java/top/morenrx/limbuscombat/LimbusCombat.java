package top.morenrx.limbuscombat;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.command.LCCommands;
import top.morenrx.limbuscombat.event.CombatEventHandler;
import top.morenrx.limbuscombat.init.*;
import top.morenrx.limbuscombat.network.S2CSyncConfigSnapshotPacket;

@Mod(LimbusCombat.MODID)
public class LimbusCombat {
    public static final String MODID = "limbus_combat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LimbusCombat(IEventBus modEventBus, ModContainer modContainer) {
        LCConfig.init(modEventBus, modContainer);
        LCAttributes.init(modEventBus);
        LCMobEffects.init(modEventBus);
        LCAttachments.init(modEventBus);
        LCNetwork.init(modEventBus);

        modEventBus.addListener(LimbusCombat::onConfigReload);

        CombatEventHandler.init();
        LCCommands.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            LCClient.init(modEventBus, modContainer);
        }
    }

    private static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != LCConfig.INSTANCE.SPEC) {
            return;
        }
        LCConfig.INSTANCE.rebuildCache();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.execute(() -> {
                PacketDistributor.sendToAllPlayers(S2CSyncConfigSnapshotPacket.fromConfig());
                for (ServerLevel level : server.getAllLevels()) {
                    for (Entity entity : level.getAllEntities()) {
                        if (entity instanceof LivingEntity living && !(living instanceof ArmorStand)) {
                            for (PhysicalAttackType type : PhysicalAttackType.values()) {
                                AttributeInstance attr = living.getAttribute(type.getResistanceAttribute());
                                if (attr != null) {
                                    attr.setBaseValue(LCConfig.INSTANCE.getDefaultResistance(living.getType(), type));
                                }
                            }
                        }
                    }
                }
            });
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
