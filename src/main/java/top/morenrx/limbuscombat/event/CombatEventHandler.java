package top.morenrx.limbuscombat.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.compat.damageinfo.DamageHitTypeContext;
import top.morenrx.limbuscombat.data.EntityStaggerData;
import top.morenrx.limbuscombat.data.PlayerResistanceKnowledge;
import top.morenrx.limbuscombat.helper.BossBarHelper;
import top.morenrx.limbuscombat.helper.ResistanceHelper;
import top.morenrx.limbuscombat.helper.StaggerHelper;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;
import top.morenrx.limbuscombat.init.LCAttachments;
import top.morenrx.limbuscombat.init.LCConfig;
import top.morenrx.limbuscombat.init.LCMobEffects;
import top.morenrx.limbuscombat.network.S2CSyncConfigSnapshotPacket;
import top.morenrx.limbuscombat.network.S2CSyncEntityStaggerPacket;
import top.morenrx.limbuscombat.network.S2CSyncPlayerKnowledgePacket;

import java.util.EnumSet;
import java.util.List;

public class CombatEventHandler {
    public static void init() {
        NeoForge.EVENT_BUS.register(new CombatEventHandler());
    }

    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity living) || living instanceof ArmorStand) {
            return;
        }
        EntityStaggerData data = living.getData(LCAttachments.ENTITY_STAGGER_DATA);
        if (!data.isInitializedAttributes()) {
            for (PhysicalAttackType type : PhysicalAttackType.values()) {
                AttributeInstance attr = living.getAttribute(type.getResistanceAttribute());
                if (attr != null) {
                    attr.setBaseValue(LCConfig.INSTANCE.getDefaultResistance(living.getType(), type));
                }
            }
            data.setInitializedAttributes(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || target instanceof ArmorStand) {
            return;
        }

        EnumSet<PhysicalAttackType> weaponTypes = WeaponTypeHelper.getAttackTypes(event.getSource());
        if (weaponTypes.isEmpty()) {
            return;
        }

        PhysicalAttackType primaryType = ResistanceHelper.selectBestType(target, weaponTypes);
        DamageHitTypeContext.recordPreHit(target, event.getSource(), primaryType);
        double resistance = ResistanceHelper.getEffectiveResistance(target, primaryType);
        double resMult = ResistanceHelper.toWikiDamageMultiplier(resistance);

        double flatBonus = 0.0D;
        double multDeltaSum = 0.0D;
        WeaponTypeHelper.AttackerContext ctx = WeaponTypeHelper.resolveAttackerContext(event.getSource());
        for (LivingEntity attacker : ctx.bonusSources()) {
            for (PhysicalAttackType type : weaponTypes) {
                flatBonus += attacker.getAttributeValue(type.getBonusAttribute());
                multDeltaSum += (attacker.getAttributeValue(type.getMultiplierAttribute()) - 1.0D);
            }
        }
        double atkMult = Math.max(0.0D, 1.0D + multDeltaSum);

        float baseDamage = event.getNewDamage();
        float finalDamage = Math.max(0.0F, (float) ((baseDamage + flatBonus) * resMult * atkMult));
        event.setNewDamage(finalDamage);
    }

    @SubscribeEvent
    public void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || target instanceof ArmorStand) {
            return;
        }

        if (event.getNewDamage() <= 0.0F) {
            return;
        }

        WeaponTypeHelper.AttackerContext ctx = WeaponTypeHelper.resolveAttackerContext(event.getSource());
        ServerPlayer knowledgePlayer = ctx.knowledgeRecipient();
        if (knowledgePlayer != null) {
            EnumSet<PhysicalAttackType> weaponTypes = WeaponTypeHelper.getAttackTypes(event.getSource());
            if (!weaponTypes.isEmpty()) {
                EnumSet<PhysicalAttackType> toUnlock = LCConfig.INSTANCE.unlockAllWeaponTags.get()
                        ? weaponTypes
                        : EnumSet.of(ResistanceHelper.selectBestType(target, weaponTypes));
                PlayerResistanceKnowledge knowledge = knowledgePlayer.getData(LCAttachments.PLAYER_KNOWLEDGE);
                if (knowledge.unlock(target.getType(), toUnlock)) {
                    PacketDistributor.sendToPlayer(knowledgePlayer, new S2CSyncPlayerKnowledgePacket(knowledge.getRawMap()));
                }
            }
        }

        if (target.isAlive() && StaggerHelper.canStagger(target)) {
            List<Float> thresholds = StaggerHelper.resolveAllThresholds(target);
            if (!thresholds.isEmpty()) {
                EntityStaggerData staggerData = target.getData(LCAttachments.ENTITY_STAGGER_DATA);
                float currentHealth = target.getHealth();
                int newlyCrossed = 0;

                for (int i = 0; i < thresholds.size(); i++) {
                    if (!staggerData.isBroken(i) && currentHealth <= thresholds.get(i)) {
                        staggerData.markBroken(i);
                        newlyCrossed++;
                    }
                }

                if (newlyCrossed > 0) {
                    int existingAmp = StaggerHelper.getStaggerAmplifier(target);
                    int newAmp = existingAmp >= 0
                            ? Math.min(31, existingAmp + newlyCrossed)
                            : Math.min(31, newlyCrossed - 1);

                    StaggerHelper.applyStagger(target, LCConfig.INSTANCE.getStaggerDurationTicks(), newAmp);

                    target.level().playSound(
                            null,
                            target.getX(),
                            target.getY(),
                            target.getZ(),
                            SoundEvents.GLASS_BREAK,
                            SoundSource.HOSTILE,
                            0.8F,
                            0.75F
                    );

                    BossBarHelper.syncBossBarThresholds(target, true);
                }
            }

            if (StaggerHelper.isStaggered(target)) {
                BossBarHelper.updateBossEventProgress(target);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDamagePostCleanup(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!target.level().isClientSide()) {
            DamageHitTypeContext.clearPostHit(target, event.getSource());
        }
    }

    @SubscribeEvent
    public void onEntityTickPost(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity living) || living instanceof ArmorStand) {
            return;
        }

        EntityStaggerData data = living.getData(LCAttachments.ENTITY_STAGGER_DATA);

        if (living.level().isClientSide()) {
            if (data.getStaggerRemainingTicks() > 0) {
                data.setStaggerRemainingTicks(data.getStaggerRemainingTicks() - 1);
            }
            return;
        }

        boolean wasDataStaggered = data.isStaggered();
        if (wasDataStaggered) {
            data.setStaggerRemainingTicks(data.getStaggerRemainingTicks() - 1);
        }

        boolean nowStaggered = StaggerHelper.isStaggered(living);
        if (nowStaggered) {
            StaggerHelper.freezeEntity(living, data);
            BossBarHelper.updateBossEventProgress(living);
        } else {
            if (data.wasAiDisabledByStagger()) {
                StaggerHelper.unfreezeIfNeeded(living, data);
            }
            if (wasDataStaggered) {
                data.clearStaggerState();
                StaggerHelper.syncStaggerData(living, data);
            }
        }

        // Periodically sync boss bar stagger thresholds to players viewing this entity's ServerBossEvent
        if (living.tickCount % 10 == 0 && StaggerHelper.canStagger(living)) {
            BossBarHelper.syncBossBarThresholds(living, false);
        }
    }

    @SubscribeEvent
    public void onMobEffectExpired(MobEffectEvent.Expired event) {
        handleStaggerEffectEnded(event.getEntity(), event.getEffectInstance(), false);
    }

    @SubscribeEvent
    public void onMobEffectRemoved(MobEffectEvent.Remove event) {
        handleStaggerEffectEnded(event.getEntity(), event.getEffectInstance(), true);
    }

    private static void handleStaggerEffectEnded(LivingEntity entity, MobEffectInstance instance, boolean explicitRemoval) {
        if (entity.level().isClientSide() || instance == null || !instance.is(LCMobEffects.STAGGER)) {
            return;
        }
        EntityStaggerData data = entity.getData(LCAttachments.ENTITY_STAGGER_DATA);
        if (explicitRemoval || !data.isStaggered()) {
            data.clearStaggerState();
            StaggerHelper.unfreezeIfNeeded(entity, data);
            StaggerHelper.syncStaggerData(entity, data);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, S2CSyncConfigSnapshotPacket.fromConfig());
            PlayerResistanceKnowledge knowledge = player.getData(LCAttachments.PLAYER_KNOWLEDGE);
            PacketDistributor.sendToPlayer(player, new S2CSyncPlayerKnowledgePacket(knowledge.getRawMap()));
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerResistanceKnowledge knowledge = player.getData(LCAttachments.PLAYER_KNOWLEDGE);
            PacketDistributor.sendToPlayer(player, new S2CSyncPlayerKnowledgePacket(knowledge.getRawMap()));
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerResistanceKnowledge knowledge = player.getData(LCAttachments.PLAYER_KNOWLEDGE);
            PacketDistributor.sendToPlayer(player, new S2CSyncPlayerKnowledgePacket(knowledge.getRawMap()));
        }
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity living) {
            EntityStaggerData data = living.getData(LCAttachments.ENTITY_STAGGER_DATA);
            if (data.getBrokenThresholdMask() != 0 || data.isStaggered()) {
                PacketDistributor.sendToPlayer(
                        player,
                        new S2CSyncEntityStaggerPacket(
                                living.getId(),
                                data.getBrokenThresholdMask(),
                                data.getStaggerRemainingTicks(),
                                data.getStaggerAmplifier()
                        )
                );
            }
            BossBarHelper.syncBossBarThresholds(living, true);
        }
    }
}
