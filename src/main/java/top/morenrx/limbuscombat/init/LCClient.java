package top.morenrx.limbuscombat.init;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.client.ClientCombatCache;
import top.morenrx.limbuscombat.client.StaggerPopupStore;
import top.morenrx.limbuscombat.client.render.StaggerPopupRenderer;
import top.morenrx.limbuscombat.client.tooltip.AttackTypeTooltipData;
import top.morenrx.limbuscombat.client.tooltip.ClientAttackTypeTooltipComponent;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class LCClient {
    private static final int VANILLA_BOSS_BAR_WIDTH = 182;
    private static final int VANILLA_BOSS_BAR_HEIGHT = 5;
    private static final int STAGGER_YELLOW = 0xFFFFEA00;

    private record PendingVanillaBossBar(LerpingBossEvent event, int x, int y) {
    }

    private static final List<PendingVanillaBossBar> PENDING_VANILLA_BARS = new ArrayList<>();

    public static void init(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(LCClient::onRegisterClientTooltipComponents);

        NeoForge.EVENT_BUS.addListener(LCClient::onClientLogout);
        NeoForge.EVENT_BUS.addListener(LCClient::onGatherTooltipComponents);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LCClient::onVanillaBossBarProgress);
        NeoForge.EVENT_BUS.addListener(LCClient::onBossOverlayPre);
        NeoForge.EVENT_BUS.addListener(LCClient::onBossOverlayPost);
        NeoForge.EVENT_BUS.addListener(StaggerPopupRenderer::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(StaggerPopupRenderer::onRenderLevelStage);
    }

    private static void onRegisterClientTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(AttackTypeTooltipData.class, ClientAttackTypeTooltipComponent::new);
    }

    private static void onGatherTooltipComponents(RenderTooltipEvent.GatherComponents event) {
        EnumSet<PhysicalAttackType> types = WeaponTypeHelper.getItemDisplayAttackTypes(event.getItemStack());
        if (types.isEmpty()) {
            return;
        }
        var elements = event.getTooltipElements();
        int insertIndex = Math.min(1, elements.size());
        elements.add(insertIndex, Either.right(new AttackTypeTooltipData(List.copyOf(types))));
    }

    private static void onBossOverlayPre(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY)) {
            PENDING_VANILLA_BARS.clear();
        }
    }

    private static void onVanillaBossBarProgress(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (!event.isCanceled()) {
            PENDING_VANILLA_BARS.add(new PendingVanillaBossBar(event.getBossEvent(), event.getX(), event.getY()));
        }
    }

    private static void onBossOverlayPost(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.BOSS_OVERLAY) || PENDING_VANILLA_BARS.isEmpty()) {
            return;
        }
        GuiGraphics guiGraphics = event.getGuiGraphics();
        for (PendingVanillaBossBar pending : PENDING_VANILLA_BARS) {
            LerpingBossEvent bar = pending.event();
            Component nameComp = bar.getName();
            String translationKey = nameComp.getContents() instanceof TranslatableContents tc ? tc.getKey() : null;
            float[] ratios = ClientCombatCache.getBossBarThresholdRatios(bar.getId(), nameComp.getString(), translationKey);
            for (float ratio : ratios) {
                if (ratio <= 0.0F || ratio >= 1.0F) {
                    continue;
                }
                int lineX = pending.x() + Math.round(VANILLA_BOSS_BAR_WIDTH * ratio);
                guiGraphics.fill(lineX, pending.y(), lineX + 1, pending.y() + VANILLA_BOSS_BAR_HEIGHT, STAGGER_YELLOW);
            }
        }
        PENDING_VANILLA_BARS.clear();
    }

    private static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientCombatCache.clear();
        StaggerPopupStore.clear();
        PENDING_VANILLA_BARS.clear();
    }
}
