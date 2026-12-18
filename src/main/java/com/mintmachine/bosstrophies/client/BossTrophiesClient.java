package com.mintmachine.bosstrophies.client;

import com.mintmachine.bosstrophies.TrophyContent;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side: the little boss model on a placed trophy and on the trophy item. */
public final class BossTrophiesClient {
    private BossTrophiesClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(BossTrophiesClient::onRenderers);
        modBus.addListener(BossTrophiesClient::onExtensions);
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TrophyContent.BOSS_TROPHY_BE.get(), TrophyRenderer::new);
    }

    private static void onExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private TrophyItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new TrophyItemRenderer();
                }
                return renderer;
            }
        }, TrophyContent.BOSS_TROPHY_ITEM.get());
    }
}
