package com.mintmachine.bosstrophies.client;

import java.util.List;

import javax.annotation.Nullable;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;

/** The bones of a GeckoLib model, as its file has them. Only to be touched when GeckoLib is there. */
final class GeckoLibParts implements HeadParts {
    private static final float PIXEL = 1.0f / 16.0f;

    private final BakedGeoModel model;

    private GeckoLibParts(BakedGeoModel model) {
        this.model = model;
    }

    @Nullable
    static GeckoLibParts of(ResourceLocation id) {
        BakedGeoModel model = GeckoLibCache.getBakedModels().get(id);
        return model == null ? null : new GeckoLibParts(model);
    }

    private GeoBone bone(String name) {
        return model.getBone(name).orElseThrow();
    }

    @Override
    public boolean has(String part) {
        return model.getBone(part).isPresent();
    }

    @Override
    public Matrix4f place(String part) {
        PoseStack poses = new PoseStack();
        enter(bone(part), poses);
        return new Matrix4f(poses.last().pose());
    }

    /** Bones may lie on their side in their file and only stand up as part of the whole model. */
    @Override
    public Matrix4f straighten(String part) {
        return new Matrix4f();
    }

    /** Moves to a bone's own space; the corners in it are measured from the model's origin. */
    private static void enter(GeoBone bone, PoseStack poses) {
        if (bone.getParent() != null) {
            enter(bone.getParent(), poses);
        }
        turn(bone, poses);
    }

    private static void turn(GeoBone bone, PoseStack poses) {
        // A bone that has been animated keeps its turn from then; the snapshot has the one from the file.
        BoneSnapshot start = bone.getInitialSnapshot();
        boolean moved = start != null;
        turnAround(poses, bone.getPivotX(), bone.getPivotY(), bone.getPivotZ(),
                moved ? start.getRotX() : bone.getRotX(),
                moved ? start.getRotY() : bone.getRotY(),
                moved ? start.getRotZ() : bone.getRotZ());
    }

    private static void turnAround(PoseStack poses, double x, double y, double z, double rotX, double rotY,
            double rotZ) {
        poses.translate(x * PIXEL, y * PIXEL, z * PIXEL);
        poses.mulPose(Axis.ZP.rotation((float) rotZ));
        poses.mulPose(Axis.YP.rotation((float) rotY));
        poses.mulPose(Axis.XP.rotation((float) rotX));
        poses.translate(-x * PIXEL, -y * PIXEL, -z * PIXEL);
    }

    @Override
    public void draw(String part, List<String> hide, PoseStack poses, VertexConsumer out) {
        drawIn(bone(part), hide, poses, out);
    }

    private static void drawIn(GeoBone bone, List<String> hide, PoseStack poses, VertexConsumer out) {
        for (GeoCube cube : bone.getCubes()) {
            poses.pushPose();
            Vec3 pivot = cube.pivot();
            Vec3 rotation = cube.rotation();
            turnAround(poses, pivot.x, pivot.y, pivot.z, rotation.x, rotation.y, rotation.z);
            for (GeoQuad quad : cube.quads()) {
                if (quad != null) {
                    drawFace(quad, poses.last(), out);
                }
            }
            poses.popPose();
        }
        for (GeoBone child : bone.getChildBones()) {
            if (!hide.contains(child.getName())) {
                poses.pushPose();
                turn(child, poses);
                drawIn(child, hide, poses, out);
                poses.popPose();
            }
        }
    }

    private static void drawFace(GeoQuad quad, PoseStack.Pose pose, VertexConsumer out) {
        for (GeoVertex vertex : quad.vertices()) {
            out.addVertex(pose, vertex.position())
                    .setColor(FastColor.ARGB32.opaque(0xFFFFFF))
                    .setUv(vertex.texU(), vertex.texV())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(pose, quad.normal().x(), quad.normal().y(), quad.normal().z());
        }
    }

    @Override
    public boolean upsideDown() {
        return false;
    }
}
