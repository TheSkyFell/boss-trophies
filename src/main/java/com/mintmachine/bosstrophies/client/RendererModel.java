package com.mintmachine.bosstrophies.client;

import java.lang.reflect.Field;

import javax.annotation.Nullable;

import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.neoforged.fml.ModList;

/** Finds the parts of the model that a boss's renderer uses. */
final class RendererModel {
    private RendererModel() {}

    private static final String LIONFISH = "lionfishapi";

    /** The parts, if {@code first} is one of them. */
    @Nullable
    static HeadParts parts(EntityRenderer<?> renderer, String first) {
        if (!(renderer instanceof RenderLayerParent<?, ?> parent)) {
            return null;
        }
        Object model = parent.getModel();
        if (model instanceof HierarchicalModel<?> tree) {
            HeadParts parts = GameModelParts.under(tree.root());
            if (parts.has(first)) {
                return parts;
            }
        }
        HeadParts named = GameModelParts.named(name -> field(model, name) instanceof ModelPart part ? part
                : model instanceof HeadedModel headed && name.equals("head") ? headed.getHead() : null);
        if (named.has(first)) {
            return named;
        }
        if (ModList.get().isLoaded(LIONFISH)) {
            HeadParts boxes = LionfishParts.named(name -> field(model, name));
            if (boxes.has(first)) {
                return boxes;
            }
        }
        return null;
    }

    /** Many models keep their parts only in fields named after them. */
    @Nullable
    private static Object field(Object model, String name) {
        for (Class<?> type = model.getClass(); type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(model);
            } catch (NoSuchFieldException e) {
                // It may be in the class this one is based on.
            } catch (IllegalAccessException | RuntimeException e) {
                return null;
            }
        }
        return null;
    }
}
