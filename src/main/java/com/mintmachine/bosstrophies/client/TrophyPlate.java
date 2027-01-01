package com.mintmachine.bosstrophies.client;

import com.mintmachine.bosstrophies.BossTrophiesMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** The round plate behind the head in the item icon; it stands alone for a boss that can't be shown. */
final class TrophyPlate {
    private TrophyPlate() {}

    private static final RenderType TYPE = RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath(BossTrophiesMod.MOD_ID, "textures/item/trophy_plate.png"));

    /** One block wide, upright, its middle over the origin, looking north. */
    static void draw(PoseStack poses, MultiBufferSource buffers, int light) {
        VertexConsumer out = buffers.getBuffer(TYPE);
        PoseStack.Pose pose = poses.last();
        corner(out, pose, 0.5f, 0.0f, 0.0f, 1.0f, light);
        corner(out, pose, -0.5f, 0.0f, 1.0f, 1.0f, light);
        corner(out, pose, -0.5f, 1.0f, 1.0f, 0.0f, light);
        corner(out, pose, 0.5f, 1.0f, 0.0f, 0.0f, light);
    }

    private static void corner(VertexConsumer out, PoseStack.Pose pose, float x, float y, float u, float v,
            int light) {
        out.addVertex(pose, x, y, 0.0f).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0.0f, 0.0f, -1.0f);
    }
}
