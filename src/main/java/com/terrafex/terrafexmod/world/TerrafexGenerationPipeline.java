package com.terrafex.terrafexmod.world;

import com.terrafex.terrafexmod.biomes.BiomeGenerator;
import com.terrafex.terrafexmod.biomes.BiomeType;
import com.terrafex.terrafexmod.climate.ClimateData;
import com.terrafex.terrafexmod.climate.ClimateGenerator;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.geography.GeographicRegion;
import com.terrafex.terrafexmod.lakes.InlandWaterGenerator;
import com.terrafex.terrafexmod.lakes.WaterBody;
import com.terrafex.terrafexmod.lakes.WaterBodyLevel;
import com.terrafex.terrafexmod.lakes.WaterBodyLevelGenerator;
import com.terrafex.terrafexmod.rivers.RiverGenerator;
import com.terrafex.terrafexmod.rivers.RiverProfile;
import com.terrafex.terrafexmod.terrain.RiverAwareTerrainHeightGenerator;
import com.terrafex.terrafexmod.terrain.TerrainHeightGenerator;
import com.terrafex.terrafexmod.terrain.WaterBodyTerrainHeightGenerator;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public final class TerrafexGenerationPipeline {

    private final WorldConfig config;

    private final List<GeographicRegion> continents;

    private final TerrainHeightGenerator baseTerrain;

    private final ClimateGenerator climateGenerator;

    private final RiverGenerator riverGenerator;

    private final RiverAwareTerrainHeightGenerator riverTerrain;

    private final List<WaterBody> waterBodies;

    private final List<WaterBodyLevel> waterBodyLevels;

    private final WaterBodyTerrainHeightGenerator finalTerrain;

    private final BiomeGenerator biomeGenerator;

    public double riverDepthAt(int blockX, int blockZ) {
        return riverGenerator.riverDepthAt(blockX, blockZ);
    }

    public TerrafexGenerationPipeline(
            WorldConfig config,
            List<GeographicRegion> continents,
            int spawnX,
            int spawnZ
    ) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        if (continents == null) {
            throw new IllegalArgumentException(
                    "Continents cannot be null."
            );
        }

        this.config = config;
        this.continents = List.copyOf(continents);

        this.baseTerrain = new TerrainHeightGenerator(
                config,
                this.continents,
                spawnX,
                spawnZ
        );

        this.climateGenerator = new ClimateGenerator(
                config,
                this.continents,
                spawnX,
                spawnZ
        );

        this.riverGenerator = new RiverGenerator(
                config,
                baseTerrain,
                climateGenerator,
                spawnX,
                spawnZ
        );

        this.riverTerrain = new RiverAwareTerrainHeightGenerator(
                baseTerrain,
                riverGenerator
        );

        this.waterBodies = new InlandWaterGenerator(
                config,
                this.continents
        ).generate();

        this.waterBodyLevels = new WaterBodyLevelGenerator(
                riverTerrain
        ).generate(waterBodies);

        this.finalTerrain = new WaterBodyTerrainHeightGenerator(
                riverTerrain,
                waterBodyLevels
        );

        this.biomeGenerator = new BiomeGenerator(config);
    }

    public OptionalInt surfaceHeightAt(
            int blockX,
            int blockZ
    ) {
        return finalTerrain.surfaceHeightAt(
                blockX,
                blockZ
        );
    }

    public OptionalInt waterSurfaceHeightAt(
            int blockX,
            int blockZ
    ) {
        return finalTerrain.waterSurfaceHeightAt(
                blockX,
                blockZ
        );
    }

    public Optional<RiverProfile> riverAt(
            int blockX,
            int blockZ
    ) {
        return riverGenerator.riverAt(
                blockX,
                blockZ
        );
    }

    public Optional<ClimateData> climateAt(
            int blockX,
            int blockZ
    ) {
        OptionalInt height = surfaceHeightAt(
                blockX,
                blockZ
        );

        if (height.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                climateGenerator.climateAt(
                        blockX,
                        blockZ,
                        height.getAsInt()
                )
        );
    }

    public Optional<BiomeType> biomeAt(
            int blockX,
            int blockZ
    ) {
        OptionalInt height = surfaceHeightAt(
                blockX,
                blockZ
        );

        if (height.isEmpty()) {
            return Optional.empty();
        }

        ClimateData climate = climateGenerator.climateAt(
                blockX,
                blockZ,
                height.getAsInt()
        );

        return Optional.of(
                biomeGenerator.biomeAt(
                        blockX,
                        blockZ,
                        height.getAsInt(),
                        climate
                )
        );
    }

    public List<GeographicRegion> continents() {
        return continents;
    }

    public List<WaterBody> waterBodies() {
        return waterBodies;
    }

    public List<WaterBodyLevel> waterBodyLevels() {
        return waterBodyLevels;
    }

    public int riverSegmentCount() {
        return riverGenerator.riverSegmentCount();
    }

    public int sampledRiverPointCount() {
        return riverGenerator.sampledPointCount();
    }

    public WorldConfig config() {
        return config;
    }
}
