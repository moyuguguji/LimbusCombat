package top.morenrx.limbuscombat.helper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.compat.lyra.LyraCompat;
import top.morenrx.limbuscombat.compat.summoner.SummonerCompat;
import top.morenrx.limbuscombat.init.LCCompat;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public final class WeaponTypeHelper {
    private WeaponTypeHelper() {
    }

    public record AttackerContext(List<LivingEntity> bonusSources, @Nullable ServerPlayer knowledgeRecipient) {
    }

    public static EnumSet<PhysicalAttackType> getItemDisplayAttackTypes(ItemStack stack) {
        EnumSet<PhysicalAttackType> result = EnumSet.noneOf(PhysicalAttackType.class);
        if (stack == null || stack.isEmpty()) {
            return result;
        }
        addItemTags(stack, result);
        if (LCCompat.SUMMONER.getAsBoolean()) {
            SummonerCompat.addScabbardItemTypes(stack, result);
        }
        return result;
    }

    public static EnumSet<PhysicalAttackType> getAttackTypes(DamageSource source) {
        EnumSet<PhysicalAttackType> result = EnumSet.noneOf(PhysicalAttackType.class);
        if (source == null || source.is(DamageTypes.THORNS)) {
            return result;
        }

        if (LCCompat.LYRA.getAsBoolean() && LyraCompat.isLyraDamageSource(source)) {
            LyraCompat.extractAttackTypes(source, result);
            return result;
        }

        if (source.getDirectEntity() instanceof Projectile projectile) {
            for (PhysicalAttackType type : PhysicalAttackType.values()) {
                if (projectile.getType().is(type.getProjectileTag())) {
                    result.add(type);
                }
            }
            if (projectile instanceof AbstractArrow arrow) {
                addItemTags(arrow.getPickupItemStackOrigin(), result);
            } else if (projectile instanceof ItemSupplier supplier) {
                addItemTags(supplier.getItem(), result);
            }
            addItemTags(source.getWeaponItem(), result);
        } else if (source.getDirectEntity() != null && source.getDirectEntity() == source.getEntity()) {
            ItemStack weapon = source.getWeaponItem();
            if ((weapon == null || weapon.isEmpty()) && source.getEntity() instanceof LivingEntity attacker) {
                weapon = attacker.getMainHandItem();
            }
            addItemTags(weapon, result);

            // Also allow entity-based summons (e.g. vanilla OwnableEntity / modded summons) to be tagged via projectile/entity tags
            for (PhysicalAttackType type : PhysicalAttackType.values()) {
                if (source.getDirectEntity().getType().is(type.getProjectileTag())) {
                    result.add(type);
                }
            }
        }

        return result;
    }

    public static AttackerContext resolveAttackerContext(DamageSource source) {
        List<LivingEntity> bonusSources = new ArrayList<>(2);
        ServerPlayer recipient = null;

        if (LCCompat.LYRA.getAsBoolean() && LyraCompat.isLyraDamageSource(source)) {
            LivingEntity owner = LyraCompat.resolveOwner(source);
            if (owner != null) {
                bonusSources.add(owner);
                if (owner instanceof ServerPlayer sp) {
                    recipient = sp;
                }
            }
            return new AttackerContext(bonusSources, recipient);
        }

        if (source.getEntity() instanceof LivingEntity directAttacker) {
            bonusSources.add(directAttacker);
            if (directAttacker instanceof ServerPlayer sp) {
                recipient = sp;
            }
            LivingEntity owner = null;
            if (directAttacker instanceof OwnableEntity ownable) {
                owner = ownable.getOwner();
            } else if (directAttacker instanceof TraceableEntity traceable && traceable.getOwner() instanceof LivingEntity livingOwner) {
                owner = livingOwner;
            }
            if (owner != null && owner != directAttacker) {
                bonusSources.add(owner);
                if (recipient == null && owner instanceof ServerPlayer sp) {
                    recipient = sp;
                }
            }
        }

        return new AttackerContext(bonusSources, recipient);
    }

    public static void addItemTags(ItemStack stack, EnumSet<PhysicalAttackType> target) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        for (PhysicalAttackType type : PhysicalAttackType.values()) {
            if (stack.is(type.getItemTag())) {
                target.add(type);
            }
        }
    }
}
