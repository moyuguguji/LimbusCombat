package top.morenrx.limbuscombat.mixin.client.enhancedbossbars;

import com.nakuring.enhanced_boss_bars.render.interfaces.BossBarGraphics;
import com.nakuring.enhanced_boss_bars.render.renderer.BossBarRender;
import com.nakuring.enhanced_boss_bars.render.util.BossBarLayout;
import com.nakuring.enhanced_boss_bars.render.util.BossBarTextures;
import com.nakuring.enhanced_boss_bars.util.BossBarEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.compat.enhancedbossbars.EnhancedBossBarsCompat;

@Mixin(value = BossBarRender.class, remap = false)
public class MixinBossBarRender {
    @Inject(method = "draw", at = @At("TAIL"))
    private void limbus_combat$drawStaggerLines(
            BossBarGraphics bridge,
            BossBarEntry entry,
            BossBarLayout layout,
            BossBarTextures textures,
            float percent,
            String name,
            CallbackInfo ci
    ) {
        EnhancedBossBarsCompat.renderThresholds(bridge, entry, layout);
    }
}
