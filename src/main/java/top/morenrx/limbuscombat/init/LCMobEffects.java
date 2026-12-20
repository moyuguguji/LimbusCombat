package top.morenrx.limbuscombat.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.effect.StaggerMobEffect;

public class LCMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, LimbusCombat.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> STAGGER = MOB_EFFECTS.register("stagger",
            () -> new StaggerMobEffect(MobEffectCategory.HARMFUL, 0xFFD700));

    public static final DeferredHolder<MobEffect, MobEffect> SLASH_DAMAGE_UP = MOB_EFFECTS.register("slash_damage_up",
            () -> new SimpleEffect(MobEffectCategory.BENEFICIAL, 0xE5534B)
                    .addAttributeModifier(
                            LCAttributes.SLASH_DAMAGE_MULTIPLIER,
                            LimbusCombat.id("effect.slash_damage_up"),
                            0.1D,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> PIERCE_DAMAGE_UP = MOB_EFFECTS.register("pierce_damage_up",
            () -> new SimpleEffect(MobEffectCategory.BENEFICIAL, 0x4BA3E5)
                    .addAttributeModifier(
                            LCAttributes.PIERCE_DAMAGE_MULTIPLIER,
                            LimbusCombat.id("effect.pierce_damage_up"),
                            0.1D,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> BLUNT_DAMAGE_UP = MOB_EFFECTS.register("blunt_damage_up",
            () -> new SimpleEffect(MobEffectCategory.BENEFICIAL, 0xE5A34B)
                    .addAttributeModifier(
                            LCAttributes.BLUNT_DAMAGE_MULTIPLIER,
                            LimbusCombat.id("effect.blunt_damage_up"),
                            0.1D,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> SLASH_POWER_UP = MOB_EFFECTS.register("slash_power_up",
            () -> new SimpleEffect(MobEffectCategory.BENEFICIAL, 0xFF7066)
                    .addAttributeModifier(
                            LCAttributes.SLASH_DAMAGE_BONUS,
                            LimbusCombat.id("effect.slash_power_up"),
                            1.0D,
                            AttributeModifier.Operation.ADD_VALUE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> PIERCE_POWER_UP = MOB_EFFECTS.register("pierce_power_up",
            () -> new SimpleEffect(MobEffectCategory.BENEFICIAL, 0x66B8FF)
                    .addAttributeModifier(
                            LCAttributes.PIERCE_DAMAGE_BONUS,
                            LimbusCombat.id("effect.pierce_power_up"),
                            1.0D,
                            AttributeModifier.Operation.ADD_VALUE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> BLUNT_POWER_UP = MOB_EFFECTS.register("blunt_power_up",
            () -> new SimpleEffect(MobEffectCategory.BENEFICIAL, 0xFFB866)
                    .addAttributeModifier(
                            LCAttributes.BLUNT_DAMAGE_BONUS,
                            LimbusCombat.id("effect.blunt_power_up"),
                            1.0D,
                            AttributeModifier.Operation.ADD_VALUE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> SLASH_FRAGILITY = MOB_EFFECTS.register("slash_fragility",
            () -> new SimpleEffect(MobEffectCategory.HARMFUL, 0x992E28)
                    .addAttributeModifier(
                            LCAttributes.SLASH_RESISTANCE,
                            LimbusCombat.id("effect.slash_fragility"),
                            0.1D,
                            AttributeModifier.Operation.ADD_VALUE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> PIERCE_FRAGILITY = MOB_EFFECTS.register("pierce_fragility",
            () -> new SimpleEffect(MobEffectCategory.HARMFUL, 0x286799)
                    .addAttributeModifier(
                            LCAttributes.PIERCE_RESISTANCE,
                            LimbusCombat.id("effect.pierce_fragility"),
                            0.1D,
                            AttributeModifier.Operation.ADD_VALUE
                    ));

    public static final DeferredHolder<MobEffect, MobEffect> BLUNT_FRAGILITY = MOB_EFFECTS.register("blunt_fragility",
            () -> new SimpleEffect(MobEffectCategory.HARMFUL, 0x996728)
                    .addAttributeModifier(
                            LCAttributes.BLUNT_RESISTANCE,
                            LimbusCombat.id("effect.blunt_fragility"),
                            0.1D,
                            AttributeModifier.Operation.ADD_VALUE
                    ));

    public static void init(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
    }

    private static class SimpleEffect extends MobEffect {
        protected SimpleEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
