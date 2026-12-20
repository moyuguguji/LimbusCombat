package top.morenrx.limbuscombat.helper;

import net.minecraft.world.entity.LivingEntity;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.client.ClientCombatCache;
import top.morenrx.limbuscombat.init.LCConfig;

import java.util.Set;

public final class ResistanceHelper {
    private ResistanceHelper() {
    }

    public static double getEffectiveResistance(LivingEntity entity, PhysicalAttackType type) {
        double raw;
        if (entity.level().isClientSide() && entity.level().getEntity(entity.getId()) != entity) {
            raw = ClientCombatCache.getConfiguredResistance(entity.getType(), type);
        } else {
            raw = entity.getAttributeValue(type.getResistanceAttribute());
        }

        int staggerAmp = StaggerHelper.getStaggerAmplifier(entity);
        if (staggerAmp >= 0) {
            double staggerRes = entity.level().isClientSide()
                    ? ClientCombatCache.getStaggerMultiplier(staggerAmp)
                    : LCConfig.INSTANCE.getStaggerMultiplier(staggerAmp);
            return Math.max(raw, staggerRes);
        }
        return raw;
    }

    public static PhysicalAttackType selectBestType(LivingEntity target, Set<PhysicalAttackType> weaponTypes) {
        PhysicalAttackType best = null;
        double bestRes = Double.NEGATIVE_INFINITY;
        for (PhysicalAttackType type : PhysicalAttackType.values()) {
            if (!weaponTypes.contains(type)) {
                continue;
            }
            double res = getEffectiveResistance(target, type);
            if (best == null || res > bestRes) {
                best = type;
                bestRes = res;
            }
        }
        return best;
    }

    /**
     * Limbus Company Wiki Damage Calculation formula for Physical Resistance bonus:
     * <ul>
     *     <li>resistance > 1.0: multiplier = 1.0 + (resistance - 1.0) = resistance</li>
     *     <li>0.0 < resistance <= 1.0: multiplier = 1.0 + (resistance - 1.0) * 0.5</li>
     *     <li>resistance <= 0.0: multiplier = 0.5</li>
     * </ul>
     */
    public static double toWikiDamageMultiplier(double resistance) {
        if (resistance > 1.0D) {
            return resistance;
        }
        if (resistance > 0.0D) {
            return 1.0D + (resistance - 1.0D) * 0.5D;
        }
        return 0.5D;
    }
}
