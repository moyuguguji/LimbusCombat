package top.morenrx.limbuscombat.helper;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.neoforged.neoforge.network.PacketDistributor;
import top.morenrx.limbuscombat.data.EntityStaggerData;
import top.morenrx.limbuscombat.init.LCAttachments;
import top.morenrx.limbuscombat.network.S2CSyncBossBarThresholdsPacket;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class BossBarHelper {
    private static final Map<Class<?>, List<Field>> BOSS_EVENT_FIELD_CACHE = new ConcurrentHashMap<>();
    private static volatile Field dragonFightEventField;
    private static volatile boolean dragonFightFieldResolved = false;

    private BossBarHelper() {
    }

    public static List<ServerBossEvent> getBossEvents(LivingEntity entity) {
        List<ServerBossEvent> result = null;

        List<Field> fields = BOSS_EVENT_FIELD_CACHE.computeIfAbsent(entity.getClass(), BossBarHelper::scanBossEventFields);
        if (!fields.isEmpty()) {
            result = new ArrayList<>(fields.size());
            for (Field field : fields) {
                try {
                    if (field.get(entity) instanceof ServerBossEvent bossEvent) {
                        result.add(bossEvent);
                    }
                } catch (IllegalAccessException ignored) {
                }
            }
        }

        if (entity instanceof EnderDragon dragon) {
            EndDragonFight fight = dragon.getDragonFight();
            if (fight != null) {
                ServerBossEvent dragonEvent = getDragonFightEvent(fight);
                if (dragonEvent != null) {
                    if (result == null) {
                        result = new ArrayList<>(1);
                    }
                    result.add(dragonEvent);
                }
            }
        }

        return result == null ? List.of() : result;
    }

    public static void updateBossEventProgress(LivingEntity entity) {
        List<ServerBossEvent> events = getBossEvents(entity);
        if (events.isEmpty()) {
            return;
        }
        float max = entity.getMaxHealth();
        if (max <= 0.0F) {
            return;
        }
        float progress = Mth.clamp(entity.getHealth() / max, 0.0F, 1.0F);
        for (ServerBossEvent event : events) {
            event.setProgress(progress);
        }
    }

    public static void syncBossBarThresholds(LivingEntity entity, boolean force) {
        List<ServerBossEvent> events = getBossEvents(entity);
        if (events.isEmpty()) {
            return;
        }
        float[] ratios = StaggerHelper.getActiveThresholdRatios(entity);
        EntityStaggerData data = entity.getData(LCAttachments.ENTITY_STAGGER_DATA);

        int playerHash = 0;
        for (ServerBossEvent event : events) {
            for (ServerPlayer player : event.getPlayers()) {
                playerHash = 31 * playerHash + player.getId();
            }
        }
        int combinedHash = 31 * Arrays.hashCode(ratios) + playerHash;
        if (!force && combinedHash == data.getLastSyncedBossBarHash()) {
            return;
        }
        data.setLastSyncedBossBarHash(combinedHash);

        for (ServerBossEvent event : events) {
            Collection<ServerPlayer> players = event.getPlayers();
            if (players.isEmpty()) {
                continue;
            }
            S2CSyncBossBarThresholdsPacket packet = new S2CSyncBossBarThresholdsPacket(event.getId(), ratios);
            for (ServerPlayer player : players) {
                PacketDistributor.sendToPlayer(player, packet);
            }
        }
    }

    private static List<Field> scanBossEventFields(Class<?> clazz) {
        List<Field> found = new ArrayList<>();
        Class<?> current = clazz;
        while (current != null && current != Entity.class && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (ServerBossEvent.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        found.add(field);
                    } catch (Exception ignored) {
                    }
                }
            }
            current = current.getSuperclass();
        }
        return found.isEmpty() ? List.of() : List.copyOf(found);
    }

    private static ServerBossEvent getDragonFightEvent(EndDragonFight fight) {
        if (!dragonFightFieldResolved) {
            dragonFightFieldResolved = true;
            for (Field field : EndDragonFight.class.getDeclaredFields()) {
                if (ServerBossEvent.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        dragonFightEventField = field;
                        break;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        Field f = dragonFightEventField;
        if (f != null) {
            try {
                if (f.get(fight) instanceof ServerBossEvent event) {
                    return event;
                }
            } catch (IllegalAccessException ignored) {
            }
        }
        return null;
    }
}
