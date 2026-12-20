package top.morenrx.limbuscombat.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.client.ClientCombatCache;
import top.morenrx.limbuscombat.helper.ResistanceHelper;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class ResistanceRenderHelper {
    public static final int ICON_SIZE = 9;
    public static final int ICON_TEXT_GAP = 1;
    public static final int ENTRY_GAP = 4;

    private static final DecimalFormat RES_FORMAT =
            new DecimalFormat("0.0##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private ResistanceRenderHelper() {
    }

    public static String formatResistanceText(LivingEntity entity, PhysicalAttackType type) {
        if (!ClientCombatCache.isUnlocked(entity.getType(), type)) {
            return "(???)";
        }
        double value = ResistanceHelper.getEffectiveResistance(entity, type);
        return "(" + RES_FORMAT.format(value) + ")";
    }

    public static int getResistanceTextColor(LivingEntity entity, PhysicalAttackType type, int defaultColor) {
        if (!ClientCombatCache.isUnlocked(entity.getType(), type)) {
            return 0xFFAAAAAA;
        }
        double value = ResistanceHelper.getEffectiveResistance(entity, type);
        if (value >= 2.0D) {
            return 0xFFFF5555;
        }
        if (value > 1.0D) {
            return 0xFFFFAA55;
        }
        if (value < 1.0D) {
            return 0xFF88CCFF;
        }
        return defaultColor;
    }

    public static int measureRowWidth(Font font, LivingEntity entity) {
        int total = 0;
        PhysicalAttackType[] types = PhysicalAttackType.values();
        for (int i = 0; i < types.length; i++) {
            String text = formatResistanceText(entity, types[i]);
            total += ICON_SIZE + ICON_TEXT_GAP + font.width(text);
            if (i < types.length - 1) {
                total += ENTRY_GAP;
            }
        }
        return total;
    }

    public static void renderRow(GuiGraphics guiGraphics, Font font, LivingEntity entity, int x, int y, int defaultTextColor, boolean dropShadow) {
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int cursorX = x;
        PhysicalAttackType[] types = PhysicalAttackType.values();
        for (int i = 0; i < types.length; i++) {
            PhysicalAttackType type = types[i];
            IconRenderHelper.drawAttackTypeIcon(guiGraphics, type, cursorX, y, ICON_SIZE);
            cursorX += ICON_SIZE + ICON_TEXT_GAP;

            String text = formatResistanceText(entity, type);
            int color = getResistanceTextColor(entity, type, defaultTextColor);
            guiGraphics.drawString(font, text, cursorX, y + 1, color, dropShadow);
            cursorX += font.width(text);

            if (i < types.length - 1) {
                cursorX += ENTRY_GAP;
            }
        }
    }
}
