package software.bernie.geckolib.cache.object;

import java.util.List;
import java.util.Optional;

import software.bernie.geckolib.loading.json.raw.ModelProperties;

public record BakedGeoModel(List<GeoBone> topLevelBones, ModelProperties properties) {
    public Optional<GeoBone> getBone(String name) {
        throw new AssertionError("stub");
    }
}
