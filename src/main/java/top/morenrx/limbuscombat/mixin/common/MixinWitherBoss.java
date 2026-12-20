package top.morenrx.limbuscombat.mixin.common;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.morenrx.limbuscombat.init.LCMobEffects;

@Mixin(WitherBoss.class)
public abstract class MixinWitherBoss extends Monster {
    protected MixinWitherBoss(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void limbus_combat$allowStaggerEffect(MobEffectInstance effectInstance, @Nullable Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (effectInstance != null && effectInstance.is(LCMobEffects.STAGGER)) {
            cir.setReturnValue(super.addEffect(effectInstance, entity));
        }
    }
}
