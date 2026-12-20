package top.morenrx.limbuscombat.init;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.data.EntityStaggerData;
import top.morenrx.limbuscombat.data.PlayerResistanceKnowledge;

public class LCAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LimbusCombat.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EntityStaggerData>> ENTITY_STAGGER_DATA =
            ATTACHMENT_TYPES.register("entity_stagger_data", () ->
                    AttachmentType.serializable(EntityStaggerData::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerResistanceKnowledge>> PLAYER_KNOWLEDGE =
            ATTACHMENT_TYPES.register("player_knowledge", () ->
                    AttachmentType.serializable(PlayerResistanceKnowledge::new)
                            .copyOnDeath()
                            .build());

    public static void init(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
