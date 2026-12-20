package top.morenrx.limbuscombat.api;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.init.LCAttributes;
import top.morenrx.limbuscombat.init.LCTags;

import java.util.Locale;

public enum PhysicalAttackType {
    SLASH("slash", 1 << 0, 0xFFE5534B),
    PIERCE("pierce", 1 << 1, 0xFF4BA3E5),
    BLUNT("blunt", 1 << 2, 0xFFE5A34B);

    private final String serializedName;
    private final int mask;
    private final int accentColor;
    private final ResourceLocation iconTexture;
    private final String translationKey;

    PhysicalAttackType(String serializedName, int mask, int accentColor) {
        this.serializedName = serializedName;
        this.mask = mask;
        this.accentColor = accentColor;
        this.iconTexture = LimbusCombat.id("textures/gui/" + serializedName + ".png");
        this.translationKey = "limbus_combat.attack_type." + serializedName;
    }

    public String getSerializedName() {
        return serializedName;
    }

    public int getMask() {
        return mask;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public ResourceLocation getIconTexture() {
        return iconTexture;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public TagKey<Item> getItemTag() {
        return switch (this) {
            case SLASH -> LCTags.Items.SLASH;
            case PIERCE -> LCTags.Items.PIERCE;
            case BLUNT -> LCTags.Items.BLUNT;
        };
    }

    public TagKey<EntityType<?>> getProjectileTag() {
        return switch (this) {
            case SLASH -> LCTags.EntityTypes.SLASH_PROJECTILES;
            case PIERCE -> LCTags.EntityTypes.PIERCE_PROJECTILES;
            case BLUNT -> LCTags.EntityTypes.BLUNT_PROJECTILES;
        };
    }

    public Holder<Attribute> getMultiplierAttribute() {
        return switch (this) {
            case SLASH -> LCAttributes.SLASH_DAMAGE_MULTIPLIER;
            case PIERCE -> LCAttributes.PIERCE_DAMAGE_MULTIPLIER;
            case BLUNT -> LCAttributes.BLUNT_DAMAGE_MULTIPLIER;
        };
    }

    public Holder<Attribute> getBonusAttribute() {
        return switch (this) {
            case SLASH -> LCAttributes.SLASH_DAMAGE_BONUS;
            case PIERCE -> LCAttributes.PIERCE_DAMAGE_BONUS;
            case BLUNT -> LCAttributes.BLUNT_DAMAGE_BONUS;
        };
    }

    public Holder<Attribute> getResistanceAttribute() {
        return switch (this) {
            case SLASH -> LCAttributes.SLASH_RESISTANCE;
            case PIERCE -> LCAttributes.PIERCE_RESISTANCE;
            case BLUNT -> LCAttributes.BLUNT_RESISTANCE;
        };
    }

    public static PhysicalAttackType byName(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        for (PhysicalAttackType type : values()) {
            if (type.serializedName.equals(lower)) {
                return type;
            }
        }
        return null;
    }
}
