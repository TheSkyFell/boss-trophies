package com.mintmachine.bosstrophies.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.mintmachine.bosstrophies.BossTrophyBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Draws a boss as a little model standing on its trophy, the way a mob spawner shows its mob: a display copy of the
 * entity that never joins the world, scaled so its hitbox's larger side fits the trophy, or smaller if its model
 * reaches far out of the hitbox. Of a boss that is mostly under the ground, only the part above is drawn, or it is
 * lifted out if it isn't much higher than its hitbox. A boss whose renderer fails is left off from then on (logged
 * once) rather than breaking the frame.
 */
final class TrophyFigure {
    private TrophyFigure() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float FIT = 0.62f;
    /** How high and how wide the model itself may be, in blocks: horns and wings can stick out of the hitbox. */
    private static final float MODEL_HEIGHT = 0.95f;
    private static final float MODEL_WIDTH = 1.6f;
    /** A model at most this many times as high as the hitbox belongs above the ground as a whole. */
    private static final float WHOLE = 1.5f;
    /** Bosses move, so their models are measured again after this many milliseconds. */
    private static final long MEASURE_EVERY = 500L;
    private static final float STAND_TOP = BossTrophyBlock.STAND_TOP / 16f;
    private static final Set<EntityType<?>> BROKEN = new HashSet<>();
    private static final Map<EntityType<?>, FigureBounds> BOUNDS = new HashMap<>();
    private static final Map<EntityType<?>, Long> MEASURED = new HashMap<>();

    /** A display entity for this boss in this level (null if it can't be made). */
    @Nullable
    static Entity make(EntityType<?> type, Level level) {
        if (BROKEN.contains(type)) {
            return null;
        }
        try {
            return type.create(level);
        } catch (Throwable t) {
            BROKEN.add(type);
            LOGGER.warn("[Boss Trophies] Can't make a {} to show on its trophy", EntityType.getKey(type), t);
            return null;
        }
    }

    /** The boss on its stand, in block space, facing {@code yRot} (an entity's yaw). */
    static void draw(Entity entity, float yRot, float partialTick, PoseStack ps, MultiBufferSource buffers, int light) {
        if (BROKEN.contains(entity.getType())) {
            return;
        }
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        FigureBounds bounds = measure(entity, partialTick, dispatcher);
        float hitbox = Math.max(entity.getBbWidth(), entity.getBbHeight());
        boolean buried = bounds.depth() > bounds.height();
        boolean lifted = buried && bounds.depth() + bounds.height() <= WHOLE * hitbox;
        float height = bounds.height() + (lifted ? bounds.depth() : 0.0f);
        float scale = Math.min(fit(FIT, hitbox), Math.min(fit(MODEL_HEIGHT, height), fit(MODEL_WIDTH, bounds.width())));
        face(entity, yRot);
        ps.pushPose();
        ps.translate(0.5f, STAND_TOP, 0.5f);
        ps.scale(scale, scale, scale);
        if (lifted) {
            ps.translate(0.0f, bounds.depth(), 0.0f);
        }
        try {
            if (buried && !lifted) {
                AboveGround above = new AboveGround(buffers, ps.last());
                dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0f, partialTick, ps, above, light);
                above.finish();
            } else {
                dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0f, partialTick, ps, buffers, light);
            }
        } catch (Throwable t) {
            BROKEN.add(entity.getType());
            LOGGER.warn(
                    "[Boss Trophies] Can't draw a {} on its trophy; it is left off",
                    EntityType.getKey(entity.getType()),
                    t);
        }
        ps.popPose();
    }

    private static float fit(float room, float size) {
        return size > 0.0f ? room / size : Float.MAX_VALUE;
    }

    /** What the boss's model has reached so far; empty if it can't be measured, then only its hitbox counts. */
    private static FigureBounds measure(Entity entity, float partialTick, EntityRenderDispatcher dispatcher) {
        EntityType<?> type = entity.getType();
        FigureBounds bounds = BOUNDS.computeIfAbsent(type, t -> new FigureBounds());
        long now = Util.getMillis();
        Long before = MEASURED.get(type);
        if (before != null && now - before < MEASURE_EVERY) {
            return bounds;
        }
        MEASURED.put(type, now);
        face(entity, 0.0f);
        try {
            dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0f, partialTick, new PoseStack(), bounds,
                    LightTexture.FULL_BRIGHT);
        } catch (Throwable t) {
            MEASURED.put(type, Long.MAX_VALUE);
            bounds = new FigureBounds();
            BOUNDS.put(type, bounds);
            LOGGER.debug(
                    "[Boss Trophies] Can't measure a {}; its trophy goes by its hitbox", EntityType.getKey(type), t);
        }
        return bounds;
    }

    private static void face(Entity entity, float yRot) {
        entity.setYRot(yRot);
        entity.yRotO = yRot;
        entity.setXRot(0.0f);
        entity.xRotO = 0.0f;
        if (entity instanceof LivingEntity living) {
            living.yBodyRot = yRot;
            living.yBodyRotO = yRot;
            living.yHeadRot = yRot;
            living.yHeadRotO = yRot;
        }
    }
}
