package com.mintmachine.bosstrophies.client;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * How far a boss's model reaches from the point it stands on, in blocks. Its hitbox doesn't tell: the Sandworm's covers
 * only a small part of it, and most of its body is under the ground. Gets the model drawn into it and only notes where
 * the corners are. Grows when a later pose reaches further.
 */
final class FigureBounds implements MultiBufferSource, VertexConsumer {
    private float minX;
    private float maxX;
    private float minZ;
    private float maxZ;
    private float top;
    private float bottom;

    /** How wide the part above the ground is, wings and tail included. */
    float width() {
        return Math.max(maxX - minX, maxZ - minZ);
    }

    /** How high it reaches above the ground. */
    float height() {
        return top;
    }

    /** How deep it reaches below the ground. */
    float depth() {
        return -bottom;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return this;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        if (y >= 0.0f) {
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }
        top = Math.max(top, y);
        bottom = Math.min(bottom, y);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }
}
