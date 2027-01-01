package com.github.L_Ender.lionfishapi.client.model.tools;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import it.unimi.dsi.fastutil.objects.ObjectList;

public class AdvancedModelBox extends BasicModelPart {
    public ObjectList<BasicModelPart> childModels;

    public void setIsHidden(boolean hidden) {
        throw new AssertionError("stub");
    }

    public boolean isHidden() {
        throw new AssertionError("stub");
    }

    public void setPos(float x, float y, float z) {
        throw new AssertionError("stub");
    }

    public void resetToDefaultPose() {
        throw new AssertionError("stub");
    }

    public AdvancedModelBox getParent() {
        throw new AssertionError("stub");
    }

    public void translateAndRotate(PoseStack poses) {
        throw new AssertionError("stub");
    }

    public void render(PoseStack poses, VertexConsumer out, int light, int overlay, int color) {
        throw new AssertionError("stub");
    }
}
