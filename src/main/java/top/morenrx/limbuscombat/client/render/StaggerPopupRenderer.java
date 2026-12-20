package top.morenrx.limbuscombat.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import top.morenrx.limbuscombat.client.StaggerPopupStore;
import top.morenrx.limbuscombat.compat.neat.NeatCompat;
import top.morenrx.limbuscombat.helper.StaggerHelper;
import top.morenrx.limbuscombat.init.LCCompat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public final class StaggerPopupRenderer {
    private static final int STAGGER_YELLOW_RGB = 0x00FFEA00;
    private static final int SHADOW_RGB = 0x002B2300;
    private static final double MAX_RENDER_DIST_SQR = 64.0D * 64.0D;

    // Default height above EntityAttachment.NAME_TAG when Neat is not installed.
    private static final double DEFAULT_OVERHEAD_OFFSET = 0.75D;

    private static final float BASE_TEXT_SCALE = 0.024F;
    // Caps apparent angular size at close range so glyphs stay crisp instead of blowing up.
    private static final float MAX_ANGULAR_SCALE = 0.0068F;
    private static final float SCALE_GROW_TICKS = 4.0F;
    private static final float SCALE_SETTLE_TICKS = 9.0F;
    private static final float POP_RISE_TICKS = 7.0F;
    private static final double POP_RISE_DISTANCE = 0.14D;
    private static final float SHADOW_PIXEL_OFFSET = 0.85F;

    private record PreparedIndicator(
            MutableComponent text,
            Matrix4f pose,
            float textX,
            float textY,
            int shadowColor,
            int mainColor,
            double distSqr
    ) {
    }

    private StaggerPopupRenderer() {
    }

    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) {
            return;
        }
        ClientLevel level = mc.level;
        if (level == null) {
            StaggerPopupStore.clear();
            return;
        }
        if (StaggerPopupStore.entries().isEmpty()) {
            return;
        }

        Iterator<StaggerPopupStore.Entry> it = StaggerPopupStore.entries().values().iterator();
        while (it.hasNext()) {
            StaggerPopupStore.Entry entry = it.next();
            Entity entity = level.getEntity(entry.entityId);
            if (!(entity instanceof LivingEntity living)
                    || !living.isAlive()
                    || StaggerHelper.getStaggerAmplifier(living) < 0) {
                it.remove();
                continue;
            }
            if (entry.ageTicks < StaggerPopupStore.MAX_TRACKED_AGE_TICKS) {
                entry.ageTicks++;
            }
        }
    }

    public static float computePopScale(float totalAge) {
        if (totalAge < SCALE_GROW_TICKS) {
            float t = Mth.clamp(totalAge / SCALE_GROW_TICKS, 0.0F, 1.0F);
            float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
            return Mth.lerp(eased, 0.65F, 1.15F);
        }
        if (totalAge < SCALE_SETTLE_TICKS) {
            float t = Mth.clamp((totalAge - SCALE_GROW_TICKS) / (SCALE_SETTLE_TICKS - SCALE_GROW_TICKS), 0.0F, 1.0F);
            float eased = 1.0F - (1.0F - t) * (1.0F - t);
            return Mth.lerp(eased, 1.15F, 1.0F);
        }
        return 1.0F;
    }

    public static double computePopRiseOffset(float totalAge) {
        if (totalAge >= POP_RISE_TICKS) {
            return 0.0D;
        }
        float t = Mth.clamp(totalAge / POP_RISE_TICKS, 0.0F, 1.0F);
        float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
        return -POP_RISE_DISTANCE * (1.0D - eased);
    }

    private static double getOverheadOffsetAboveNameTag() {
        if (LCCompat.NEAT.getAsBoolean()) {
            return NeatCompat.getStaggerLabelOffsetAboveNameTag();
        }
        return DEFAULT_OVERHEAD_OFFSET;
    }

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 camPos = event.getCamera().getPosition();
        Quaternionf camRot = mc.getEntityRenderDispatcher().cameraOrientation();
        Matrix4f modelView = event.getModelViewMatrix();
        Font font = mc.font;
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        Entity cameraEntity = mc.getCameraEntity();
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        double overheadOffset = getOverheadOffsetAboveNameTag();

        List<PreparedIndicator> prepared = new ArrayList<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living)
                    || living instanceof ArmorStand
                    || !living.isAlive()) {
                continue;
            }
            if (firstPerson && living == cameraEntity) {
                continue;
            }

            int amplifier = StaggerHelper.getStaggerAmplifier(living);
            if (amplifier < 0) {
                continue;
            }

            StaggerPopupStore.Entry anim = StaggerPopupStore.getOrCreate(living.getId(), amplifier);
            float totalAge = anim.ageTicks + partialTick;

            double ex = Mth.lerp(partialTick, living.xo, living.getX());
            double ey = Mth.lerp(partialTick, living.yo, living.getY());
            double ez = Mth.lerp(partialTick, living.zo, living.getZ());

            Vec3 nameTag = living.getAttachments().getNullable(
                    EntityAttachment.NAME_TAG,
                    0,
                    living.getViewYRot(partialTick)
            );
            Vec3 headAnchor = nameTag != null
                    ? new Vec3(ex + nameTag.x, ey + nameTag.y, ez + nameTag.z)
                    : new Vec3(ex, ey + living.getBbHeight(), ez);

            double renderY = headAnchor.y + overheadOffset + computePopRiseOffset(totalAge);
            Vec3 renderPos = new Vec3(headAnchor.x, renderY, headAnchor.z);

            double renderDistSqr = renderPos.distanceToSqr(camPos);
            if (renderDistSqr > MAX_RENDER_DIST_SQR) {
                continue;
            }

            if (isOccludedByBlocks(level, camPos, renderPos, headAnchor)) {
                continue;
            }

            double renderDist = Math.sqrt(renderDistSqr);
            float baseScale = Math.min(BASE_TEXT_SCALE, (float) (renderDist * MAX_ANGULAR_SCALE));
            float scale = baseScale * computePopScale(totalAge);

            MutableComponent text = Component.translatable("limbus_combat.popup.stagger");
            if (amplifier > 0) {
                text.append("+".repeat(amplifier));
            }

            // At AFTER_LEVEL, RenderSystem's modelView stack is identity, so start from event.getModelViewMatrix().
            Matrix4f pose = new Matrix4f(modelView)
                    .translate(
                            (float) (renderPos.x - camPos.x),
                            (float) (renderPos.y - camPos.y),
                            (float) (renderPos.z - camPos.z)
                    )
                    .rotate(camRot)
                    .scale(scale, -scale, scale);

            float textX = -font.width(text) / 2.0F;
            float textY = -font.lineHeight / 2.0F;

            int shadowColor = (0xD9 << 24) | SHADOW_RGB;
            int mainColor = (0xFF << 24) | STAGGER_YELLOW_RGB;

            prepared.add(new PreparedIndicator(text, pose, textX, textY, shadowColor, mainColor, renderDistSqr));
        }

        if (prepared.isEmpty()) {
            return;
        }

        // Draw back-to-front, flushing shadow before main text at the exact same Z so sortOnUpload can never invert them.
        if (prepared.size() > 1) {
            prepared.sort(Comparator.comparingDouble(PreparedIndicator::distSqr).reversed());
        }
        for (PreparedIndicator indicator : prepared) {
            font.drawInBatch(
                    indicator.text(),
                    indicator.textX() + SHADOW_PIXEL_OFFSET,
                    indicator.textY() + SHADOW_PIXEL_OFFSET,
                    indicator.shadowColor(),
                    false,
                    indicator.pose(),
                    bufferSource,
                    Font.DisplayMode.SEE_THROUGH,
                    0,
                    LightTexture.FULL_BRIGHT
            );
            bufferSource.endBatch();

            font.drawInBatch(
                    indicator.text(),
                    indicator.textX(),
                    indicator.textY(),
                    indicator.mainColor(),
                    false,
                    indicator.pose(),
                    bufferSource,
                    Font.DisplayMode.SEE_THROUGH,
                    0,
                    LightTexture.FULL_BRIGHT
            );
            bufferSource.endBatch();
        }
    }

    private static boolean isOccludedByBlocks(ClientLevel level, Vec3 camPos, Vec3 renderPos, Vec3 headAnchor) {
        BlockHitResult labelHit = level.clip(new ClipContext(
                camPos,
                renderPos,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                CollisionContext.empty()
        ));
        if (labelHit.getType() == HitResult.Type.MISS) {
            return false;
        }
        BlockHitResult headHit = level.clip(new ClipContext(
                camPos,
                headAnchor,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                CollisionContext.empty()
        ));
        return headHit.getType() != HitResult.Type.MISS;
    }
}
