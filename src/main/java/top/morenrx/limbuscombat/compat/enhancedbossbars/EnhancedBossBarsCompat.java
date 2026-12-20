package top.morenrx.limbuscombat.compat.enhancedbossbars;

import com.nakuring.enhanced_boss_bars.render.interfaces.BossBar;
import com.nakuring.enhanced_boss_bars.render.interfaces.BossBarGraphics;
import com.nakuring.enhanced_boss_bars.render.util.BossBarLayout;
import com.nakuring.enhanced_boss_bars.util.BossBarEntry;
import com.nakuring.enhanced_boss_bars.util.BossBarKey;
import net.minecraft.client.gui.GuiGraphics;
import top.morenrx.limbuscombat.access.ILimbusBossBarGraphics;
import top.morenrx.limbuscombat.client.ClientCombatCache;

public final class EnhancedBossBarsCompat {
    public static final int STAGGER_YELLOW = 0xFFFFEA00;
    public static final ThreadLocal<BossBar> CURRENT_BAR = new ThreadLocal<>();

    private EnhancedBossBarsCompat() {
    }

    public static void renderThresholds(BossBarGraphics bridge, BossBarEntry entry, BossBarLayout layout) {
        BossBar bar = CURRENT_BAR.get();
        if (bar == null || !(bridge instanceof ILimbusBossBarGraphics acc)) {
            return;
        }
        GuiGraphics guiGraphics = acc.limbus_combat$getGuiGraphics();
        if (guiGraphics == null) {
            return;
        }

        String translationKey = bar.key() != null && bar.key().type() == BossBarKey.Type.translation
                ? bar.key().value()
                : null;
        float[] ratios = ClientCombatCache.getBossBarThresholdRatios(bar.uuid(), bar.name(), translationKey);
        if (ratios.length == 0) {
            return;
        }

        int barWidth = entry.data().health_bar_width();
        int barHeight = entry.data().health_bar_height();
        int startX = layout.health_x();
        int topY = layout.health_y();
        int botY = topY + barHeight;

        for (float ratio : ratios) {
            if (ratio <= 0.0F || ratio >= 1.0F) {
                continue;
            }
            int lineX = startX + Math.round(barWidth * ratio);
            guiGraphics.fill(lineX, topY, lineX + 1, botY, STAGGER_YELLOW);
        }
    }
}
