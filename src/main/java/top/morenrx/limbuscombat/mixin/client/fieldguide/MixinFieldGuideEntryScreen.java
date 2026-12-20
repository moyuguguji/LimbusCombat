package top.morenrx.limbuscombat.mixin.client.fieldguide;

import com.evandev.fieldguide.api.EntryVariantData;
import com.evandev.fieldguide.api.GuideEntry;
import com.evandev.fieldguide.api.attribute.GuideAttribute;
import com.evandev.fieldguide.api.variant.VariantDef;
import com.evandev.fieldguide.client.ClientFieldGuideManager;
import com.evandev.fieldguide.client.gui.screens.BookScreen;
import com.evandev.fieldguide.client.gui.screens.FieldGuideEntryScreen;
import com.evandev.fieldguide.compat.scholar.ScholarCompat;
import com.evandev.fieldguide.config.ClientConfig;
import com.evandev.fieldguide.FieldGuideLimits;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.client.gui.ResistanceRenderHelper;

import java.util.List;

@Mixin(value = FieldGuideEntryScreen.class, remap = false)
public abstract class MixinFieldGuideEntryScreen extends BookScreen {
    @Shadow
    private Object entry;
    @Shadow
    private String initialVariant;
    @Shadow
    private Entity renderedEntity;
    @Shadow
    private List<VariantDef> entityVariants;
    @Shadow
    private int currentVariantIndex;
    @Shadow
    private List<GuideAttribute> activeAttributes;
    @Shadow
    private AbstractWidget descriptionWidget;
    @Shadow
    private int descX;
    @Shadow
    private int descY;
    @Shadow
    private int descW;

    @Shadow
    private Entity getVisualVariantEntity(EntryVariantData variantData) {
        throw new AssertionError();
    }

    protected MixinFieldGuideEntryScreen(Component title) {
        super(title);
    }

    @Unique
    private LivingEntity limbus_combat$resolveTargetLiving() {
        Entity entity = this.renderedEntity;
        if (entity == null
                && this.entry instanceof GuideEntry ge
                && ge.visualVariants() != null
                && this.currentVariantIndex >= 0
                && this.currentVariantIndex < ge.visualVariants().size()) {
            entity = this.getVisualVariantEntity(ge.visualVariants().get(this.currentVariantIndex));
        }
        if (entity instanceof LivingEntity living && !(living instanceof ArmorStand)) {
            return living;
        }
        return null;
    }

    @Unique
    private boolean limbus_combat$shouldShowResistances() {
        return limbus_combat$resolveTargetLiving() != null;
    }

    @Inject(method = "setupTextWidgets", at = @At("TAIL"))
    private void limbus_combat$shiftDescriptionWidgetForResistances(boolean unlocked, CallbackInfo ci) {
        if (!unlocked || !limbus_combat$shouldShowResistances()) {
            return;
        }
        if (this.descriptionWidget != null) {
            this.removeWidget(this.descriptionWidget);
            this.descY += 12;
            int textAreaHeight = Math.max(9, this.rightPageBounds.bottom() - 29 - this.descY);
            int maxLines = Math.max(1, textAreaHeight / 9);
            String initialDesc = ClientFieldGuideManager.getEntryDescription(this.entry, this.initialVariant);
            this.descriptionWidget = ScholarCompat.createTextArea(
                    this.font,
                    this.descX,
                    this.descY,
                    this.descW,
                    textAreaHeight,
                    maxLines,
                    9,
                    ClientConfig.get().getTextColorInt(),
                    true,
                    FieldGuideLimits.MAX_ENTRY_DESCRIPTION_LENGTH,
                    initialDesc,
                    newDesc -> ClientFieldGuideManager.setCustomDescription(this.entry, this.initialVariant, newDesc)
            );
            this.addRenderableWidget(this.descriptionWidget);
        }
    }

    @ModifyArg(
            method = "renderStaticDescription",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/evandev/fieldguide/client/gui/util/GuiCompat;textWithWordWrap(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/FormattedText;IIII)V"
            ),
            index = 4
    )
    private int limbus_combat$shiftReadOnlyDescriptionY(int textY) {
        if (limbus_combat$shouldShowResistances()) {
            return textY + 12;
        }
        return textY;
    }

    @Inject(method = "renderDynamicAttributes", at = @At("TAIL"))
    private void limbus_combat$renderResistanceRow(GuiGraphics guiGraphics, int mouseX, int mouseY, CallbackInfo ci) {
        LivingEntity living = limbus_combat$resolveTargetLiving();
        if (living == null) {
            return;
        }
        int currentY = this.leftPageBounds.top() + ((!this.entityVariants.isEmpty() && this.currentVariantIndex < this.entityVariants.size()) ? 35 : 24);
        int resY = this.activeAttributes.isEmpty() ? currentY : currentY + 16;
        int startX = this.rightPageBounds.left() + 6;
        int availWidth = this.rightPageBounds.width() - 12;
        int rowWidth = ResistanceRenderHelper.measureRowWidth(this.font, living);

        float scale = rowWidth > availWidth && rowWidth > 0 ? (float) availWidth / (float) rowWidth : 1.0F;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(startX, resY, 0.0F);
        if (scale < 1.0F) {
            guiGraphics.pose().scale(scale, scale, 1.0F);
        }
        ResistanceRenderHelper.renderRow(guiGraphics, this.font, living, 0, 0, ClientConfig.get().getTextColorInt(), false);
        guiGraphics.pose().popPose();

        // Tooltip hover detection
        if (mouseY >= resY && mouseY <= resY + (int) (10 * scale)) {
            float cursorX = startX;
            for (PhysicalAttackType type : PhysicalAttackType.values()) {
                String text = ResistanceRenderHelper.formatResistanceText(living, type);
                float segWidth = (ResistanceRenderHelper.ICON_SIZE + ResistanceRenderHelper.ICON_TEXT_GAP + this.font.width(text)) * scale;
                if (mouseX >= cursorX && mouseX <= cursorX + segWidth) {
                    this.setTooltipForNextRenderPass(Component.translatable(type.getTranslationKey()).append(": ").append(text));
                    break;
                }
                cursorX += segWidth + ResistanceRenderHelper.ENTRY_GAP * scale;
            }
        }
    }
}
