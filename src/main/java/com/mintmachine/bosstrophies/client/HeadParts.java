package com.mintmachine.bosstrophies.client;

import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** A boss's model in its resting pose, of which single parts can be drawn. */
interface HeadParts {
    boolean has(String part);

    /** Where a part sits in the whole model. */
    Matrix4f place(String part);

    /** What to undo so that a head made of this part looks straight ahead. */
    Matrix4f straighten(String part);

    /** Draws a part with what is attached to it, as if it sat at the model's origin. */
    void draw(String part, List<String> hide, PoseStack poses, VertexConsumer out);

    /** Whether the model is built upside down, as the game's own are. */
    boolean upsideDown();
}
