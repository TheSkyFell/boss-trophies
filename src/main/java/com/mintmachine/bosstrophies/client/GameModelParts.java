package com.mintmachine.bosstrophies.client;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import javax.annotation.Nullable;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** The parts of a model made the game's own way. A model in use gets its pose back after each part. */
final class GameModelParts implements HeadParts {
    /** What the boss's current movement has done to a part. */
    private record Moved(PartPose pose, float xScale, float yScale, float zScale, boolean visible) {
        private static Moved of(ModelPart part) {
            return new Moved(part.storePose(), part.xScale, part.yScale, part.zScale, part.visible);
        }

        private void restore(ModelPart part) {
            part.loadPose(pose);
            part.xScale = xScale;
            part.yScale = yScale;
            part.zScale = zScale;
            part.visible = visible;
        }
    }

    private final Function<String, Deque<ModelPart>> finder;

    private GameModelParts(Function<String, Deque<ModelPart>> finder) {
        this.finder = finder;
    }

    /** Parts anywhere under this one. */
    static GameModelParts under(ModelPart root) {
        return new GameModelParts(name -> path(root, name));
    }

    /** Parts that are known by name only, not by what they are attached to. */
    static GameModelParts named(Function<String, ModelPart> parts) {
        return new GameModelParts(name -> {
            ModelPart part = parts.apply(name);
            return part == null ? null : new ArrayDeque<>(List.of(part));
        });
    }

    /** The way down from this part to the first one with this name. */
    @Nullable
    private static Deque<ModelPart> path(ModelPart from, String name) {
        if (from.hasChild(name)) {
            return new ArrayDeque<>(List.of(from, from.getChild(name)));
        }
        for (ModelPart child : from.children.values()) {
            Deque<ModelPart> path = path(child, name);
            if (path != null) {
                path.addFirst(from);
                return path;
            }
        }
        return null;
    }

    @Override
    public boolean has(String part) {
        return finder.apply(part) != null;
    }

    @Override
    public Matrix4f place(String part) {
        PoseStack poses = new PoseStack();
        for (ModelPart step : finder.apply(part)) {
            resting(step, () -> step.translateAndRotate(poses));
        }
        return new Matrix4f(poses.last().pose());
    }

    /** These models bend at the neck, so the head goes without the turns of what it is attached to. */
    @Override
    public Matrix4f straighten(String part) {
        return place(part).invert();
    }

    @Override
    public void draw(String part, List<String> hide, PoseStack poses, VertexConsumer out) {
        ModelPart head = finder.apply(part).getLast();
        resting(head, () -> {
            head.loadPose(PartPose.ZERO);
            for (String name : hide) {
                Deque<ModelPart> hidden = path(head, name);
                if (hidden != null) {
                    hidden.getLast().visible = false;
                }
            }
            head.render(poses, out, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        });
    }

    /** Does something while a part and all under it are in the pose they were made in. */
    private static void resting(ModelPart part, Runnable action) {
        Map<ModelPart, Moved> moved = new HashMap<>();
        part.getAllParts().forEach(p -> moved.put(p, Moved.of(p)));
        try {
            moved.keySet().forEach(p -> {
                p.resetPose();
                p.visible = true;
            });
            action.run();
        } finally {
            moved.forEach((p, was) -> was.restore(p));
        }
    }

    @Override
    public boolean upsideDown() {
        return true;
    }
}
