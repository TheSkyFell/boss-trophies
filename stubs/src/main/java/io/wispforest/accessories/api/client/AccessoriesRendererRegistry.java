package io.wispforest.accessories.api.client;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;

public class AccessoriesRendererRegistry {
    public static void registerRenderer(Item item, Supplier<AccessoryRenderer> renderer) {
        throw new AssertionError("stub");
    }
}
