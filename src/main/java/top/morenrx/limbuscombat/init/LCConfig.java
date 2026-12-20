package top.morenrx.limbuscombat.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import top.morenrx.limbuscombat.api.PhysicalAttackType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LCConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final LCConfig INSTANCE = new LCConfig();
    public final ModConfigSpec SPEC;

    public final ModConfigSpec.DoubleValue defaultSlashResistance;
    public final ModConfigSpec.DoubleValue defaultPierceResistance;
    public final ModConfigSpec.DoubleValue defaultBluntResistance;
    public final ModConfigSpec.ConfigValue<List<? extends String>> entityResistances;

    public final ModConfigSpec.DoubleValue staggerDurationSeconds;
    public final ModConfigSpec.DoubleValue staggerMultiplier1;
    public final ModConfigSpec.DoubleValue staggerMultiplier2;
    public final ModConfigSpec.DoubleValue staggerMultiplier3;
    public final ModConfigSpec.BooleanValue enablePlayerStagger;
    public final ModConfigSpec.ConfigValue<List<? extends String>> defaultStaggerThresholds;
    public final ModConfigSpec.ConfigValue<List<? extends String>> entityStaggerThresholds;

    public final ModConfigSpec.BooleanValue unlockAllWeaponTags;

    private volatile Map<ResourceLocation, double[]> parsedEntityResistances = Map.of();
    private volatile List<ThresholdSpec> parsedDefaultThresholds = List.of(new ThresholdSpec(50.0f, true));
    private volatile Map<ResourceLocation, List<ThresholdSpec>> parsedEntityThresholds = Map.of();

    public record ThresholdSpec(float value, boolean isPercentage) {
        public float resolve(float maxHealth) {
            return isPercentage ? maxHealth * (value / 100.0f) : value;
        }

        public String serialize() {
            return isPercentage ? value + "%" : Float.toString(value);
        }
    }

    public LCConfig() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("物理抗性配置 / Physical Resistance Settings")
                .translation("limbus_combat.configuration.resistances")
                .push("resistances");
        defaultSlashResistance = builder
                .comment("所有生物默认斩击抗性 / Default Slash resistance for all living entities")
                .translation("limbus_combat.configuration.defaultSlashResistance")
                .defineInRange("defaultSlashResistance", 1.0D, -10.0D, 100.0D);
        defaultPierceResistance = builder
                .comment("所有生物默认突刺抗性 / Default Pierce resistance for all living entities")
                .translation("limbus_combat.configuration.defaultPierceResistance")
                .defineInRange("defaultPierceResistance", 1.0D, -10.0D, 100.0D);
        defaultBluntResistance = builder
                .comment("所有生物默认打击抗性 / Default Blunt resistance for all living entities")
                .translation("limbus_combat.configuration.defaultBluntResistance")
                .defineInRange("defaultBluntResistance", 1.0D, -10.0D, 100.0D);
        entityResistances = builder
                .comment("按生物ID覆写默认物理抗性，格式: \"namespace:entity_id=斩击,突刺,打击\"，例如 \"minecraft:skeleton=1.0,0.5,1.5\"")
                .translation("limbus_combat.configuration.entityResistances")
                .defineListAllowEmpty("entityResistances", List::of, () -> "", LCConfig::isValidString);
        builder.pop();

        builder.comment("混乱状态与阈值配置 / Stagger State & Threshold Settings")
                .translation("limbus_combat.configuration.stagger")
                .push("stagger");
        staggerDurationSeconds = builder
                .comment("触发混乱状态时 NoAI 控制的持续时间（秒） / Stagger NoAI duration in seconds")
                .translation("limbus_combat.configuration.staggerDurationSeconds")
                .defineInRange("staggerDurationSeconds", 5.0D, 0.05D, 3600.0D);
        staggerMultiplier1 = builder
                .comment("混乱 (I) 状态下的物理抗性覆写值 / Physical resistance override during Stagger (I)")
                .translation("limbus_combat.configuration.staggerMultiplier1")
                .defineInRange("staggerMultiplier1", 2.0D, 0.0D, 100.0D);
        staggerMultiplier2 = builder
                .comment("混乱+ (II) 状态下的物理抗性覆写值 / Physical resistance override during Stagger+ (II)")
                .translation("limbus_combat.configuration.staggerMultiplier2")
                .defineInRange("staggerMultiplier2", 2.5D, 0.0D, 100.0D);
        staggerMultiplier3 = builder
                .comment("混乱++ (III+) 状态下的物理抗性覆写值 / Physical resistance override during Stagger++ (III+)")
                .translation("limbus_combat.configuration.staggerMultiplier3")
                .defineInRange("staggerMultiplier3", 3.0D, 0.0D, 100.0D);
        enablePlayerStagger = builder
                .comment("是否允许玩家陷入混乱（仅影响效果/抗性/NoAI逻辑，默认关闭） / Whether players can be staggered")
                .translation("limbus_combat.configuration.enablePlayerStagger")
                .define("enablePlayerStagger", false);
        defaultStaggerThresholds = builder
                .comment("全局默认混乱阈值列表，支持百分比(如 \"50%\")或固定血量(如 \"10\") / Default stagger thresholds (percentage or fixed HP)")
                .translation("limbus_combat.configuration.defaultStaggerThresholds")
                .defineListAllowEmpty("defaultStaggerThresholds", () -> List.of("50%"), () -> "", LCConfig::isValidString);
        entityStaggerThresholds = builder
                .comment("按生物ID覆写多条混乱阈值，格式: \"namespace:entity_id=阈值1,阈值2,...\"，留空右侧如 \"minecraft:slime=\" 可禁用混乱条")
                .translation("limbus_combat.configuration.entityStaggerThresholds")
                .defineListAllowEmpty("entityStaggerThresholds", List::of, () -> "", LCConfig::isValidString);
        builder.pop();

        builder.comment("图鉴与抗性揭示配置 / Resistance Knowledge Unlock Settings")
                .translation("limbus_combat.configuration.knowledge")
                .push("knowledge");
        unlockAllWeaponTags = builder
                .comment("多类型武器命中时是否同时揭示其所有攻击类型的抗性（false则仅揭示实际结算的主类型）")
                .translation("limbus_combat.configuration.unlockAllWeaponTags")
                .define("unlockAllWeaponTags", true);
        builder.pop();

        SPEC = builder.build();
    }

    private static boolean isValidString(Object obj) {
        return obj instanceof String;
    }

    public static void init(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, INSTANCE.SPEC);
        modEventBus.addListener(LCConfig::onConfigLoad);
        modEventBus.addListener(LCConfig::onConfigReload);
    }

    private static void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == INSTANCE.SPEC) {
            INSTANCE.rebuildCache();
        }
    }

    private static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == INSTANCE.SPEC) {
            INSTANCE.rebuildCache();
        }
    }

    public void rebuildCache() {
        Map<ResourceLocation, double[]> resMap = new HashMap<>();
        for (String entry : entityResistances.get()) {
            if (StringUtils.isBlank(entry)) continue;
            int eq = entry.indexOf('=');
            if (eq <= 0) {
                LOGGER.warn("Invalid entityResistances entry '{}', expected 'id=slash,pierce,blunt'", entry);
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(entry.substring(0, eq).trim());
            if (id == null) {
                LOGGER.warn("Invalid entity id in entityResistances: '{}'", entry);
                continue;
            }
            String[] parts = entry.substring(eq + 1).split(",");
            if (parts.length != 3) {
                LOGGER.warn("Invalid resistance triplet in entityResistances: '{}'", entry);
                continue;
            }
            try {
                double s = Double.parseDouble(parts[0].trim());
                double p = Double.parseDouble(parts[1].trim());
                double b = Double.parseDouble(parts[2].trim());
                resMap.put(id, new double[]{s, p, b});
            } catch (NumberFormatException e) {
                LOGGER.warn("Failed parsing numbers in entityResistances: '{}'", entry);
            }
        }
        this.parsedEntityResistances = Map.copyOf(resMap);

        List<ThresholdSpec> defThresholds = parseThresholdList(defaultStaggerThresholds.get());
        this.parsedDefaultThresholds = List.copyOf(defThresholds);

        Map<ResourceLocation, List<ThresholdSpec>> thrMap = new HashMap<>();
        for (String entry : entityStaggerThresholds.get()) {
            if (StringUtils.isBlank(entry)) continue;
            int eq = entry.indexOf('=');
            if (eq <= 0) {
                LOGGER.warn("Invalid entityStaggerThresholds entry '{}', expected 'id=t1,t2,...'", entry);
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(entry.substring(0, eq).trim());
            if (id == null) {
                LOGGER.warn("Invalid entity id in entityStaggerThresholds: '{}'", entry);
                continue;
            }
            String right = entry.substring(eq + 1).trim();
            if (right.isEmpty()) {
                thrMap.put(id, List.of());
            } else {
                thrMap.put(id, List.copyOf(parseThresholdList(List.of(right.split(",")))));
            }
        }
        this.parsedEntityThresholds = Map.copyOf(thrMap);
    }

    public static List<ThresholdSpec> parseThresholdList(List<? extends String> rawList) {
        List<ThresholdSpec> list = new ArrayList<>();
        for (String raw : rawList) {
            ThresholdSpec spec = parseThresholdSpec(raw);
            if (spec != null) {
                list.add(spec);
            }
        }
        return list;
    }

    public static ThresholdSpec parseThresholdSpec(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        boolean pct = s.endsWith("%");
        if (pct) {
            s = s.substring(0, s.length() - 1).trim();
        }
        try {
            float val = Float.parseFloat(s);
            if (val <= 0.0f) return null;
            if (pct && val >= 100.0f) return null;
            return new ThresholdSpec(val, pct);
        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid stagger threshold spec: '{}'", raw);
            return null;
        }
    }

    public double getDefaultResistance(EntityType<?> entityType, PhysicalAttackType attackType) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        double[] arr = parsedEntityResistances.get(id);
        if (arr != null) {
            return arr[attackType.ordinal()];
        }
        return switch (attackType) {
            case SLASH -> defaultSlashResistance.get();
            case PIERCE -> defaultPierceResistance.get();
            case BLUNT -> defaultBluntResistance.get();
        };
    }

    public List<ThresholdSpec> getThresholdsFor(EntityType<?> entityType) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        List<ThresholdSpec> override = parsedEntityThresholds.get(id);
        return override != null ? override : parsedDefaultThresholds;
    }

    public Map<ResourceLocation, double[]> getParsedEntityResistances() {
        return parsedEntityResistances;
    }

    public List<ThresholdSpec> getParsedDefaultThresholds() {
        return parsedDefaultThresholds;
    }

    public Map<ResourceLocation, List<ThresholdSpec>> getParsedEntityThresholds() {
        return parsedEntityThresholds;
    }

    public int getStaggerDurationTicks() {
        return Math.max(1, (int) Math.round(staggerDurationSeconds.get() * 20.0D));
    }

    public double getStaggerMultiplier(int amplifier) {
        if (amplifier <= 0) return staggerMultiplier1.get();
        if (amplifier == 1) return staggerMultiplier2.get();
        return staggerMultiplier3.get();
    }
}
