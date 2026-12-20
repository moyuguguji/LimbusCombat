package top.morenrx.limbuscombat.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import top.morenrx.limbuscombat.helper.StaggerHelper;
import top.morenrx.limbuscombat.init.LCAttachments;
import top.morenrx.limbuscombat.init.LCMobEffects;

public class StaggerMobEffect extends MobEffect {
    public StaggerMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide()) {
            var data = entity.getData(LCAttachments.ENTITY_STAGGER_DATA);
            StaggerHelper.freezeEntity(entity, data);
            MobEffectInstance inst = entity.getEffect(LCMobEffects.STAGGER);
            if (inst != null) {
                int duration = inst.isInfiniteDuration() ? Integer.MAX_VALUE / 2 : inst.getDuration();
                if (!data.isStaggered() || duration > data.getStaggerRemainingTicks() || amplifier > data.getStaggerAmplifier()) {
                    data.setStaggerState(Math.max(duration, data.getStaggerRemainingTicks()), Math.max(amplifier, data.getStaggerAmplifier()));
                    StaggerHelper.syncStaggerData(entity, data);
                }
            }
        }
    }
}
