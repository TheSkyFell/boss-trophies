package com.mintmachine.bosstrophies.client;

import com.mintmachine.bosstrophies.BossTrophyBlock;
import com.mintmachine.bosstrophies.BossTrophyBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** A placed boss trophy: the head on the floor, or with its back against a wall. */
final class TrophyRenderer implements BlockEntityRenderer<BossTrophyBlockEntity> {
    /** Horns and jaws may reach out of the block. */
    private static final double REACH = 1.0;

    TrophyRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(BossTrophyBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffers, int light,
            int overlay) {
        HeadMesh head = BossHeads.INSTANCE.get(be.boss());
        BlockState state = be.getBlockState();
        ps.pushPose();
        ps.translate(0.5f, 0.0f, 0.5f);
        ps.mulPose(Axis.YP.rotationDegrees(180.0f - BossTrophyBlock.yaw(state)));
        if (head.isEmpty()) {
            TrophyPlate.draw(ps, buffers, light);
        } else {
            if (state.getValue(BossTrophyBlock.WALL)) {
                float middle = (head.min().y + head.max().y) / 2.0f;
                ps.translate(0.0f, Math.max(0.5f - middle, 0.0f), 0.5f - head.max().z);
            }
            head.draw(ps, buffers, light, OverlayTexture.NO_OVERLAY);
        }
        ps.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(BossTrophyBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(REACH);
    }
}
