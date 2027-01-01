package com.mintmachine.bosstrophies.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Gets a model drawn into it and keeps its corners, so that it can be drawn again without the model. */
final class MeshRecorder implements VertexConsumer {
    /** One corner of a face. */
    static final class Corner {
        final Vector3f position = new Vector3f();
        final Vector3f normal = new Vector3f(0.0f, 1.0f, 0.0f);
        float u;
        float v;
    }

    private final List<Corner> corners = new ArrayList<>();
    private Corner last = new Corner();

    List<Corner> corners() {
        return corners;
    }

    void transform(Matrix4f matrix) {
        for (Corner corner : corners) {
            matrix.transformPosition(corner.position);
            matrix.transformDirection(corner.normal).normalize();
        }
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        last = new Corner();
        last.position.set(x, y, z);
        corners.add(last);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        last.u = u;
        last.v = v;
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
        last.normal.set(x, y, z);
        return this;
    }
}
