package top.morenrx.limbuscombat.client.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.client.gui.IconRenderHelper;

import java.util.List;

public class ClientAttackTypeTooltipComponent implements ClientTooltipComponent {
    private static final int ICON_SIZE = 10;
    private static final int GAP = 3;

    private final List<PhysicalAttackType> types;

    public ClientAttackTypeTooltipComponent(AttackTypeTooltipData data) {
        this.types = data.types();
    }

    @Override
    public int getHeight() {
        return ICON_SIZE + 2;
    }

    @Override
    public int getWidth(Font font) {
        if (types.isEmpty()) {
            return 0;
        }
        return types.size() * ICON_SIZE + (types.size() - 1) * GAP;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
        for (int i = 0; i < types.size(); i++) {
            IconRenderHelper.drawAttackTypeIcon(guiGraphics, types.get(i), x + i * (ICON_SIZE + GAP), y, ICON_SIZE);
        }
    }
}
