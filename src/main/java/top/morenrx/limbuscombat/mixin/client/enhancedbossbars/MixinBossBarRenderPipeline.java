package top.morenrx.limbuscombat.mixin.client.enhancedbossbars;

import com.nakuring.enhanced_boss_bars.render.BossBarRenderPipeline;
import com.nakuring.enhanced_boss_bars.render.interfaces.BossBar;
import com.nakuring.enhanced_boss_bars.render.interfaces.BossBarGraphics;
import com.nakuring.enhanced_boss_bars.render.interfaces.BossBars;
import com.nakuring.enhanced_boss_bars.render.util.PreparedBossBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.compat.enhancedbossbars.EnhancedBossBarsCompat;

@Mixin(value = BossBarRenderPipeline.class, remap = false)
public class MixinBossBarRenderPipeline {
    @Redirect(
            method = "run",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/nakuring/enhanced_boss_bars/render/util/PreparedBossBar;client_boss_bar()Lcom/nakuring/enhanced_boss_bars/render/interfaces/BossBar;"
            )
    )
    private BossBar limbus_combat$captureCurrentBossBar(PreparedBossBar preparedBossBar) {
        BossBar bar = preparedBossBar.client_boss_bar();
        EnhancedBossBarsCompat.CURRENT_BAR.set(bar);
        return bar;
    }

    @Inject(method = "run", at = @At("RETURN"))
    private void limbus_combat$clearCurrentBossBar(BossBarGraphics graphics, BossBars clientBossBars, CallbackInfo ci) {
        EnhancedBossBarsCompat.CURRENT_BAR.remove();
    }
}
