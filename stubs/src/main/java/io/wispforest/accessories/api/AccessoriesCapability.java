package io.wispforest.accessories.api;

import java.util.Map;

import net.minecraft.world.entity.LivingEntity;

public interface AccessoriesCapability {
    static AccessoriesCapability get(LivingEntity livingEntity) {
        throw new AssertionError("stub");
    }

    Map<String, AccessoriesContainer> getContainers();
}
