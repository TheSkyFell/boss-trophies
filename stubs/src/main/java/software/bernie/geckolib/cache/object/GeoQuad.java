package software.bernie.geckolib.cache.object;

import org.joml.Vector3f;

import net.minecraft.core.Direction;

public record GeoQuad(GeoVertex[] vertices, Vector3f normal, Direction direction) {}
