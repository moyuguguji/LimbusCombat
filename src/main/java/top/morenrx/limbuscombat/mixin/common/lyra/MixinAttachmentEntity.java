package top.morenrx.limbuscombat.mixin.common.lyra;

import first.lyra.common.attachmentEntity.AttachmentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.access.ILimbusAttachmentEntity;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

import java.util.EnumSet;
import java.util.Set;

@Mixin(value = AttachmentEntity.class, remap = false)
public class MixinAttachmentEntity implements ILimbusAttachmentEntity {
    @Unique
    private final EnumSet<PhysicalAttackType> limbus_combat$attackTypes = EnumSet.noneOf(PhysicalAttackType.class);

    @Override
    public EnumSet<PhysicalAttackType> limbus_combat$getAttackTypes() {
        return limbus_combat$attackTypes;
    }

    @Override
    public void limbus_combat$setAttackTypes(Set<PhysicalAttackType> types) {
        limbus_combat$attackTypes.clear();
        if (types != null && !types.isEmpty()) {
            limbus_combat$attackTypes.addAll(types);
        }
    }

    @Inject(method = "copyAttributes", at = @At("TAIL"))
    private void limbus_combat$copyAttackTypes(AttachmentEntity source, CallbackInfo ci) {
        if (source instanceof ILimbusAttachmentEntity acc && !acc.limbus_combat$getAttackTypes().isEmpty()) {
            this.limbus_combat$setAttackTypes(acc.limbus_combat$getAttackTypes());
        }
    }
}
