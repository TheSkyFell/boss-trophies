package com.mintmachine.bosstrophies.client;

import java.util.List;
import java.util.function.Supplier;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * A boss's head as a fixed set of faces, in blocks: it stands on the ground at the middle of its block and looks north.
 * It never moves, whatever the boss is doing.
 */
record HeadMesh(List<Layer> layers, HeadDefinition definition, Vector3f min, Vector3f max) {
    /** Faces with one texture. */
    record Layer(Supplier<RenderType> type, List<MeshRecorder.Corner> corners, int color, boolean glows) {}

    static final HeadMesh EMPTY =
            new HeadMesh(List.of(), HeadDefinition.DEFAULT, new Vector3f(), new Vector3f(0.0f, 1.0f, 0.0f));

    boolean isEmpty() {
        return layers.isEmpty();
    }

    void draw(PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        PoseStack.Pose pose = poses.last();
        Vector3f at = new Vector3f();
        Vector3f normal = new Vector3f();
        for (Layer layer : layers) {
            VertexConsumer out = buffers.getBuffer(layer.type().get());
            int layerLight = layer.glows() ? LightTexture.FULL_BRIGHT : light;
            for (MeshRecorder.Corner corner : layer.corners()) {
                pose.pose().transformPosition(corner.position, at);
                pose.transformNormal(corner.normal, normal);
                out.addVertex(at.x, at.y, at.z, layer.color(), corner.u, corner.v, overlay, layerLight,
                        normal.x, normal.y, normal.z);
            }
        }
    }
}
