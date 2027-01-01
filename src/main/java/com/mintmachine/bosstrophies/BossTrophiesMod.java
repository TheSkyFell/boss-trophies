package com.mintmachine.bosstrophies;

import org.slf4j.Logger;

import com.mintmachine.bosstrophies.client.BossTrophiesClient;
import com.mintmachine.bosstrophies.edits.BossEdits;
import com.mojang.logging.LogUtils;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Boss Trophies: bosses drop a trophy of themselves ({@link BossTrophies}, {@link TrophyContent}), and boss edit files
 * give a mob a boss bar, more health and a set experience drop ({@link BossEdits}).
 */
@Mod(BossTrophiesMod.MOD_ID)
public final class BossTrophiesMod {
    public static final String MOD_ID = "boss_trophies";
    /** The mod with the hat slot. */
    public static final String ACCESSORIES = "accessories";
    public static final Logger LOG = LogUtils.getLogger();

    public BossTrophiesMod(IEventBus modBus) {
        TrophyContent.register(modBus);
        BossTrophies.register(NeoForge.EVENT_BUS);
        BossEdits.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BossTrophiesClient.register(modBus);
        }
    }
}
