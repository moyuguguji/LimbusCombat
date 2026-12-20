package top.morenrx.limbuscombat.mixin.common.damageinfo;

import first.damageinfo.common.Event;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.compat.damageinfo.DamageHitTypeContext;

@Mixin(value = Event.class, remap = false)
public class MixinDamageInfoCommonEvent {
    @Unique
    private static final ThreadLocal<LivingDamageEvent.Post> LIMBUS_CURRENT_EVENT = new ThreadLocal<>();

    @Inject(method = "onLivingDamagePost", at = @At("HEAD"))
    private static void limbus_combat$captureDamageEvent(LivingDamageEvent.Post event, CallbackInfo ci) {
        LIMBUS_CURRENT_EVENT.set(event);
    }

    @ModifyArg(
            method = "onLivingDamagePost",
            at = @At(
                    value = "INVOKE",
                    target = "Lfirst/damageinfo/common/attachment/DamageInfoData$PendingEntry;<init>(Ljava/lang/String;FLnet/minecraft/world/phys/Vec3;)V"
            ),
            index = 0
    )
    private static String limbus_combat$encodeAttackType(String damageType) {
        LivingDamageEvent.Post event = LIMBUS_CURRENT_EVENT.get();
        if (event == null) {
            return damageType;
        }
        PhysicalAttackType type = DamageHitTypeContext.resolveForPost(event.getEntity(), event.getSource());
        return DamageHitTypeContext.encodeDamageType(damageType, type);
    }

    @Inject(method = "onLivingDamagePost", at = @At("RETURN"))
    private static void limbus_combat$releaseDamageEvent(LivingDamageEvent.Post event, CallbackInfo ci) {
        LIMBUS_CURRENT_EVENT.remove();
    }
}
