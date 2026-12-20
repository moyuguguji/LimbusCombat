package top.morenrx.limbuscombat.mixin.client.catalyst;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.client.ClientCombatCache;

@Mixin(targets = "first.catalyst.client.AstrageldonBossBar", remap = false)
public class MixinAstrageldonBossBar {
    @Unique
    private static final int LIMBUS_STAGGER_YELLOW = 0xFFFFEA00;
    @Unique
    private static final int CATALYST_FRAME_HALF_WIDTH = 113;
    @Unique
    private static final int CATALYST_FRAME_Y_OFFSET = -8;
    @Unique
    private static final int CATALYST_BAR_X_OFFSET = 26;
    @Unique
    private static final int CATALYST_BAR_Y_OFFSET = 14;
    @Unique
    private static final int CATALYST_BAR_WIDTH = 198;
    @Unique
    private static final int CATALYST_BAR_HEIGHT = 8;

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableBlend()V",
                    shift = At.Shift.AFTER
            )
    )
    private static void limbus_combat$renderStaggerThresholds(
            CustomizeGuiOverlayEvent.BossEventProgress event,
            CallbackInfo ci
    ) {
        LerpingBossEvent bar = event.getBossEvent();
        Component nameComp = bar.getName();
        String translationKey = nameComp.getContents() instanceof TranslatableContents tc ? tc.getKey() : null;
        float[] ratios = ClientCombatCache.getBossBarThresholdRatios(bar.getId(), nameComp.getString(), translationKey);
        if (ratios.length == 0) {
            return;
        }

        GuiGraphics guiGraphics = event.getGuiGraphics();
        int frameX = guiGraphics.guiWidth() / 2 - CATALYST_FRAME_HALF_WIDTH;
        int frameY = event.getY() + CATALYST_FRAME_Y_OFFSET;
        int barX = frameX + CATALYST_BAR_X_OFFSET;
        int barY = frameY + CATALYST_BAR_Y_OFFSET;

        for (float ratio : ratios) {
            if (ratio <= 0.0F || ratio >= 1.0F) {
                continue;
            }
            int lineX = Mth.clamp(barX + Math.round(CATALYST_BAR_WIDTH * ratio), barX, barX + CATALYST_BAR_WIDTH - 1);
            guiGraphics.fill(lineX, barY, lineX + 1, barY + CATALYST_BAR_HEIGHT, LIMBUS_STAGGER_YELLOW);
        }
    }
}
