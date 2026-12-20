package top.morenrx.limbuscombat.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.morenrx.limbuscombat.LimbusCombat;

public class LCAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, LimbusCombat.MODID);

    public static final DeferredHolder<Attribute, Attribute> SLASH_DAMAGE_MULTIPLIER = registerRanged("slash_damage_multiplier", 1.0D, 0.0D, 1024.0D);
    public static final DeferredHolder<Attribute, Attribute> PIERCE_DAMAGE_MULTIPLIER = registerRanged("pierce_damage_multiplier", 1.0D, 0.0D, 1024.0D);
    public static final DeferredHolder<Attribute, Attribute> BLUNT_DAMAGE_MULTIPLIER = registerRanged("blunt_damage_multiplier", 1.0D, 0.0D, 1024.0D);

    public static final DeferredHolder<Attribute, Attribute> SLASH_DAMAGE_BONUS = registerRanged("slash_damage_bonus", 0.0D, -1024.0D, 1024.0D);
    public static final DeferredHolder<Attribute, Attribute> PIERCE_DAMAGE_BONUS = registerRanged("pierce_damage_bonus", 0.0D, -1024.0D, 1024.0D);
    public static final DeferredHolder<Attribute, Attribute> BLUNT_DAMAGE_BONUS = registerRanged("blunt_damage_bonus", 0.0D, -1024.0D, 1024.0D);

    public static final DeferredHolder<Attribute, Attribute> SLASH_RESISTANCE = registerRanged("slash_resistance", 1.0D, -10.0D, 100.0D);
    public static final DeferredHolder<Attribute, Attribute> PIERCE_RESISTANCE = registerRanged("pierce_resistance", 1.0D, -10.0D, 100.0D);
    public static final DeferredHolder<Attribute, Attribute> BLUNT_RESISTANCE = registerRanged("blunt_resistance", 1.0D, -10.0D, 100.0D);

    private static DeferredHolder<Attribute, Attribute> registerRanged(String name, double defaultVal, double minVal, double maxVal) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute(
                "attribute.name." + LimbusCombat.MODID + "." + name,
                defaultVal,
                minVal,
                maxVal
        ).setSyncable(true));
    }

    public static void init(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(LCAttributes::onEntityAttributeModification);
    }

    private static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> entityType : event.getTypes()) {
            event.add(entityType, SLASH_DAMAGE_MULTIPLIER);
            event.add(entityType, PIERCE_DAMAGE_MULTIPLIER);
            event.add(entityType, BLUNT_DAMAGE_MULTIPLIER);

            event.add(entityType, SLASH_DAMAGE_BONUS);
            event.add(entityType, PIERCE_DAMAGE_BONUS);
            event.add(entityType, BLUNT_DAMAGE_BONUS);

            event.add(entityType, SLASH_RESISTANCE);
            event.add(entityType, PIERCE_RESISTANCE);
            event.add(entityType, BLUNT_RESISTANCE);
        }
    }
}
