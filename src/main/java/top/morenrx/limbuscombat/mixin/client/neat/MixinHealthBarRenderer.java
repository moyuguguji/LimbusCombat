package top.morenrx.limbuscombat.mixin.client.neat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.helper.StaggerHelper;
import vazkii.neat.HealthBarRenderer;
import vazkii.neat.NeatConfig;
import vazkii.neat.NeatRenderType;

import java.util.List;

@Mixin(value = HealthBarRenderer.class, remap = false)
public class MixinHealthBarRenderer {
    @Inject(
            method = "hookRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lvazkii/neat/NeatConfig$ConfigAccess;textColor()Ljava/lang/String;"
            )
    )
    private static void limbus_combat$renderStaggerMarkers(
            Entity entity,
            PoseStack poseStack,
            MultiBufferSource buffers,
            Camera camera,
            EntityRenderer<? super Entity> entityRenderer,
            float partialTicks,
            double x,
            double y,
            double z,
            CallbackInfo ci
    ) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        List<Float> activeThresholds = StaggerHelper.getActiveThresholds(living);
        if (activeThresholds.isEmpty()) {
            return;
        }

        float maxHealth = Math.max(living.getHealth(), living.getMaxHealth());
        if (maxHealth <= 0.0F) {
            return;
        }

        final Minecraft mc = Minecraft.getInstance();
        final int barHeight = NeatConfig.instance.barHeight();
        final String name = living.hasCustomName()
                ? ChatFormatting.ITALIC + living.getCustomName().getString()
                : living.getDisplayName().getString();
        final float nameLen = mc.font.width(name) * 0.5F;
        final float halfSize = Math.max(NeatConfig.instance.plateSize(), nameLen / 2.0F + 10.0F);
        final int light = 0xF000F0;

        VertexConsumer builder = buffers.getBuffer(NeatRenderType.BAR_TEXTURE_TYPE);
        final float halfWidth = 0.35F;
        for (float threshold : activeThresholds) {
            if (threshold <= 0.0F || threshold >= maxHealth) {
                continue;
            }
            float lineX = -halfSize + 2.0F * halfSize * (threshold / maxHealth);
            builder.addVertex(poseStack.last().pose(), lineX - halfWidth, -0.2F, 0.0005F)
                    .setColor(255, 234, 0, 240).setUv(0.0F, 0.75F).setLight(light);
            builder.addVertex(poseStack.last().pose(), lineX - halfWidth, barHeight + 0.2F, 0.0005F)
                    .setColor(255, 234, 0, 240).setUv(0.0F, 1.0F).setLight(light);
            builder.addVertex(poseStack.last().pose(), lineX + halfWidth, barHeight + 0.2F, 0.0005F)
                    .setColor(255, 234, 0, 240).setUv(1.0F, 1.0F).setLight(light);
            builder.addVertex(poseStack.last().pose(), lineX + halfWidth, -0.2F, 0.0005F)
                    .setColor(255, 234, 0, 240).setUv(1.0F, 0.75F).setLight(light);
        }
    }
}
