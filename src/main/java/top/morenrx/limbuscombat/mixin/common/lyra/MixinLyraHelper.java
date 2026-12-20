package top.morenrx.limbuscombat.mixin.common.lyra;

import first.lyra.api.LyraHelper;
import first.lyra.common.attachmentEntity.AttachmentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.access.ILimbusAttachmentEntity;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.compat.lyra.LyraSummonContext;

import java.util.EnumSet;

@Mixin(value = LyraHelper.class, remap = false)
public class MixinLyraHelper {
    @Inject(method = "add", at = @At("HEAD"))
    private void limbus_combat$propagateSummonTypes(AttachmentEntity entity, CallbackInfo ci) {
        EnumSet<PhysicalAttackType> active = LyraSummonContext.ACTIVE_SUMMON_TYPES.get();
        if (active != null && !active.isEmpty()
                && entity instanceof ILimbusAttachmentEntity acc
                && acc.limbus_combat$getAttackTypes().isEmpty()) {
            acc.limbus_combat$setAttackTypes(active);
        }
    }
}
