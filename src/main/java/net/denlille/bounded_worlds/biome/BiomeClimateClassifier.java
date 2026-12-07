package net.denlille.bounded_worlds.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

import java.util.Set;

/**
 * Classifies biomes by temperature (Forge tags) and humidity (hardcoded sets).
 * Used for directional biome placement and zone planning.
 */
public class BiomeClimateClassifier {

    // Temperature: Forge tags
    private static final TagKey<Biome> IS_HOT = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("c", "is_hot/overworld"));
    private static final TagKey<Biome> IS_COLD = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("c", "is_cold/overworld"));

    // Humidity: hardcoded since no Forge tag exists
    private static final Set<ResourceLocation> HUMID_BIOMES = Set.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "swamp"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "mangrove_swamp"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "jungle"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "bamboo_jungle"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "sparse_jungle"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "mushroom_fields"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "lush_caves"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "dark_forest"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "old_growth_birch_forest"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "old_growth_pine_taiga"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "old_growth_spruce_taiga"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "flower_forest")
    );

    private static final Set<ResourceLocation> DRY_BIOMES = Set.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "desert"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "badlands"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "eroded_badlands"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "wooded_badlands"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "savanna"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "savanna_plateau"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "windswept_savanna"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "ice_spikes"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "snowy_plains"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "stony_peaks"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "stony_shore")
    );

    public enum TemperatureCategory {
        HOT, COLD, TEMPERATE
    }

    public enum HumidityCategory {
        HUMID, DRY, NEUTRAL
    }

    public static TemperatureCategory getTemperature(Holder<Biome> biome) {
        if (biome.is(IS_HOT)) return TemperatureCategory.HOT;
        if (biome.is(IS_COLD)) return TemperatureCategory.COLD;

        // Fallback for biomes without Forge tags (typically modded biomes):
        // classify by base temperature (desert/savanna = 2.0, snowy = <= 0.05)
        float temperature = biome.value().getBaseTemperature();
        if (temperature >= 1.0f) return TemperatureCategory.HOT;
        if (temperature <= 0.15f) return TemperatureCategory.COLD;
        return TemperatureCategory.TEMPERATE;
    }

    public static HumidityCategory getHumidity(Holder<Biome> biome) {
        ResourceLocation biomeId = biome.unwrapKey()
                .map(ResourceKey::location)
                .orElse(null);
        if (biomeId == null) return HumidityCategory.NEUTRAL;

        // Curated vanilla lists take precedence
        if (HUMID_BIOMES.contains(biomeId)) return HumidityCategory.HUMID;
        if (DRY_BIOMES.contains(biomeId)) return HumidityCategory.DRY;

        // Fallback for unlisted (typically modded) biomes: downfall heuristic.
        // The humid check is skipped for cold biomes — snowy biomes have high
        // downfall (frozen_peaks: 0.9) but snow is not a humid climate.
        float downfall = biome.value().getModifiedClimateSettings().downfall();
        float temperature = biome.value().getBaseTemperature();
        if (downfall >= 0.85f && temperature > 0.3f) return HumidityCategory.HUMID;
        if (downfall <= 0.15f) return HumidityCategory.DRY;
        return HumidityCategory.NEUTRAL;
    }
}
