package com.mintmachine.bosstrophies.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mintmachine.bosstrophies.BossTrophiesMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.FastColor;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.ModList;

/**
 * The bosses' heads, each put together once when it is first seen: the parts its {@link HeadDefinition} names, or else
 * the part called head of the model its renderer uses. A boss that has neither shows as a whole, small and still.
 */
final class BossHeads extends SimpleJsonResourceReloadListener {
    static final BossHeads INSTANCE = new BossHeads();

    private static final String GECKOLIB = "geckolib";

    private Map<ResourceLocation, HeadDefinition> definitions = Map.of();
    private final Map<ResourceLocation, HeadMesh> meshes = new HashMap<>();

    private BossHeads() {
        super(new Gson(), BossTrophiesMod.MOD_ID + "/heads");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, HeadDefinition> read = new HashMap<>();
        files.forEach((id, json) -> HeadDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> BossTrophiesMod.LOG.error("Can't read the trophy head {}: {}", id, error))
                .ifPresent(definition -> read.put(id, definition)));
        definitions = Map.copyOf(read);
        meshes.clear();
    }

    /** The head of the boss with this entity type id; empty if it can't be shown. */
    HeadMesh get(@Nullable ResourceLocation boss) {
        if (boss == null) {
            return HeadMesh.EMPTY;
        }
        HeadMesh mesh = meshes.get(boss);
        if (mesh == null) {
            if (Minecraft.getInstance().level == null) {
                return HeadMesh.EMPTY;
            }
            mesh = make(boss);
            meshes.put(boss, mesh);
        }
        return mesh;
    }

    private HeadMesh make(ResourceLocation boss) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(boss).orElse(null);
        if (type == null) {
            return HeadMesh.EMPTY;
        }
        try {
            return new Maker(type, definitions.getOrDefault(boss, HeadDefinition.DEFAULT)).make();
        } catch (Exception | LinkageError e) {
            BossTrophiesMod.LOG.warn("Can't make the head of a {} for its trophy", boss, e);
            return HeadMesh.EMPTY;
        }
    }

    /** Puts one head together. */
    private static final class Maker {
        private final Minecraft mc = Minecraft.getInstance();
        private final EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        private final EntityType<?> type;
        private final HeadDefinition definition;
        /** A copy of the boss that never joins the world; made only if its renderer is needed. */
        @Nullable
        private Entity entity;

        private Maker(EntityType<?> type, HeadDefinition definition) {
            this.type = type;
            this.definition = definition;
        }

        private HeadMesh make() {
            HeadParts parts = findParts();
            List<String> names = parts == null ? List.of() : definition.parts().stream().filter(parts::has).toList();
            if (names.isEmpty()) {
                if (definition != HeadDefinition.DEFAULT) {
                    BossTrophiesMod.LOG.warn("The trophy head of {} names parts {} that its model doesn't have",
                            EntityType.getKey(type), definition.parts());
                }
                return wholeBoss();
            }
            MeshRecorder recorder = new MeshRecorder();
            Matrix4f straighten = parts.straighten(names.getFirst());
            for (String name : names) {
                PoseStack poses = new PoseStack();
                poses.mulPose(new Matrix4f(straighten).mul(parts.place(name)));
                parts.draw(name, definition.hide(), poses, recorder);
            }
            if (parts.upsideDown()) {
                recorder.transform(new Matrix4f().rotateZ((float) Math.PI));
            }
            int tint = FastColor.ARGB32.opaque(definition.tint());
            List<HeadMesh.Layer> layers = new ArrayList<>();
            layers.add(new HeadMesh.Layer(skin(), recorder.corners(), tint, false));
            definition.glow().ifPresent(glow ->
                    layers.add(new HeadMesh.Layer(() -> RenderType.eyes(glow), recorder.corners(), -1, true)));
            return fit(layers, List.of(recorder));
        }

        @Nullable
        private HeadParts findParts() {
            if (definition.layer().isPresent()) {
                LayerDefinition layer = mc.getEntityModels().roots.get(layerId(definition.layer().get()));
                return layer == null ? null : GameModelParts.under(layer.bakeRoot());
            }
            if (definition.geckolib().isPresent()) {
                return ModList.get().isLoaded(GECKOLIB) ? GeckoLibParts.of(definition.geckolib().get()) : null;
            }
            return RendererModel.parts(renderer(), definition.parts().getFirst());
        }

        private static ModelLayerLocation layerId(String name) {
            String[] halves = name.split("#", 2);
            return new ModelLayerLocation(ResourceLocation.parse(halves[0]), halves.length == 2 ? halves[1] : "main");
        }

        private Supplier<RenderType> skin() {
            if (definition.viewerSkin()) {
                return () -> RenderType.entityCutoutNoCull(
                        mc.player == null ? DefaultPlayerSkin.getDefaultTexture() : mc.player.getSkin().texture());
            }
            RenderType type = RenderType.entityCutoutNoCull(definition.texture()
                    .orElseGet(() -> renderer().getTextureLocation(entity())));
            return () -> type;
        }

        private EntityRenderer<? super Entity> renderer() {
            return dispatcher.getRenderer(entity());
        }

        private Entity entity() {
            if (entity == null) {
                entity = type.create(mc.level);
                if (entity == null) {
                    throw new IllegalStateException("It can't be created");
                }
            }
            return entity;
        }

        /** What its renderer draws for a boss that has just been made. */
        private HeadMesh wholeBoss() {
            Map<RenderType, MeshRecorder> drawn = new LinkedHashMap<>();
            MeshRecorder ignored = new MeshRecorder();
            dispatcher.render(entity(), 0.0, 0.0, 0.0, 0.0f, 0.0f, new PoseStack(),
                    t -> t.mode() == VertexFormat.Mode.QUADS ? drawn.computeIfAbsent(t, k -> new MeshRecorder())
                            : ignored,
                    LightTexture.FULL_BRIGHT);
            drawn.values().forEach(r -> r.transform(new Matrix4f().rotateY((float) Math.PI)));
            List<HeadMesh.Layer> layers = new ArrayList<>();
            drawn.forEach((t, r) -> layers.add(new HeadMesh.Layer(() -> t, r.corners(), -1, false)));
            return fit(layers, drawn.values());
        }

        /** Turns it, makes it its size and puts it in the middle of its block, on the ground. */
        private HeadMesh fit(List<HeadMesh.Layer> layers, Iterable<MeshRecorder> recorders) {
            Vector3f turn = definition.rotation();
            PoseStack poses = new PoseStack();
            poses.mulPose(Axis.ZP.rotationDegrees(turn.z));
            poses.mulPose(Axis.YP.rotationDegrees(turn.y));
            poses.mulPose(Axis.XP.rotationDegrees(turn.x));
            recorders.forEach(r -> r.transform(poses.last().pose()));
            Vector3f min = new Vector3f(Float.MAX_VALUE);
            Vector3f max = new Vector3f(-Float.MAX_VALUE);
            recorders.forEach(r -> r.corners().forEach(corner -> {
                min.min(corner.position);
                max.max(corner.position);
            }));
            Vector3f sides = max.sub(min, new Vector3f());
            float scale = definition.size() / sides.get(sides.maxComponent());
            if (!Float.isFinite(scale) || scale <= 0.0f) {
                throw new IllegalStateException("Nothing is drawn for it");
            }
            Vector3f offset = definition.offset();
            Matrix4f place = new Matrix4f().translate(offset.x, offset.y, offset.z).scale(scale)
                    .translate(-(min.x + max.x) / 2.0f, -min.y, -(min.z + max.z) / 2.0f);
            recorders.forEach(r -> r.transform(place));
            place.transformPosition(min);
            place.transformPosition(max);
            return new HeadMesh(List.copyOf(layers), definition, min, max);
        }
    }
}
