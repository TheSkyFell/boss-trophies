package com.mintmachine.bosstrophies.client;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.joml.Matrix4f;

import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedModelBox;
import com.github.L_Ender.lionfishapi.client.model.tools.BasicModelPart;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** The boxes of a Lionfish API model (most of L_Ender's Cataclysm's). Only to be touched when that mod is there. */
final class LionfishParts implements HeadParts {
    private static final int WHITE = -1;

    /** What the boss's current movement has done to a box. */
    private record Moved(float x, float y, float z, float turnX, float turnY, float turnZ, boolean hidden) {
        private static Moved of(AdvancedModelBox box) {
            return new Moved(box.rotationPointX, box.rotationPointY, box.rotationPointZ,
                    box.rotateAngleX, box.rotateAngleY, box.rotateAngleZ, box.isHidden());
        }

        private void restore(AdvancedModelBox box) {
            box.setPos(x, y, z);
            box.rotateAngleX = turnX;
            box.rotateAngleY = turnY;
            box.rotateAngleZ = turnZ;
            box.setIsHidden(hidden);
        }
    }

    private final Function<String, Object> boxes;

    private LionfishParts(Function<String, Object> boxes) {
        this.boxes = boxes;
    }

    static LionfishParts named(Function<String, Object> boxes) {
        return new LionfishParts(boxes);
    }

    @Override
    public boolean has(String part) {
        return boxes.apply(part) instanceof AdvancedModelBox;
    }

    @Override
    public Matrix4f place(String part) {
        PoseStack poses = new PoseStack();
        enter((AdvancedModelBox) boxes.apply(part), poses);
        return new Matrix4f(poses.last().pose());
    }

    private static void enter(AdvancedModelBox box, PoseStack poses) {
        if (box.getParent() != null) {
            enter(box.getParent(), poses);
        }
        Moved was = Moved.of(box);
        box.resetToDefaultPose();
        box.translateAndRotate(poses);
        was.restore(box);
    }

    @Override
    public Matrix4f straighten(String part) {
        return place(part).invert();
    }

    @Override
    public void draw(String part, List<String> hide, PoseStack poses, VertexConsumer out) {
        AdvancedModelBox head = (AdvancedModelBox) boxes.apply(part);
        Map<AdvancedModelBox, Moved> moved = new IdentityHashMap<>();
        rest(head, moved);
        try {
            head.setPos(0.0f, 0.0f, 0.0f);
            head.rotateAngleX = 0.0f;
            head.rotateAngleY = 0.0f;
            head.rotateAngleZ = 0.0f;
            for (String name : hide) {
                if (boxes.apply(name) instanceof AdvancedModelBox box && moved.containsKey(box)) {
                    box.setIsHidden(true);
                }
            }
            head.render(poses, out, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, WHITE);
        } finally {
            moved.forEach((box, was) -> was.restore(box));
        }
    }

    private static void rest(AdvancedModelBox box, Map<AdvancedModelBox, Moved> moved) {
        moved.put(box, Moved.of(box));
        box.resetToDefaultPose();
        box.setIsHidden(false);
        for (BasicModelPart child : box.childModels) {
            if (child instanceof AdvancedModelBox childBox) {
                rest(childBox, moved);
            }
        }
    }

    @Override
    public boolean upsideDown() {
        return true;
    }
}
