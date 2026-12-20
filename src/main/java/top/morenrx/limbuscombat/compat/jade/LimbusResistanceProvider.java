package top.morenrx.limbuscombat.compat.jade;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.IDisplayHelper;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.client.ClientCombatCache;
import top.morenrx.limbuscombat.client.gui.IconRenderHelper;
import top.morenrx.limbuscombat.helper.ResistanceHelper;
import top.morenrx.limbuscombat.helper.StaggerHelper;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public enum LimbusResistanceProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    public static final ResourceLocation UID = LimbusCombat.id("resistances");
    public static final String TAG_KEY = "LimbusCombat";
    private static final DecimalFormat RES_FORMAT =
            new DecimalFormat("0.0##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        if (!(accessor.getEntity() instanceof LivingEntity living) || living instanceof ArmorStand) {
            return;
        }
        CompoundTag lcTag = new CompoundTag();
        lcTag.putDouble("Slash", ResistanceHelper.getEffectiveResistance(living, PhysicalAttackType.SLASH));
        lcTag.putDouble("Pierce", ResistanceHelper.getEffectiveResistance(living, PhysicalAttackType.PIERCE));
        lcTag.putDouble("Blunt", ResistanceHelper.getEffectiveResistance(living, PhysicalAttackType.BLUNT));

        ListTag thresholds = new ListTag();
        for (float t : StaggerHelper.getActiveThresholds(living)) {
            thresholds.add(FloatTag.valueOf(t));
        }
        lcTag.put("Thresholds", thresholds);
        data.put(TAG_KEY, lcTag);
    }

    public static List<Float> readActiveThresholds(EntityAccessor accessor, LivingEntity living) {
        CompoundTag serverData = accessor.getServerData();
        if (serverData.contains(TAG_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag lcTag = serverData.getCompound(TAG_KEY);
            if (lcTag.contains("Thresholds", Tag.TAG_LIST)) {
                ListTag list = lcTag.getList("Thresholds", Tag.TAG_FLOAT);
                List<Float> result = new ArrayList<>(list.size());
                for (int i = 0; i < list.size(); i++) {
                    result.add(list.getFloat(i));
                }
                return result;
            }
        }
        return StaggerHelper.getActiveThresholds(living);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof LivingEntity living) || living instanceof ArmorStand) {
            return;
        }
        double[] values = new double[3];
        CompoundTag serverData = accessor.getServerData();
        if (serverData.contains(TAG_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag lcTag = serverData.getCompound(TAG_KEY);
            values[0] = lcTag.getDouble("Slash");
            values[1] = lcTag.getDouble("Pierce");
            values[2] = lcTag.getDouble("Blunt");
        } else {
            values[0] = ResistanceHelper.getEffectiveResistance(living, PhysicalAttackType.SLASH);
            values[1] = ResistanceHelper.getEffectiveResistance(living, PhysicalAttackType.PIERCE);
            values[2] = ResistanceHelper.getEffectiveResistance(living, PhysicalAttackType.BLUNT);
        }

        boolean[] unlocked = new boolean[]{
                ClientCombatCache.isUnlocked(living.getType(), PhysicalAttackType.SLASH),
                ClientCombatCache.isUnlocked(living.getType(), PhysicalAttackType.PIERCE),
                ClientCombatCache.isUnlocked(living.getType(), PhysicalAttackType.BLUNT)
        };

        tooltip.add(new ResistanceRowElement(values, unlocked));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public int getDefaultPriority() {
        return -4498;
    }

    private static class ResistanceRowElement extends Element {
        private static final int ICON_SIZE = 9;
        private static final int ICON_TEXT_GAP = 1;
        private static final int ENTRY_GAP = 4;

        private final String[] texts = new String[3];
        private final int[] colors = new int[3];

        ResistanceRowElement(double[] values, boolean[] unlocked) {
            int normalColor = IThemeHelper.get().getNormalColor();
            for (int i = 0; i < 3; i++) {
                if (!unlocked[i]) {
                    texts[i] = "(???)";
                    colors[i] = 0xFFAAAAAA;
                } else {
                    double v = values[i];
                    texts[i] = "(" + RES_FORMAT.format(v) + ")";
                    if (v >= 2.0D) {
                        colors[i] = 0xFFFF5555;
                    } else if (v > 1.0D) {
                        colors[i] = 0xFFFFAA55;
                    } else if (v < 1.0D) {
                        colors[i] = 0xFF88CCFF;
                    } else {
                        colors[i] = normalColor;
                    }
                }
            }
        }

        @Override
        public Vec2 getSize() {
            Font font = Minecraft.getInstance().font;
            int width = 0;
            for (int i = 0; i < 3; i++) {
                width += ICON_SIZE + ICON_TEXT_GAP + font.width(texts[i]);
                if (i < 2) {
                    width += ENTRY_GAP;
                }
            }
            return new Vec2(width, 10);
        }

        @Override
        public void render(GuiGraphics guiGraphics, float x, float y, float maxX, float maxY) {
            Font font = Minecraft.getInstance().font;
            IDisplayHelper helper = IDisplayHelper.get();
            float cursorX = x;
            PhysicalAttackType[] types = PhysicalAttackType.values();
            for (int i = 0; i < 3; i++) {
                IconRenderHelper.drawAttackTypeIcon(guiGraphics, types[i], cursorX, y, ICON_SIZE);
                cursorX += ICON_SIZE + ICON_TEXT_GAP;
                helper.drawText(guiGraphics, texts[i], cursorX, y + 1, colors[i]);
                cursorX += font.width(texts[i]);
                if (i < 2) {
                    cursorX += ENTRY_GAP;
                }
            }
        }

        @Override
        public @Nullable String getMessage() {
            return String.join(" ", texts);
        }
    }
}
