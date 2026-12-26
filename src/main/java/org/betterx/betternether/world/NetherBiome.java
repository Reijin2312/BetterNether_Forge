package org.betterx.betternether.world;

import org.betterx.bclib.api.v2.levelgen.biomes.BCLBiome;
import org.betterx.bclib.api.v2.levelgen.biomes.BCLBiomeSettings;
import org.betterx.betternether.config.Configs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

import java.util.List;
import java.util.Optional;

public class NetherBiome extends BCLBiome {
    public static final Codec<NetherBiome> CODEC = RecordCodecBuilder.create(instance ->
            codecWithSettings(instance).apply(instance, NetherBiome::new)
    );
    public static final KeyDispatchDataCodec<NetherBiome> KEY_CODEC = KeyDispatchDataCodec.of(CODEC);

    @Override
    public KeyDispatchDataCodec<? extends BCLBiome> codec() {
        return KEY_CODEC;
    }

    protected NetherBiome(
            float terrainHeight,
            float fogDensity,
            float genChance,
            int edgeSize,
            boolean vertical,
            Optional<ResourceLocation> edge,
            ResourceLocation biomeID,
            Optional<List<Climate.ParameterPoint>> parameterPoints,
            Optional<ResourceLocation> biomeParent,
            Optional<String> intendedType
    ) {
        super(
                terrainHeight,
                fogDensity,
                genChance,
                edgeSize,
                vertical,
                edge,
                biomeID,
                parameterPoints,
                biomeParent,
                intendedType
        );
    }

    protected NetherBiome(ResourceKey<Biome> biomeID, BCLBiomeSettings settings) {
        super(biomeID, settings);
    }

    @Override
    public float getGenerationWeight() {
        return super.getGenerationWeight() * biomeMultiplier("frequency", 0.01f, 100.0f);
    }

    @Override
    public float horizontalSizeMultiplier() {
        return biomeMultiplier("size", 0.25f, 4.0f);
    }

    private float biomeMultiplier(String option, float min, float max) {
        float value = Configs.BIOMES.getFloat(configGroup(), option, 1.0f);
        return Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : 1.0f;
    }

    @Override
    public boolean isPickable() {
        return Configs.BIOMES.getBoolean(configGroup(), "enabled", true);
    }
}
