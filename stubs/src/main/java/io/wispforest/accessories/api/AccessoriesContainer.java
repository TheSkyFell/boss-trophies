package io.wispforest.accessories.api;

import io.wispforest.accessories.impl.ExpandedSimpleContainer;

public interface AccessoriesContainer {
    default boolean shouldRender(int index) {
        throw new AssertionError("stub");
    }

    ExpandedSimpleContainer getAccessories();

    ExpandedSimpleContainer getCosmeticAccessories();

    int getSize();
}
