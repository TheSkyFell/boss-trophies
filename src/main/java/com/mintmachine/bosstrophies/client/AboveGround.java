package com.mintmachine.bosstrophies.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * Leaves out what a model has below the point it stands on, so that a boss that sticks out of the ground sticks out of
 * its trophy's stand. Faces that are all below are dropped; of the others, corners below are moved up to the ground.
 */
final class AboveGround implements MultiBufferSource {
    private static final int CORNERS = 4;

    private final MultiBufferSource buffers;
    private final Vector3f up;
    private final float ground;
    private final Map<VertexConsumer, Faces> faces = new HashMap<>();

    /** The ground is the plane y = 0 of this pose. */
    AboveGround(MultiBufferSource buffers, PoseStack.Pose pose) {
        this.buffers = buffers;
        Matrix4f matrix = pose.pose();
        Vector3f origin = matrix.transformPosition(new Vector3f());
        Vector3f above = matrix.transformPosition(new Vector3f(0.0f, 1.0f, 0.0f));
        up = above.sub(origin).normalize();
        ground = up.dot(origin);
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        // Asking for another type can close the one in use, so what waits has to go out first.
        finish();
        VertexConsumer out = buffers.getBuffer(type);
        return type.mode() == VertexFormat.Mode.QUADS ? faces.computeIfAbsent(out, Faces::new) : out;
    }

    /** To be called when the model is drawn: the last face waits for its last corner's details. */
    void finish() {
        faces.values().forEach(Faces::finish);
    }

    private static final class Corner {
        private float x;
        private float y;
        private float z;
        private int[] color;
        private float[] uv;
        private int[] overlay;
        private int[] light;
        private float[] normal;

        private void send(VertexConsumer out) {
            out.addVertex(x, y, z);
            if (color != null) {
                out.setColor(color[0], color[1], color[2], color[3]);
            }
            if (uv != null) {
                out.setUv(uv[0], uv[1]);
            }
            if (overlay != null) {
                out.setUv1(overlay[0], overlay[1]);
            }
            if (light != null) {
                out.setUv2(light[0], light[1]);
            }
            if (normal != null) {
                out.setNormal(normal[0], normal[1], normal[2]);
            }
        }
    }

    /** Collects the four corners of a face before it decides about it. */
    private final class Faces implements VertexConsumer {
        private final VertexConsumer out;
        private final List<Corner> corners = new ArrayList<>(CORNERS);
        private Corner last = new Corner();

        private Faces(VertexConsumer out) {
            this.out = out;
        }

        private void finish() {
            if (corners.size() == CORNERS) {
                boolean visible = false;
                for (Corner corner : corners) {
                    visible |= height(corner) > 0.0f;
                }
                if (visible) {
                    for (Corner corner : corners) {
                        float below = -height(corner);
                        if (below > 0.0f) {
                            corner.x += up.x * below;
                            corner.y += up.y * below;
                            corner.z += up.z * below;
                        }
                        corner.send(out);
                    }
                }
                corners.clear();
            }
        }

        private float height(Corner corner) {
            return up.x * corner.x + up.y * corner.y + up.z * corner.z - ground;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            finish();
            last = new Corner();
            last.x = x;
            last.y = y;
            last.z = z;
            corners.add(last);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            last.color = new int[] {red, green, blue, alpha};
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            last.uv = new float[] {u, v};
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            last.overlay = new int[] {u, v};
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            last.light = new int[] {u, v};
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            last.normal = new float[] {x, y, z};
            return this;
        }
    }
}
