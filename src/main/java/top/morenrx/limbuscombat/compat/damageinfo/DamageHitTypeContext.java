package top.morenrx.limbuscombat.compat.damageinfo;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.helper.ResistanceHelper;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumSet;
import java.util.Iterator;

/**
 * Server-safe context that preserves the primary PhysicalAttackType resolved in
 * LivingDamageEvent.Pre until LivingDamageEvent.Post (even if Stagger triggers mid-hit),
 * and encodes/decodes the attack type inside a valid ResourceLocation suffix for DamageInfo.
 */
public final class DamageHitTypeContext {
    private static final String TYPE_SUFFIX_MARKER = "/limbus_combat_type/";
    private static final int MAX_STACK_SIZE = 8;

    private record Entry(int entityId, DamageSource source, PhysicalAttackType primaryType) {
    }

    private static final ThreadLocal<Deque<Entry>> RESOLVED_HITS = ThreadLocal.withInitial(ArrayDeque::new);

    private DamageHitTypeContext() {
    }

    public static void recordPreHit(LivingEntity target, DamageSource source, PhysicalAttackType primaryType) {
        Deque<Entry> stack = RESOLVED_HITS.get();
        while (stack.size() >= MAX_STACK_SIZE) {
            stack.removeLast();
        }
        stack.addFirst(new Entry(target.getId(), source, primaryType));
    }

    public static void clearPostHit(LivingEntity target, DamageSource source) {
        Deque<Entry> stack = RESOLVED_HITS.get();
        if (stack.isEmpty()) {
            return;
        }
        int id = target.getId();
        Iterator<Entry> it = stack.iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            if (e.entityId == id && e.source == source) {
                it.remove();
                return;
            }
        }
    }

    @Nullable
    public static PhysicalAttackType resolveForPost(LivingEntity target, DamageSource source) {
        Deque<Entry> stack = RESOLVED_HITS.get();
        int id = target.getId();
        for (Entry e : stack) {
            if (e.entityId == id && e.source == source) {
                return e.primaryType;
            }
        }
        EnumSet<PhysicalAttackType> types = WeaponTypeHelper.getAttackTypes(source);
        if (types.isEmpty()) {
            return null;
        }
        return ResistanceHelper.selectBestType(target, types);
    }

    public static String encodeDamageType(String rawDamageType, @Nullable PhysicalAttackType type) {
        if (rawDamageType == null || type == null) {
            return rawDamageType;
        }
        return rawDamageType + TYPE_SUFFIX_MARKER + type.getSerializedName();
    }

    public static String stripAttackTypeSuffix(String encodedDamageType) {
        if (encodedDamageType == null) {
            return null;
        }
        int idx = encodedDamageType.indexOf(TYPE_SUFFIX_MARKER);
        return idx >= 0 ? encodedDamageType.substring(0, idx) : encodedDamageType;
    }

    @Nullable
    public static PhysicalAttackType extractAttackType(String encodedDamageType) {
        if (encodedDamageType == null) {
            return null;
        }
        int idx = encodedDamageType.indexOf(TYPE_SUFFIX_MARKER);
        if (idx < 0) {
            return null;
        }
        String name = encodedDamageType.substring(idx + TYPE_SUFFIX_MARKER.length());
        for (PhysicalAttackType type : PhysicalAttackType.values()) {
            if (type.getSerializedName().equals(name)) {
                return type;
            }
        }
        return null;
    }
}
