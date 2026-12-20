package top.morenrx.limbuscombat.mixin.client.damageinfo;

import first.damageinfo.client.damageInfo.DamageInfo;
import first.damageinfo.common.attachment.DamageInfoData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.morenrx.limbuscombat.access.ILimbusDamageInfo;
import top.morenrx.limbuscombat.compat.damageinfo.DamageHitTypeContext;

import java.util.Random;

@Mixin(value = DamageInfoData.PendingEntry.class, remap = false)
public class MixinDamageInfoPendingEntry {
    @Shadow
    @Final
    private String damageType;

    @ModifyArg(
            method = "toDamageInfo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/resources/ResourceLocation;parse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"
            ),
            index = 0
    )
    private String limbus_combat$stripAttackTypeSuffix(String rawDamageType) {
        return DamageHitTypeContext.stripAttackTypeSuffix(rawDamageType);
    }

    @Inject(method = "toDamageInfo", at = @At("RETURN"))
    private void limbus_combat$attachAttackType(Random random, CallbackInfoReturnable<DamageInfo> cir) {
        DamageInfo info = cir.getReturnValue();
        if (info instanceof ILimbusDamageInfo acc) {
            acc.limbus_combat$setAttackType(DamageHitTypeContext.extractAttackType(this.damageType));
        }
    }
}
