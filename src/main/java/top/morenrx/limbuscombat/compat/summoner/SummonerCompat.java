package top.morenrx.limbuscombat.compat.summoner;

import first.summoner.common.dataComponent.ScabbardContainer;
import first.summoner.common.minion.minion.InfiniteShadow;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;

import java.util.EnumSet;

public final class SummonerCompat {
    private static final ResourceLocation SCABBARD_COMPONENT_ID =
            ResourceLocation.fromNamespaceAndPath("summoner", "scabbard_container");

    private SummonerCompat() {
    }

    @SuppressWarnings("unchecked")
    public static void addScabbardItemTypes(ItemStack stack, EnumSet<PhysicalAttackType> out) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(SCABBARD_COMPONENT_ID);
        if (type == null) {
            return;
        }
        Object raw = stack.get(type);
        if (raw instanceof ScabbardContainer scabbard && !scabbard.isEmpty()) {
            WeaponTypeHelper.addItemTags(scabbard.itemStack(), out);
        }
    }

    public static void addInfiniteShadowTypes(Object attachmentEntity, EnumSet<PhysicalAttackType> out) {
        if (attachmentEntity instanceof InfiniteShadow shadow) {
            WeaponTypeHelper.addItemTags(shadow.getItemStack(), out);
        }
    }
}
