package top.morenrx.limbuscombat.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import top.morenrx.limbuscombat.LimbusCombat;
import top.morenrx.limbuscombat.api.PhysicalAttackType;
import top.morenrx.limbuscombat.compat.damageinfo.DamageHitTypeContext;
import top.morenrx.limbuscombat.data.PlayerResistanceKnowledge;
import top.morenrx.limbuscombat.helper.ResistanceHelper;
import top.morenrx.limbuscombat.helper.StaggerHelper;
import top.morenrx.limbuscombat.helper.WeaponTypeHelper;
import top.morenrx.limbuscombat.init.LCAttributes;
import top.morenrx.limbuscombat.init.LCConfig;
import top.morenrx.limbuscombat.init.LCMobEffects;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

@GameTestHolder(LimbusCombat.MODID)
@PrefixGameTestTemplate(false)
public class LCGameTests {

    @GameTest(template = "empty")
    public static void testDefaultWeaponTags(GameTestHelper helper) {
        EnumSet<PhysicalAttackType> sword = EnumSet.noneOf(PhysicalAttackType.class);
        WeaponTypeHelper.addItemTags(new ItemStack(Items.DIAMOND_SWORD), sword);
        helper.assertTrue(sword.equals(EnumSet.of(PhysicalAttackType.SLASH)), "Diamond sword should be SLASH, got " + sword);

        EnumSet<PhysicalAttackType> trident = EnumSet.noneOf(PhysicalAttackType.class);
        WeaponTypeHelper.addItemTags(new ItemStack(Items.TRIDENT), trident);
        helper.assertTrue(trident.equals(EnumSet.of(PhysicalAttackType.PIERCE)), "Trident should be PIERCE, got " + trident);

        EnumSet<PhysicalAttackType> arrowItem = EnumSet.noneOf(PhysicalAttackType.class);
        WeaponTypeHelper.addItemTags(new ItemStack(Items.ARROW), arrowItem);
        helper.assertTrue(arrowItem.equals(EnumSet.of(PhysicalAttackType.PIERCE)), "Arrow should be PIERCE, got " + arrowItem);

        EnumSet<PhysicalAttackType> mace = EnumSet.noneOf(PhysicalAttackType.class);
        WeaponTypeHelper.addItemTags(new ItemStack(Items.MACE), mace);
        helper.assertTrue(mace.equals(EnumSet.of(PhysicalAttackType.BLUNT)), "Mace should be BLUNT, got " + mace);

        Zombie shooter = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 2));
        Arrow arrow = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), null);
        EnumSet<PhysicalAttackType> projTypes = WeaponTypeHelper.getAttackTypes(helper.getLevel().damageSources().arrow(arrow, shooter));
        helper.assertTrue(projTypes.contains(PhysicalAttackType.PIERCE), "Arrow projectile should include PIERCE, got " + projTypes);

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testWikiResistanceFormula(GameTestHelper helper) {
        helper.assertTrue(Math.abs(ResistanceHelper.toWikiDamageMultiplier(1.5D) - 1.5D) < 1e-6, "1.5 res -> 1.5x");
        helper.assertTrue(Math.abs(ResistanceHelper.toWikiDamageMultiplier(1.0D) - 1.0D) < 1e-6, "1.0 res -> 1.0x");
        helper.assertTrue(Math.abs(ResistanceHelper.toWikiDamageMultiplier(0.5D) - 0.75D) < 1e-6, "0.5 res -> 0.75x");
        helper.assertTrue(Math.abs(ResistanceHelper.toWikiDamageMultiplier(0.0D) - 0.5D) < 1e-6, "0.0 res -> 0.5x");

        Zombie attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        attacker.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));

        Zombie resistant = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 2));
        Objects.requireNonNull(resistant.getAttribute(Attributes.ARMOR)).setBaseValue(0.0D);
        Objects.requireNonNull(resistant.getAttribute(LCAttributes.SLASH_RESISTANCE)).setBaseValue(0.5D);

        Zombie weak = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 2));
        Objects.requireNonNull(weak.getAttribute(Attributes.ARMOR)).setBaseValue(0.0D);
        Objects.requireNonNull(weak.getAttribute(LCAttributes.SLASH_RESISTANCE)).setBaseValue(1.5D);

        DamageSource slashSrc = helper.getLevel().damageSources().mobAttack(attacker);
        resistant.hurt(slashSrc, 10.0F);
        weak.hurt(slashSrc, 10.0F);

        helper.assertTrue(Math.abs(resistant.getHealth() - 12.5F) < 0.05F,
                "0.5 slash resistance should take 7.5 dmg (12.5 HP left), got " + resistant.getHealth());
        helper.assertTrue(Math.abs(weak.getHealth() - 5.0F) < 0.05F,
                "1.5 slash resistance should take 15.0 dmg (5.0 HP left), got " + weak.getHealth());

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testMultiTypeWeaponAndBuffStacking(GameTestHelper helper) {
        Zombie attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        Objects.requireNonNull(attacker.getAttribute(LCAttributes.SLASH_DAMAGE_BONUS)).setBaseValue(1.0D);

        Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 3));
        Objects.requireNonNull(target.getAttribute(Attributes.ARMOR)).setBaseValue(0.0D);
        Objects.requireNonNull(target.getAttribute(LCAttributes.SLASH_RESISTANCE)).setBaseValue(0.5D);
        Objects.requireNonNull(target.getAttribute(LCAttributes.PIERCE_RESISTANCE)).setBaseValue(1.0D);

        Arrow hybridProjectile = new Arrow(helper.getLevel(), attacker, new ItemStack(Items.ARROW), new ItemStack(Items.DIAMOND_SWORD));
        DamageSource hybridSrc = helper.getLevel().damageSources().arrow(hybridProjectile, attacker);

        EnumSet<PhysicalAttackType> types = WeaponTypeHelper.getAttackTypes(hybridSrc);
        helper.assertTrue(types.contains(PhysicalAttackType.SLASH) && types.contains(PhysicalAttackType.PIERCE),
                "Hybrid source should contain SLASH and PIERCE, got " + types);

        target.hurt(hybridSrc, 10.0F);
        helper.assertTrue(Math.abs(target.getHealth() - 9.0F) < 0.05F,
                "Expected 9.0 HP left from (10+1)*1.0, got " + target.getHealth());

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testStaggerThresholdsAndNoAi(GameTestHelper helper) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 2));
        zombie.setNoAi(false);

        Zombie attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        attacker.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));

        zombie.hurt(helper.getLevel().damageSources().mobAttack(attacker), 12.0F);
        helper.assertTrue(StaggerHelper.isStaggered(zombie), "Zombie should be staggered");
        helper.assertTrue(zombie.hasEffect(LCMobEffects.STAGGER), "Zombie should have STAGGER effect");
        helper.assertTrue(zombie.isNoAi(), "Zombie should be NoAI while staggered");
        helper.assertTrue(Math.abs(ResistanceHelper.getEffectiveResistance(zombie, PhysicalAttackType.SLASH) - 2.0D) < 1e-6,
                "Stagger I should set resistance to 2.0");

        zombie.removeEffect(LCMobEffects.STAGGER);
        helper.assertTrue(!zombie.isNoAi(), "Zombie NoAI should be restored after STAGGER removed");

        Zombie statue = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 2));
        statue.setNoAi(true);
        statue.addEffect(new MobEffectInstance(LCMobEffects.STAGGER, 40, 1));
        helper.assertTrue(Math.abs(ResistanceHelper.getEffectiveResistance(statue, PhysicalAttackType.BLUNT) - 2.5D) < 1e-6,
                "Stagger+ (amp 1) should set resistance to 2.5");
        statue.removeEffect(LCMobEffects.STAGGER);
        helper.assertTrue(statue.isNoAi(), "Pre-existing NoAI=true mob must stay NoAI=true after STAGGER");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testWitherStaggerBypassesDebuffImmunity(GameTestHelper helper) {
        WitherBoss wither = helper.spawn(EntityType.WITHER, new BlockPos(2, 1, 2));
        wither.setInvulnerableTicks(0);
        wither.setNoAi(false);
        Objects.requireNonNull(wither.getAttribute(Attributes.ARMOR)).setBaseValue(0.0D);

        // Use a non-undead attacker (Wither is immune to damage from WITHER_FRIENDS like Zombie)
        Player attacker = helper.makeMockPlayer(GameType.SURVIVAL);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        Zombie decoyTarget = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        wither.setAlternativeTarget(0, decoyTarget.getId());

        // Wither has 300 HP; default 50% threshold = 150 HP. Deal 160 damage => 140 HP <= 150 HP => Stagger!
        boolean hurt = wither.hurt(helper.getLevel().damageSources().playerAttack(attacker), 160.0F);
        helper.assertTrue(hurt, "Wither should accept damage from playerAttack");

        helper.assertTrue(StaggerHelper.isStaggered(wither), "Wither must enter Stagger despite debuff immunity");
        helper.assertTrue(wither.hasEffect(LCMobEffects.STAGGER), "Wither should receive STAGGER effect via bypass");
        helper.assertTrue(wither.isNoAi(), "Wither should be NoAI while staggered");
        helper.assertTrue(wither.getAlternativeTarget(0) == 0, "Wither alternative target 0 should be cleared during stagger");
        helper.assertTrue(Math.abs(ResistanceHelper.getEffectiveResistance(wither, PhysicalAttackType.SLASH) - 2.0D) < 1e-6,
                "Staggered Wither should have 2.0 physical resistance");

        wither.removeEffect(LCMobEffects.STAGGER);
        helper.assertTrue(!wither.isNoAi(), "Wither NoAI should be restored after STAGGER removed");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testOwnableSummonInheritsOwnerBonus(GameTestHelper helper) {
        Zombie owner = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(0, 1, 0));
        Objects.requireNonNull(owner.getAttribute(LCAttributes.SLASH_DAMAGE_BONUS)).setBaseValue(2.0D);

        Vex vex = helper.spawnWithNoFreeWill(EntityType.VEX, new BlockPos(1, 1, 1));
        vex.setOwner(owner);
        vex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));

        Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 3));
        Objects.requireNonNull(target.getAttribute(Attributes.ARMOR)).setBaseValue(0.0D);

        // Vex holds sword (SLASH) and is owned by owner (+2 SLASH bonus) => 8 + 2 = 10 damage => 10 HP left
        target.hurt(helper.getLevel().damageSources().mobAttack(vex), 8.0F);
        helper.assertTrue(Math.abs(target.getHealth() - 10.0F) < 0.05F,
                "Summon should inherit owner's +2 slash bonus (expected 10.0 HP left, got " + target.getHealth() + ")");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testResistanceKnowledgeUnlock(GameTestHelper helper) {
        PlayerResistanceKnowledge knowledge = new PlayerResistanceKnowledge();
        helper.assertTrue(!knowledge.isUnlocked(EntityType.ZOMBIE, PhysicalAttackType.SLASH), "Initially locked");
        helper.assertTrue(!knowledge.isUnlocked(EntityType.ZOMBIE, PhysicalAttackType.PIERCE), "Initially locked");

        boolean changed = knowledge.unlock(EntityType.ZOMBIE, EnumSet.of(PhysicalAttackType.SLASH));
        helper.assertTrue(changed, "First unlock should report changed=true");
        helper.assertTrue(knowledge.isUnlocked(EntityType.ZOMBIE, PhysicalAttackType.SLASH), "SLASH should be unlocked");
        helper.assertTrue(!knowledge.isUnlocked(EntityType.ZOMBIE, PhysicalAttackType.PIERCE), "PIERCE should stay locked");

        boolean changedAgain = knowledge.unlock(EntityType.ZOMBIE, EnumSet.of(PhysicalAttackType.SLASH));
        helper.assertTrue(!changedAgain, "Duplicate unlock should report changed=false");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testRangedAndToolDefaultTags(GameTestHelper helper) {
        helper.assertTrue(
                WeaponTypeHelper.getItemDisplayAttackTypes(new ItemStack(Items.DIAMOND_AXE)).equals(EnumSet.of(PhysicalAttackType.SLASH)),
                "Axe should be SLASH"
        );
        helper.assertTrue(
                WeaponTypeHelper.getItemDisplayAttackTypes(new ItemStack(Items.DIAMOND_HOE)).equals(EnumSet.of(PhysicalAttackType.SLASH)),
                "Hoe should be SLASH"
        );
        helper.assertTrue(
                WeaponTypeHelper.getItemDisplayAttackTypes(new ItemStack(Items.SHEARS)).equals(EnumSet.of(PhysicalAttackType.SLASH)),
                "Shears should be SLASH"
        );
        helper.assertTrue(
                WeaponTypeHelper.getItemDisplayAttackTypes(new ItemStack(Items.BOW)).equals(EnumSet.of(PhysicalAttackType.PIERCE)),
                "Bow should be PIERCE"
        );
        helper.assertTrue(
                WeaponTypeHelper.getItemDisplayAttackTypes(new ItemStack(Items.CROSSBOW)).equals(EnumSet.of(PhysicalAttackType.PIERCE)),
                "Crossbow should be PIERCE"
        );
        helper.assertTrue(
                WeaponTypeHelper.getItemDisplayAttackTypes(new ItemStack(Items.DIAMOND_PICKAXE)).equals(EnumSet.of(PhysicalAttackType.PIERCE)),
                "Pickaxe should be PIERCE"
        );
        helper.assertTrue(
                WeaponTypeHelper.getItemDisplayAttackTypes(new ItemStack(Items.DIAMOND_SHOVEL)).equals(EnumSet.of(PhysicalAttackType.BLUNT)),
                "Shovel should be BLUNT"
        );

        Zombie shooter = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 3));
        Objects.requireNonNull(target.getAttribute(Attributes.ARMOR)).setBaseValue(0.0D);
        Objects.requireNonNull(target.getAttribute(LCAttributes.PIERCE_RESISTANCE)).setBaseValue(2.0D);

        Arrow bowArrow = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
        DamageSource bowSrc = helper.getLevel().damageSources().arrow(bowArrow, shooter);
        helper.assertTrue(WeaponTypeHelper.getAttackTypes(bowSrc).equals(EnumSet.of(PhysicalAttackType.PIERCE)),
                "Bow arrow should resolve to PIERCE");

        target.hurt(bowSrc, 6.0F);
        helper.assertTrue(Math.abs(target.getHealth() - 8.0F) < 0.05F,
                "6.0 arrow damage vs 2.0 Pierce resistance should deal 12.0 (8.0 HP left), got " + target.getHealth());

        // Verify DamageInfo suffix encoding stays a valid ResourceLocation and round-trips cleanly
        for (PhysicalAttackType type : PhysicalAttackType.values()) {
            String encoded = DamageHitTypeContext.encodeDamageType("minecraft:player_attack", type);
            helper.assertTrue(ResourceLocation.tryParse(encoded) != null, "Encoded damageType must be valid ResourceLocation: " + encoded);
            helper.assertTrue(DamageHitTypeContext.extractAttackType(encoded) == type, "Extracted type mismatch for " + encoded);
            helper.assertTrue("minecraft:player_attack".equals(DamageHitTypeContext.stripAttackTypeSuffix(encoded)),
                    "Stripped type mismatch for " + encoded);
        }

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void testMultiStageStaggerProgression(GameTestHelper helper) {
        List<String> previous = new ArrayList<>(LCConfig.INSTANCE.entityStaggerThresholds.get());
        try {
            LCConfig.INSTANCE.entityStaggerThresholds.set(List.of("minecraft:iron_golem=80%,60%,40%,20%,10%"));
            LCConfig.INSTANCE.rebuildCache();

            IronGolem golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(2, 1, 2));
            golem.setNoAi(false);
            Objects.requireNonNull(golem.getAttribute(Attributes.ARMOR)).setBaseValue(0.0D);

            Zombie attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
            attacker.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            DamageSource src = helper.getLevel().damageSources().mobAttack(attacker);

            // 100 -> 75 HP (crosses 80%) => amp 0 ("陷入混乱")
            golem.hurt(src, 25.0F);
            helper.assertTrue(StaggerHelper.getStaggerAmplifier(golem) == 0,
                    "1st stagger bar should set amp=0, got " + StaggerHelper.getStaggerAmplifier(golem));

            // Crosses 60% while staggered (2.0x res => 10 dmg -> 20 dmg => 55 HP) => amp 1 ("陷入混乱+")
            golem.invulnerableTime = 0;
            golem.hurt(src, 10.0F);
            helper.assertTrue(StaggerHelper.getStaggerAmplifier(golem) == 1,
                    "2nd stagger bar while staggered should set amp=1, got " + StaggerHelper.getStaggerAmplifier(golem));

            // Crosses 40% while staggered (2.5x res => 8 dmg -> 20 dmg => 35 HP) => amp 2 ("陷入混乱++")
            golem.invulnerableTime = 0;
            golem.hurt(src, 8.0F);
            helper.assertTrue(StaggerHelper.getStaggerAmplifier(golem) == 2,
                    "3rd stagger bar while staggered should set amp=2, got " + StaggerHelper.getStaggerAmplifier(golem));

            // Crosses 20% while staggered (3.0x res => 6 dmg -> 18 dmg => 17 HP) => amp 3 ("陷入混乱+++")
            golem.invulnerableTime = 0;
            golem.hurt(src, 6.0F);
            helper.assertTrue(StaggerHelper.getStaggerAmplifier(golem) == 3,
                    "4th stagger bar while staggered should set amp=3, got " + StaggerHelper.getStaggerAmplifier(golem));
            helper.assertTrue(Math.abs(ResistanceHelper.getEffectiveResistance(golem, PhysicalAttackType.SLASH) - 3.0D) < 1e-6,
                    "Stagger amp=3 should still use 3.0x multiplier");

            // Recover from stagger, then cross 10% => resets to amp 0 ("陷入混乱")
            golem.removeEffect(LCMobEffects.STAGGER);
            helper.assertTrue(!StaggerHelper.isStaggered(golem), "Golem should recover after STAGGER removed");
            golem.invulnerableTime = 0;
            golem.hurt(src, 9.0F);
            helper.assertTrue(StaggerHelper.getStaggerAmplifier(golem) == 0,
                    "Stagger after recovery should reset to amp=0, got " + StaggerHelper.getStaggerAmplifier(golem));
        } finally {
            LCConfig.INSTANCE.entityStaggerThresholds.set(previous);
            LCConfig.INSTANCE.rebuildCache();
        }

        helper.succeed();
    }
}
