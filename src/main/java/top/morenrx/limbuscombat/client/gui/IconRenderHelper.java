package top.morenrx.limbuscombat.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

public final class IconRenderHelper {
    public static final int ICON_TEXTURE_SIZE = 64;

    private IconRenderHelper() {
    }

    public static void drawAttackTypeIcon(GuiGraphics guiGraphics, PhysicalAttackType type, float x, float y, float displaySize) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        float scale = displaySize / (float) ICON_TEXTURE_SIZE;
        var pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(scale, scale, 1.0F);
        guiGraphics.blit(type.getIconTexture(), 0, 0, 0, 0, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE);
        pose.popPose();
    }
}
