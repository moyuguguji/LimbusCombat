package top.morenrx.limbuscombat.mixin.client.damageinfo;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import first.damageinfo.client.ClientEvent;
import first.damageinfo.client.damageInfo.DamageInfo;
import first.damageinfo.common.attachment.DamageInfoData;
import first.damageinfo.register.DamageInfoAttachmentRegister;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.access.ILimbusDamageInfo;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

import java.util.List;

@Mixin(value = ClientEvent.class, remap = false)
public class MixinDamageInfoClientEvent {
    @Inject(method = "onRenderLevelStage", at = @At("TAIL"))
    private static void limbus_combat$renderAttackTypeIcons(RenderLevelStageEvent event, CallbackInfo ci) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }

        DamageInfoData data = level.getData(DamageInfoAttachmentRegister.DamageInfoData);
        if (data.getActiveInfos().isEmpty()) {
            return;
        }

        Vec3 camPos = event.getCamera().getPosition();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Quaternionf camRot = mc.getEntityRenderDispatcher()
                .cameraOrientation()
                .mul(Axis.XN.rotationDegrees(180.0F), new Quaternionf());
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        // Batch per attack type AFTER DamageInfo finishes its own VertexConsumer loop to avoid BufferSource invalidation.
        for (PhysicalAttackType type : PhysicalAttackType.values()) {
            VertexConsumer iconConsumer = null;
            for (List<DamageInfo> list : data.getActiveInfos().values()) {
                for (DamageInfo info : list) {
                    if (info instanceof ILimbusDamageInfo acc && acc.limbus_combat$getAttackType() == type) {
                        if (iconConsumer == null) {
                            iconConsumer = bufferSource.getBuffer(RenderType.entityTranslucentCull(type.getIconTexture()));
                        }
                        acc.limbus_combat$renderAttackTypeIcon(iconConsumer, camRot, camPos, partialTick);
                    }
                }
            }
        }
    }
}
