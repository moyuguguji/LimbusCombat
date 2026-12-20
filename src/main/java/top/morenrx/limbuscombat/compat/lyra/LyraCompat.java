package top.morenrx.limbuscombat.compat.lyra;

import first.lyra.common.attachmentEntity.AttachmentEntity;
import first.lyra.common.attachmentEntity.AttachmentEntityDamageSource;
import first.lyra.common.attachmentEntity.AttachmentEntityType;
import first.lyra.common.item.SummonerWeaponItem;
import first.lyra.register.LyraRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.access.ILimbusAttachmentEntity;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.compat.summoner.SummonerCompat;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;
import top.morenrx.limbuscombat.init.LCCompat;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LyraCompat {
    private static volatile Map<AttachmentEntityType<?>, List<Item>> weaponByEntityType;

    private static final TagKey<AttachmentEntityType<?>> SLASH_TAG =
            TagKey.create(LyraRegistries.ATTACHMENT_ENTITY_TYPES.key(), LimbusCombat.id("slash"));
    private static final TagKey<AttachmentEntityType<?>> PIERCE_TAG =
            TagKey.create(LyraRegistries.ATTACHMENT_ENTITY_TYPES.key(), LimbusCombat.id("pierce"));
    private static final TagKey<AttachmentEntityType<?>> BLUNT_TAG =
            TagKey.create(LyraRegistries.ATTACHMENT_ENTITY_TYPES.key(), LimbusCombat.id("blunt"));

    private LyraCompat() {
    }

    public static boolean isLyraDamageSource(DamageSource source) {
        return source instanceof AttachmentEntityDamageSource;
    }

    public static LivingEntity resolveOwner(DamageSource source) {
        if (source instanceof AttachmentEntityDamageSource ads) {
            Player owner = ads.getOwner();
            if (owner != null) {
                return owner;
            }
        }
        return source.getEntity() instanceof LivingEntity living ? living : null;
    }

    public static void extractAttackTypes(DamageSource source, EnumSet<PhysicalAttackType> out) {
        if (!(source instanceof AttachmentEntityDamageSource ads)) {
            return;
        }
        AttachmentEntity ae = ads.getAttachmentEntity();
        if (ae == null) {
            return;
        }

        if (ae instanceof ILimbusAttachmentEntity acc) {
            out.addAll(acc.limbus_combat$getAttackTypes());
        }

        if (LCCompat.SUMMONER.getAsBoolean()) {
            SummonerCompat.addInfiniteShadowTypes(ae, out);
        }

        AttachmentEntityType<?> entityType = ae.getType();
        if (entityType != null) {
            // Also check datapack tags on lyra:attachment_entity_types
            Holder<AttachmentEntityType<?>> holder = LyraRegistries.ATTACHMENT_ENTITY_TYPES.wrapAsHolder(entityType);
            if (holder.is(SLASH_TAG)) out.add(PhysicalAttackType.SLASH);
            if (holder.is(PIERCE_TAG)) out.add(PhysicalAttackType.PIERCE);
            if (holder.is(BLUNT_TAG)) out.add(PhysicalAttackType.BLUNT);

            // Fallback: if spawned without SummonerWeaponItem (e.g. Curio/Set bonus), check any matching SummonerWeaponItem tags
            if (out.isEmpty()) {
                List<Item> matchingWeapons = getWeaponLookup().get(entityType);
                if (matchingWeapons != null) {
                    for (Item item : matchingWeapons) {
                        WeaponTypeHelper.addItemTags(new ItemStack(item), out);
                    }
                }
            }
        }
    }

    private static Map<AttachmentEntityType<?>, List<Item>> getWeaponLookup() {
        Map<AttachmentEntityType<?>, List<Item>> map = weaponByEntityType;
        if (map != null) {
            return map;
        }
        Map<AttachmentEntityType<?>, List<Item>> built = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof SummonerWeaponItem<?> summonerItem) {
                try {
                    AttachmentEntityType<?> type = summonerItem.getEntityType();
                    if (type != null) {
                        built.computeIfAbsent(type, k -> new ArrayList<>()).add(item);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        weaponByEntityType = built;
        return built;
    }
}
