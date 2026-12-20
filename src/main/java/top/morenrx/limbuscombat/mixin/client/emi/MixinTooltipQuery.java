package top.morenrx.limbuscombat.mixin.client.emi;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.search.TooltipQuery;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.morenrx.limbuscombat.compat.emi.EmiSearchHelper;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = TooltipQuery.class, remap = false)
public class MixinTooltipQuery {
    @Inject(method = "getText", at = @At("RETURN"), cancellable = true)
    private static void limbus_combat$appendAttackTypeSearchText(
            EmiStack stack,
            CallbackInfoReturnable<List<Component>> cir
    ) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        ItemStack itemStack = stack.getItemStack();
        if (itemStack == null || itemStack.isEmpty()) {
            return;
        }
        List<Component> extra = EmiSearchHelper.getSearchComponents(itemStack);
        if (extra.isEmpty()) {
            return;
        }
        List<Component> original = cir.getReturnValue();
        List<Component> combined = new ArrayList<>((original != null ? original.size() : 0) + extra.size());
        if (original != null) {
            combined.addAll(original);
        }
        combined.addAll(extra);
        cir.setReturnValue(combined);
    }
}
