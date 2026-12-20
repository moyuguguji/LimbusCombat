package top.morenrx.limbuscombat.mixin.common.lyra;

import first.lyra.common.item.SummonerWeaponItem;
import first.lyra.common.minion.Minion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.morenrx.limbuscombat.access.ILimbusAttachmentEntity;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.compat.lyra.LyraSummonContext;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;

import java.util.EnumSet;

@Mixin(value = SummonerWeaponItem.class, remap = false)
public class MixinSummonerWeaponItem {
    @Inject(method = "summon", at = @At("HEAD"))
    private void limbus_combat$beforeSummon(Player player, ItemStack stack, CallbackInfo ci) {
        EnumSet<PhysicalAttackType> types = WeaponTypeHelper.getItemDisplayAttackTypes(stack);
        if (!types.isEmpty()) {
            LyraSummonContext.ACTIVE_SUMMON_TYPES.set(types);
        } else {
            LyraSummonContext.ACTIVE_SUMMON_TYPES.remove();
        }
    }

    @Inject(method = "summon", at = @At("RETURN"))
    private void limbus_combat$afterSummon(Player player, ItemStack stack, CallbackInfo ci) {
        LyraSummonContext.ACTIVE_SUMMON_TYPES.remove();
    }

    @Inject(method = "createMinion", at = @At("RETURN"))
    private void limbus_combat$tagCreatedMinion(Player player, ItemStack stack, CallbackInfoReturnable<Minion> cir) {
        Minion minion = cir.getReturnValue();
        if (minion instanceof ILimbusAttachmentEntity acc) {
            EnumSet<PhysicalAttackType> types = WeaponTypeHelper.getItemDisplayAttackTypes(stack);
            if (!types.isEmpty()) {
                acc.limbus_combat$setAttackTypes(types);
            }
        }
    }
}
