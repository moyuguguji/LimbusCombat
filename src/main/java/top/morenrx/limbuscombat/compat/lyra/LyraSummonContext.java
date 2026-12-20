package top.morenrx.limbuscombat.compat.lyra;

import top.morenrx.limbuscombat.api.PhysicalAttackType;

import java.util.EnumSet;

public final class LyraSummonContext {
    public static final ThreadLocal<EnumSet<PhysicalAttackType>> ACTIVE_SUMMON_TYPES = new ThreadLocal<>();

    private LyraSummonContext() {
    }
}
