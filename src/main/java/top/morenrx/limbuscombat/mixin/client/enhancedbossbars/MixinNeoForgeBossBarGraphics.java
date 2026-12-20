package top.morenrx.limbuscombat.mixin.client.enhancedbossbars;

import com.nakuring.enhanced_boss_bars.implementation.NeoForgeBossBarGraphics;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import top.morenrx.limbuscombat.access.ILimbusBossBarGraphics;

@Mixin(value = NeoForgeBossBarGraphics.class, remap = false)
public class MixinNeoForgeBossBarGraphics implements ILimbusBossBarGraphics {
    @Shadow
    private GuiGraphics graphics;

    @Override
    public GuiGraphics limbus_combat$getGuiGraphics() {
        return this.graphics;
    }
}
