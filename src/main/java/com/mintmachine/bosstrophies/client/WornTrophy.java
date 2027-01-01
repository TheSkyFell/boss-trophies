package com.mintmachine.bosstrophies.client;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.mintmachine.bosstrophies.TrophyContent;
import com.mojang.blaze3d.vertex.PoseStack;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.AccessoryRenderer;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Shows a trophy in an Accessories slot (the hat slot) the way the helmet slot shows it. Only to be touched when
 * Accessories is there.
 */
final class WornTrophy implements AccessoryRenderer {
    static void register() {
        AccessoriesRendererRegistry.registerRenderer(TrophyContent.BOSS_TROPHY_ITEM.get(), WornTrophy::new);
    }

    /** What this one's Accessories slots show: what is in them, or what is in the cosmetic slot before it. */
    static Stream<ItemStack> shown(LivingEntity wearer) {
        AccessoriesCapability worn = AccessoriesCapability.get(wearer);
        if (worn == null) {
            return Stream.empty();
        }
        return worn.getContainers().values().stream().flatMap(slots -> IntStream.range(0, slots.getSize())
                .filter(slots::shouldRender)
                .mapToObj(i -> {
                    ItemStack cosmetic = slots.getCosmeticAccessories().getItem(i);
                    return cosmetic.isEmpty() ? slots.getAccessories().getItem(i) : cosmetic;
                }));
    }

    @Override
    public <M extends LivingEntity> void render(ItemStack stack, SlotReference slot, PoseStack poses,
            EntityModel<M> model, MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(model instanceof HeadedModel headed)) {
            return;
        }
        LivingEntity wearer = slot.entity();
        poses.pushPose();
        if (wearer.isBaby()) {
            // The size the game gives a child's helmet
            poses.translate(0.0f, 0.03125f, 0.0f);
            poses.scale(0.7f, 0.7f, 0.7f);
            poses.translate(0.0f, 1.0f, 0.0f);
        }
        headed.getHead().translateAndRotate(poses);
        CustomHeadLayer.translateToHead(poses, false);
        Minecraft.getInstance().getItemRenderer().renderStatic(wearer, stack, ItemDisplayContext.HEAD, false, poses,
                buffers, wearer.level(), light, OverlayTexture.NO_OVERLAY, wearer.getId());
        poses.popPose();
    }
}
