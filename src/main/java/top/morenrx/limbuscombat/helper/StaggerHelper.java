package top.morenrx.limbuscombat.helper;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import top.morenrx.limbuscombat.client.ClientCombatCache;
import top.morenrx.limbuscombat.data.EntityStaggerData;
import top.morenrx.limbuscombat.init.LCAttachments;
import top.morenrx.limbuscombat.init.LCConfig;
import top.morenrx.limbuscombat.init.LCMobEffects;
import top.morenrx.limbuscombat.init.LCTags;
import top.morenrx.limbuscombat.network.S2CSpawnStaggerPopupPacket;
import top.morenrx.limbuscombat.network.S2CSyncEntityStaggerPacket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class StaggerHelper {
    private static final float[] EMPTY_RATIOS = new float[0];

    private StaggerHelper() {
    }

    public static boolean canStagger(LivingEntity entity) {
        if (entity == null || entity instanceof ArmorStand) {
            return false;
        }
        if (entity.getType().is(LCTags.EntityTypes.STAGGER_IMMUNE)) {
            return false;
        }
        if (entity instanceof Player && !LCConfig.INSTANCE.enablePlayerStagger.get()) {
            return false;
        }
        return true;
    }

    /**
     * Returns the current active stagger amplifier (0 = Stagger, 1 = Stagger+, 2+ = Stagger++),
     * or -1 if the entity is not currently staggered.
     */
    public static int getStaggerAmplifier(LivingEntity entity) {
        int amp = -1;
        EntityStaggerData data = entity.getData(LCAttachments.ENTITY_STAGGER_DATA);
        if (data.isStaggered()) {
            amp = data.getStaggerAmplifier();
        }
        MobEffectInstance effect = entity.getEffect(LCMobEffects.STAGGER);
        if (effect != null) {
            amp = Math.max(amp, effect.getAmplifier());
        }
        return amp;
    }

    public static boolean isStaggered(LivingEntity entity) {
        return getStaggerAmplifier(entity) >= 0;
    }

    public static void applyStagger(LivingEntity target, int durationTicks, int amplifier) {
        EntityStaggerData data = target.getData(LCAttachments.ENTITY_STAGGER_DATA);
        data.setStaggerState(durationTicks, amplifier);

        target.addEffect(new MobEffectInstance(
                LCMobEffects.STAGGER,
                durationTicks,
                amplifier,
                false,
                true,
                true
        ));

        freezeEntity(target, data);

        if (!target.level().isClientSide()) {
            syncStaggerData(target, data);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                    target,
                    new S2CSpawnStaggerPopupPacket(
                            target.getId(),
                            amplifier,
                            target.getX(),
                            target.getY() + target.getBbHeight() * 0.5D,
                            target.getZ()
                    )
            );
        }
    }

    public static void freezeEntity(LivingEntity target, EntityStaggerData data) {
        if (target instanceof Mob mob) {
            if (!mob.isNoAi()) {
                data.setWasAiDisabledByStagger(true);
                mob.setNoAi(true);
            }
            mob.getNavigation().stop();
            mob.stopUsingItem();
            mob.setDeltaMovement(Vec3.ZERO);
            if (mob instanceof WitherBoss wither) {
                wither.setAlternativeTarget(0, 0);
                wither.setAlternativeTarget(1, 0);
                wither.setAlternativeTarget(2, 0);
            }
        }
    }

    public static void unfreezeIfNeeded(LivingEntity target, EntityStaggerData data) {
        if (target instanceof Mob mob && data.wasAiDisabledByStagger()) {
            mob.setNoAi(false);
            data.setWasAiDisabledByStagger(false);
        }
    }

    public static void syncStaggerData(LivingEntity target, EntityStaggerData data) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                target,
                new S2CSyncEntityStaggerPacket(
                        target.getId(),
                        data.getBrokenThresholdMask(),
                        data.getStaggerRemainingTicks(),
                        data.getStaggerAmplifier()
                )
        );
    }

    /**
     * Resolves all configured stagger thresholds for this entity in strictly descending HP order.
     */
    public static List<Float> resolveAllThresholds(LivingEntity entity) {
        if (!canStagger(entity)) {
            return List.of();
        }
        float maxHealth = entity.getMaxHealth();
        if (maxHealth <= 0.0f) {
            return List.of();
        }

        List<LCConfig.ThresholdSpec> specs = entity.level().isClientSide()
                ? ClientCombatCache.getConfiguredThresholds(entity.getType())
                : LCConfig.INSTANCE.getThresholdsFor(entity.getType());

        if (specs.isEmpty()) {
            return List.of();
        }

        List<Float> rawValues = new ArrayList<>(specs.size());
        for (LCConfig.ThresholdSpec spec : specs) {
            float hp = spec.resolve(maxHealth);
            if (hp > 0.001f && hp < maxHealth - 0.001f) {
                rawValues.add(hp);
            }
        }
        if (rawValues.isEmpty()) {
            return List.of();
        }

        rawValues.sort(Comparator.reverseOrder());
        List<Float> deduped = new ArrayList<>(rawValues.size());
        for (float val : rawValues) {
            if (deduped.isEmpty() || Math.abs(deduped.get(deduped.size() - 1) - val) > 0.001f) {
                deduped.add(val);
            }
        }
        return deduped;
    }

    public static List<Float> getActiveThresholds(LivingEntity entity) {
        List<Float> all = resolveAllThresholds(entity);
        if (all.isEmpty()) {
            return List.of();
        }
        EntityStaggerData data = entity.getData(LCAttachments.ENTITY_STAGGER_DATA);
        List<Float> active = new ArrayList<>(all.size());
        for (int i = 0; i < all.size(); i++) {
            if (!data.isBroken(i)) {
                active.add(all.get(i));
            }
        }
        return active;
    }

    public static float[] getActiveThresholdRatios(LivingEntity entity) {
        float maxHealth = entity.getMaxHealth();
        if (maxHealth <= 0.0f) {
            return EMPTY_RATIOS;
        }
        List<Float> active = getActiveThresholds(entity);
        if (active.isEmpty()) {
            return EMPTY_RATIOS;
        }
        float[] ratios = new float[active.size()];
        for (int i = 0; i < active.size(); i++) {
            ratios[i] = active.get(i) / maxHealth;
        }
        return ratios;
    }
}
