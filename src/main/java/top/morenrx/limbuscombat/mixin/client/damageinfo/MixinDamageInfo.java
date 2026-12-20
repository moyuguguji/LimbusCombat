package top.morenrx.limbuscombat.mixin.client.damageinfo;

import com.mojang.blaze3d.vertex.VertexConsumer;
import first.damageinfo.client.damageInfo.DamageInfo;
import first.damageinfo.client.damageInfo.DamageInfoStyle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import top.morenrx.limbuscombat.access.ILimbusDamageInfo;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

@Mixin(value = DamageInfo.class, remap = false)
public abstract class MixinDamageInfo implements ILimbusDamageInfo {
    @Shadow
    @Final
    private DamageInfoStyle style;

    @Shadow
    @Final
    private String text;

    @Shadow
    public abstract Vec3 getRenderPos(float partialTick);

    @Shadow
    private float getRenderScale(float partialTick) {
        throw new AssertionError();
    }

    @Shadow
    private int getRenderColor(float partialTick) {
        throw new AssertionError();
    }

    @Shadow
    private float getRenderRoll(float partialTick) {
        throw new AssertionError();
    }

    @Unique
    @Nullable
    private PhysicalAttackType limbus$attackType;

    @Override
    @Nullable
    public PhysicalAttackType limbus_combat$getAttackType() {
        return this.limbus$attackType;
    }

    @Override
    public void limbus_combat$setAttackType(@Nullable PhysicalAttackType type) {
        this.limbus$attackType = type;
    }

    @Override
    public void limbus_combat$renderAttackTypeIcon(VertexConsumer consumer, Quaternionf cameraRot, Vec3 cameraPos, float partialTick) {
        if (this.limbus$attackType == null) {
            return;
        }

        float renderScale = this.getRenderScale(partialTick);
        if (renderScale <= 0.001F) {
            return;
        }

        int renderColor = this.getRenderColor(partialTick);
        int alpha = (renderColor >>> 24) & 0xFF;
        if (alpha <= 4) {
            return;
        }
        int iconColor = (alpha << 24) | 0x00FFFFFF;

        Vec3 renderPos = this.getRenderPos(partialTick);
        float renderRoll = this.getRenderRoll(partialTick);

        float charSize = this.style.size() * renderScale;
        float gap = ((float) this.style.spacing() * this.style.size() / (float) this.style.glyphPixelWidth()) * renderScale;
        float step = charSize + gap;
        float totalWidth = this.text.isEmpty() ? 0.0F : (float) (this.text.length() - 1) * step + charSize;
        float halfTotalWidth = totalWidth * 0.5F;

        float iconSize = charSize * 1.1F;
        float iconGap = charSize * 0.15F;
        float x1 = -halfTotalWidth - iconGap;
        float x0 = x1 - iconSize;
        float halfH = iconSize * 0.5F;

        Matrix4f mat = new Matrix4f()
                .rotate(cameraRot.rotateZ(renderRoll * ((float) Math.PI / 180.0F), new Quaternionf()))
                .setTranslation(
                        (float) (renderPos.x - cameraPos.x),
                        (float) (renderPos.y - cameraPos.y),
                        (float) (renderPos.z - cameraPos.z)
                );

        Vector3f v = new Vector3f();
        int overlay = OverlayTexture.NO_OVERLAY;
        int light = LightTexture.FULL_BRIGHT;

        mat.transformPosition(x0, -halfH, 0.0F, v);
        consumer.addVertex(v.x, v.y, v.z, iconColor, 0.0F, 0.0F, overlay, light, 0.0F, 0.0F, 1.0F);
        mat.transformPosition(x0, halfH, 0.0F, v);
        consumer.addVertex(v.x, v.y, v.z, iconColor, 0.0F, 1.0F, overlay, light, 0.0F, 0.0F, 1.0F);
        mat.transformPosition(x1, halfH, 0.0F, v);
        consumer.addVertex(v.x, v.y, v.z, iconColor, 1.0F, 1.0F, overlay, light, 0.0F, 0.0F, 1.0F);
        mat.transformPosition(x1, -halfH, 0.0F, v);
        consumer.addVertex(v.x, v.y, v.z, iconColor, 1.0F, 0.0F, overlay, light, 0.0F, 0.0F, 1.0F);
    }
}
