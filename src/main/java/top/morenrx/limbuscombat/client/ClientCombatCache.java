package top.morenrx.limbuscombat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.helper.StaggerHelper;
import top.morenrx.limbuscombat.init.LCConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientCombatCache {
    private static final float[] EMPTY_RATIOS = new float[0];
    private static final Map<ResourceLocation, Byte> KNOWLEDGE_MAP = new HashMap<>();
    private static final Map<UUID, float[]> BOSS_BAR_RATIOS = new ConcurrentHashMap<>();

    private static volatile boolean hasServerSnapshot = false;
    private static volatile double[] defaultResistances = new double[]{1.0D, 1.0D, 1.0D};
    private static volatile Map<ResourceLocation, double[]> entityResistances = Map.of();
    private static volatile List<LCConfig.ThresholdSpec> defaultThresholds = List.of(new LCConfig.ThresholdSpec(50.0f, true));
    private static volatile Map<ResourceLocation, List<LCConfig.ThresholdSpec>> entityThresholds = Map.of();
    private static volatile double[] staggerMultipliers = new double[]{2.0D, 2.5D, 3.0D};

    private ClientCombatCache() {
    }

    public static void updateKnowledge(Map<ResourceLocation, Byte> unlockedMap) {
        KNOWLEDGE_MAP.clear();
        KNOWLEDGE_MAP.putAll(unlockedMap);
    }

    public static boolean isUnlocked(EntityType<?> entityType, PhysicalAttackType attackType) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        byte mask = KNOWLEDGE_MAP.getOrDefault(id, (byte) 0);
        return (mask & attackType.getMask()) != 0;
    }

    public static void updateBossBarThresholds(UUID bossEventId, float[] activeRatios) {
        if (bossEventId == null) return;
        BOSS_BAR_RATIOS.put(bossEventId, activeRatios == null ? EMPTY_RATIOS : activeRatios);
    }

    public static float[] getBossBarThresholdRatios(UUID bossEventId, @Nullable String bossName, @Nullable String translationKey) {
        if (bossEventId != null) {
            float[] synced = BOSS_BAR_RATIOS.get(bossEventId);
            if (synced != null) {
                return synced;
            }
        }

        // Fallback: match a loaded LivingEntity in client level by translation key or display name
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            for (Entity entity : level.entitiesForRendering()) {
                if (entity instanceof LivingEntity living) {
                    boolean matches = (translationKey != null && translationKey.equals(living.getType().getDescriptionId()))
                            || (bossName != null && bossName.equals(living.getDisplayName().getString()));
                    if (matches) {
                        return StaggerHelper.getActiveThresholdRatios(living);
                    }
                }
            }
        }
        return EMPTY_RATIOS;
    }

    public static void updateConfigSnapshot(
            double[] defRes,
            Map<ResourceLocation, double[]> entRes,
            List<LCConfig.ThresholdSpec> defThr,
            Map<ResourceLocation, List<LCConfig.ThresholdSpec>> entThr,
            double[] staggerMults
    ) {
        defaultResistances = defRes;
        entityResistances = Map.copyOf(entRes);
        defaultThresholds = List.copyOf(defThr);
        entityThresholds = Map.copyOf(entThr);
        staggerMultipliers = staggerMults;
        hasServerSnapshot = true;
    }

    public static void clear() {
        KNOWLEDGE_MAP.clear();
        BOSS_BAR_RATIOS.clear();
        hasServerSnapshot = false;
    }

    public static double getConfiguredResistance(EntityType<?> entityType, PhysicalAttackType type) {
        if (!hasServerSnapshot) {
            return LCConfig.INSTANCE.getDefaultResistance(entityType, type);
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        double[] arr = entityResistances.get(id);
        if (arr != null) {
            return arr[type.ordinal()];
        }
        return defaultResistances[type.ordinal()];
    }

    public static List<LCConfig.ThresholdSpec> getConfiguredThresholds(EntityType<?> entityType) {
        if (!hasServerSnapshot) {
            return LCConfig.INSTANCE.getThresholdsFor(entityType);
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        List<LCConfig.ThresholdSpec> override = entityThresholds.get(id);
        return override != null ? override : defaultThresholds;
    }

    public static double getStaggerMultiplier(int amplifier) {
        if (!hasServerSnapshot) {
            return LCConfig.INSTANCE.getStaggerMultiplier(amplifier);
        }
        if (amplifier <= 0) return staggerMultipliers[0];
        if (amplifier == 1) return staggerMultipliers[1];
        return staggerMultipliers[2];
    }
}
