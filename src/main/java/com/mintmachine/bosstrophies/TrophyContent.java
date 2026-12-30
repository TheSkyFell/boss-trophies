package com.mintmachine.bosstrophies;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything the mod registers: the Boss Trophy block, item, block entity, its boss component and a creative tab. */
public final class TrophyContent {
    private TrophyContent() {}

    private static final String ID = BossTrophiesMod.MOD_ID;
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    /** Which boss a Boss Trophy shows (an entity type id). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> TROPHY_OF =
            COMPONENTS.registerComponentType("trophy_of",
                    b -> b.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final DeferredBlock<BossTrophyBlock> BOSS_TROPHY = BLOCKS.register(
            "boss_trophy",
            () -> new BossTrophyBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0f, 1200.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));
    public static final DeferredItem<BossTrophyItem> BOSS_TROPHY_ITEM = ITEMS.register("boss_trophy",
            () -> new BossTrophyItem(BOSS_TROPHY.get(), new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)
                    .fireResistant()));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BossTrophyBlockEntity>> BOSS_TROPHY_BE =
            BLOCK_ENTITIES.register("boss_trophy",
                    () -> BlockEntityType.Builder.of(BossTrophyBlockEntity::new, BOSS_TROPHY.get()).build(null));

    static {
        // One trophy for each boss in #boss_trophies:drops_trophy that is in this game.
        TABS.register("boss_trophies", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + ID))
                .icon(() -> BossTrophyItem.of(EntityType.WITHER))
                .displayItems((params, out) -> params.holders().lookup(Registries.ENTITY_TYPE)
                        .flatMap(l -> l.get(BossTrophies.DROPS_TROPHY))
                        .ifPresent(set -> set.forEach(h -> out.accept(BossTrophyItem.of(h.value())))))
                .build());
    }

    static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        TABS.register(modBus);
    }
}
