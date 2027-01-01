package com.mintmachine.bosstrophies.client;

import org.joml.Vector3f;

import com.mintmachine.bosstrophies.TrophyContent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** A boss trophy item: the head before its plate as an icon, over the wearer's head when worn, else like the block. */
final class TrophyItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** The icon's head looks past the viewer a little, from slightly below them. */
    private static final float ICON_YAW = 180.0f - 32.0f;
    private static final float ICON_PITCH = 20.0f;
    /** The longest side of the head in its icon, whose width is 1. */
    private static final float ICON_SIZE = 0.85f;
    private static final float PLATE_DEPTH = -1.0f;
    /** The wearer's neck, below the middle of their head. */
    private static final float NECK = 0.25f;

    TrophyItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack ps, MultiBufferSource buffers,
            int light, int overlay) {
        HeadMesh head = BossHeads.INSTANCE.get(stack.get(TrophyContent.TROPHY_OF.get()));
        ps.pushPose();
        if (context == ItemDisplayContext.GUI) {
            drawIcon(head, ps, buffers, light, overlay);
        } else if (head.isEmpty()) {
            ps.translate(0.5f, 0.0f, 0.5f);
            TrophyPlate.draw(ps, buffers, light);
        } else {
            if (context == ItemDisplayContext.HEAD) {
                float scale = head.definition().worn();
                Vector3f offset = head.definition().wornOffset();
                ps.translate(0.5f + offset.x, 0.5f - NECK + offset.y, 0.5f + offset.z);
                ps.scale(scale, scale, scale);
            } else {
                ps.translate(0.5f, 0.0f, 0.5f);
            }
            head.draw(ps, buffers, light, overlay);
        }
        ps.popPose();
    }

    private static void drawIcon(HeadMesh head, PoseStack ps, MultiBufferSource buffers, int light, int overlay) {
        ps.pushPose();
        ps.translate(0.5f, 0.0f, PLATE_DEPTH);
        ps.mulPose(Axis.YP.rotationDegrees(180.0f));
        TrophyPlate.draw(ps, buffers, light);
        ps.popPose();
        Vector3f middle = head.min().add(head.max(), new Vector3f()).mul(0.5f);
        Vector3f sides = head.max().sub(head.min(), new Vector3f());
        float scale = ICON_SIZE * head.definition().icon() / sides.get(sides.maxComponent());
        ps.translate(0.5f, 0.5f, 0.5f);
        ps.scale(scale, scale, scale);
        ps.mulPose(Axis.XP.rotationDegrees(ICON_PITCH));
        ps.mulPose(Axis.YP.rotationDegrees(ICON_YAW));
        ps.translate(-middle.x, -middle.y, -middle.z);
        head.draw(ps, buffers, light, overlay);
    }
}
