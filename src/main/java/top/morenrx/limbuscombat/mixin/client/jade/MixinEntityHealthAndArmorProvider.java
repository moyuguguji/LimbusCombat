package top.morenrx.limbuscombat.mixin.client.jade;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.addon.vanilla.EntityHealthAndArmorProvider;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElement;
import top.morenrx.limbuscombat.access.ILimbusHealthElement;
import top.morenrx.limbuscombat.compat.jade.LimbusResistanceProvider;

import java.util.List;

@Mixin(value = EntityHealthAndArmorProvider.class, remap = false)
public class MixinEntityHealthAndArmorProvider {
    @Inject(
            method = "appendTooltip(Lsnownee/jade/api/ITooltip;Lsnownee/jade/api/EntityAccessor;Lsnownee/jade/api/config/IPluginConfig;)V",
            at = @At("TAIL")
    )
    private void limbus_combat$attachStaggerThresholds(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config, CallbackInfo ci) {
        if (!(accessor.getEntity() instanceof LivingEntity living) || living instanceof ArmorStand) {
            return;
        }
        List<Float> activeThresholds = LimbusResistanceProvider.readActiveThresholds(accessor, living);
        if (activeThresholds.isEmpty()) {
            return;
        }
        float maxHealth = living.getMaxHealth();
        for (IElement element : tooltip.get(JadeIds.MC_ENTITY_HEALTH)) {
            if (element instanceof ILimbusHealthElement healthElement) {
                healthElement.limbus_combat$setStaggerThresholds(maxHealth, activeThresholds);
            }
        }
    }
}
