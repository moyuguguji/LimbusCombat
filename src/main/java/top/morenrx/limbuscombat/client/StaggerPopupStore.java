package top.morenrx.limbuscombat.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-safe holder for client-side stagger indicator pop-in animation states.
 * Intentionally contains no net.minecraft.client.* imports so S2C packet registration
 * remains safe on dedicated servers.
 */
public final class StaggerPopupStore {
    public static final int MAX_TRACKED_AGE_TICKS = 1000;

    public static final class Entry {
        public final int entityId;
        public volatile int amplifier;
        public int ageTicks;

        public Entry(int entityId, int amplifier) {
            this.entityId = entityId;
            this.amplifier = Math.max(0, amplifier);
            this.ageTicks = 0;
        }
    }

    private static final Map<Integer, Entry> ENTRIES = new ConcurrentHashMap<>();

    private StaggerPopupStore() {
    }

    public static void spawn(int entityId, int amplifier, double x, double y, double z) {
        ENTRIES.put(entityId, new Entry(entityId, amplifier));
    }

    public static Entry getOrCreate(int entityId, int amplifier) {
        int clampedAmp = Math.max(0, amplifier);
        Entry existing = ENTRIES.get(entityId);
        if (existing == null || existing.amplifier != clampedAmp) {
            Entry fresh = new Entry(entityId, clampedAmp);
            ENTRIES.put(entityId, fresh);
            return fresh;
        }
        return existing;
    }

    public static Map<Integer, Entry> entries() {
        return ENTRIES;
    }

    public static void clear() {
        ENTRIES.clear();
    }
}
