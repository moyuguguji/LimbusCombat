package top.morenrx.limbuscombat.mixin.client.jade;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.ui.IDisplayHelper;
import snownee.jade.impl.ui.HealthElement;
import snownee.jade.overlay.DisplayHelper;
import top.morenrx.limbuscombat.access.ILimbusHealthElement;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

@Mixin(value = HealthElement.class, remap = false)
public abstract class MixinHealthElement implements ILimbusHealthElement {
    @Unique
    private static final int LIMBUS_YELLOW = 0xFFFFEA00;
    @Unique
    private static final DecimalFormat LIMBUS_THRESHOLD_FMT =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    @Shadow
    private String text;
    @Shadow
    private int iconsPerLine;
    @Shadow
    private int iconCount;

    @Shadow
    public abstract boolean showText();

    @Unique
    private float limbus$maxHealth = 0.0F;
    @Unique
    private List<Float> limbus$activeThresholds = List.of();
    @Unique
    private String limbus$staggerText = "";

    @Override
    public void limbus_combat$setStaggerThresholds(float maxHealth, List<Float> activeThresholds) {
        this.limbus$maxHealth = maxHealth;
        this.limbus$activeThresholds = activeThresholds == null ? List.of() : activeThresholds;
        if (this.showText() && !this.limbus$activeThresholds.isEmpty()) {
            StringBuilder sb = new StringBuilder(" (");
            for (int i = 0; i < this.limbus$activeThresholds.size(); i++) {
                if (i > 0) sb.append("/");
                sb.append(LIMBUS_THRESHOLD_FMT.format(this.limbus$activeThresholds.get(i)));
            }
            sb.append(")");
            this.limbus$staggerText = sb.toString();
        } else {
            this.limbus$staggerText = "";
        }
    }

    @Inject(method = "getSize", at = @At("RETURN"), cancellable = true)
    private void limbus_combat$expandSizeForStaggerText(CallbackInfoReturnable<Vec2> cir) {
        if (this.showText() && !this.limbus$staggerText.isEmpty()) {
            Vec2 orig = cir.getReturnValue();
            cir.setReturnValue(new Vec2(orig.x + DisplayHelper.font().width(this.limbus$staggerText), orig.y));
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void limbus_combat$renderStaggerThresholds(GuiGraphics guiGraphics, float x, float y, float maxX, float maxY, CallbackInfo ci) {
        if (this.limbus$activeThresholds == null || this.limbus$activeThresholds.isEmpty()) {
            return;
        }
        if (this.showText()) {
            if (!this.limbus$staggerText.isEmpty() && this.text != null) {
                float textX = x + 10.0F + DisplayHelper.font().width(this.text);
                IDisplayHelper.get().drawText(guiGraphics, this.limbus$staggerText, textX, y + 1.0F, LIMBUS_YELLOW);
            }
            return;
        }

        if (this.limbus$maxHealth <= 0.0F || this.iconCount <= 0 || this.iconsPerLine <= 0) {
            return;
        }
        for (float threshold : this.limbus$activeThresholds) {
            if (threshold <= 0.0F || threshold >= this.limbus$maxHealth) {
                continue;
            }
            int heartIndex = Mth.clamp(Mth.ceil(threshold * 0.5F), 1, this.iconCount);
            int col = (heartIndex - 1) % this.iconsPerLine;
            int row = (heartIndex - 1) / this.iconsPerLine;
            int heartX = (int) x + col * 8;
            int heartY = (int) y + row * 4;
            guiGraphics.fill(heartX + 4, heartY, heartX + 5, heartY + 9, LIMBUS_YELLOW);
        }
    }
}
