package com.mintmachine.bosstrophies.client;

import com.mintmachine.bosstrophies.BossTrophiesMod;
import com.mintmachine.bosstrophies.TrophyContent;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side: the boss's head as a placed trophy, as an item and on whoever wears it. */
public final class BossTrophiesClient {
    private BossTrophiesClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(BossTrophiesClient::onRenderers);
        modBus.addListener(BossTrophiesClient::onExtensions);
        modBus.addListener(BossTrophiesClient::onReloadListeners);
        modBus.addListener(BossTrophiesClient::onSetup);
        WornHeads.register(NeoForge.EVENT_BUS);
    }

    private static void onReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(BossHeads.INSTANCE);
    }

    private static void onSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded(BossTrophiesMod.ACCESSORIES)) {
            event.enqueueWork(WornTrophy::register);
        }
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
