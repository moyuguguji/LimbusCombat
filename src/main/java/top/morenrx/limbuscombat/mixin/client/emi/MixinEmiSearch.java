package top.morenrx.limbuscombat.mixin.client.emi;

import com.llamalad7.mixinextras.sugar.Local;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.search.EmiSearch;
import dev.emi.emi.search.SearchStack;
import net.minecraft.client.searchtree.SuffixArray;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.compat.emi.EmiSearchHelper;

@Mixin(value = EmiSearch.class, remap = false)
public class MixinEmiSearch {
    @Inject(
            method = "bake",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/searchtree/SuffixArray;generate()V",
                    ordinal = 0
            )
    )
    private static void limbus_combat$indexAttackTypes(
            CallbackInfo ci,
            @Local(ordinal = 1) SuffixArray<SearchStack> tooltips,
            @Local(ordinal = 3) SuffixArray<EmiStack> aliases
    ) {
        EmiSearchHelper.indexAttackTypes(tooltips, aliases);
    }
}
