package com.mintmachine.bosstrophies.client;

import java.util.List;
import java.util.Optional;

import org.joml.Vector3f;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

/**
 * Where a boss's head comes from and how its trophy shows it, read from
 * {@code assets/<namespace>/boss_trophies/heads/<entity>.json}.
 *
 * @param layer      the registered model layer the parts are in ({@code minecraft:warden#main})
 * @param geckolib   or the GeckoLib model they are in; with neither, they are looked up in the model its renderer uses
 * @param parts      names of the parts that make up the head, with everything attached to them
 * @param hide       names of parts to leave out
 * @param texture    the texture; the renderer's own if left out
 * @param glow       a second texture drawn over it that glows in the dark
 * @param viewerSkin uses the skin of whoever looks at it instead
 * @param tint       a color the texture is multiplied with
 * @param size       the longest side of the head, in blocks
 * @param rotation   turns the head before it is measured, in degrees around x, y and z; it should look north
 * @param offset     moves it from where it is put (centered, on the ground), in blocks
 * @param worn       how much bigger it is on someone's head
 * @param wornOffset moves it there, in blocks
 * @param covers     whether the wearer's own head, and a helmet on it, is left out under it
 * @param icon       how much bigger it is in its item icon
 */
record HeadDefinition(Optional<String> layer, Optional<ResourceLocation> geckolib, List<String> parts,
        List<String> hide, Optional<ResourceLocation> texture, Optional<ResourceLocation> glow, boolean viewerSkin,
        int tint, float size, Vector3f rotation, Vector3f offset, float worn, Vector3f wornOffset, boolean covers,
        float icon) {
    private static final float DEFAULT_SIZE = 0.6f;
    private static final float DEFAULT_WORN = 1.2f;
    private static final int WHITE = 0xFFFFFF;

    static final Codec<HeadDefinition> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.optionalFieldOf("layer").forGetter(HeadDefinition::layer),
            ResourceLocation.CODEC.optionalFieldOf("geckolib").forGetter(HeadDefinition::geckolib),
            Codec.STRING.listOf(1, Integer.MAX_VALUE).optionalFieldOf("parts", List.of("head"))
                    .forGetter(HeadDefinition::parts),
            Codec.STRING.listOf().optionalFieldOf("hide", List.of()).forGetter(HeadDefinition::hide),
            ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(HeadDefinition::texture),
            ResourceLocation.CODEC.optionalFieldOf("glow").forGetter(HeadDefinition::glow),
            Codec.BOOL.optionalFieldOf("viewer_skin", false).forGetter(HeadDefinition::viewerSkin),
            Codec.INT.optionalFieldOf("tint", WHITE).forGetter(HeadDefinition::tint),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("size", DEFAULT_SIZE).forGetter(HeadDefinition::size),
            ExtraCodecs.VECTOR3F.optionalFieldOf("rotation", new Vector3f()).forGetter(HeadDefinition::rotation),
            ExtraCodecs.VECTOR3F.optionalFieldOf("offset", new Vector3f()).forGetter(HeadDefinition::offset),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("worn", DEFAULT_WORN).forGetter(HeadDefinition::worn),
            ExtraCodecs.VECTOR3F.optionalFieldOf("worn_offset", new Vector3f()).forGetter(HeadDefinition::wornOffset),
            Codec.BOOL.optionalFieldOf("covers", true).forGetter(HeadDefinition::covers),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("icon", 1.0f).forGetter(HeadDefinition::icon))
            .apply(i, HeadDefinition::new));

    /** For a boss without a file: the part called head of the model its renderer uses. */
    static final HeadDefinition DEFAULT = new HeadDefinition(Optional.empty(), Optional.empty(), List.of("head"),
            List.of(), Optional.empty(), Optional.empty(), false, WHITE, DEFAULT_SIZE, new Vector3f(), new Vector3f(),
            DEFAULT_WORN, new Vector3f(), true, 1.0f);
}
