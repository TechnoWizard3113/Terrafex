package com.terrafex.terrafexmod.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.terrafex.terrafexmod.biomes.BiomeType;
import com.terrafex.terrafexmod.config.ContinentalDistribution;
import com.terrafex.terrafexmod.config.WorldBoundaryConfig;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.continents.ContinentalGenerator;
import com.terrafex.terrafexmod.geography.GeographicRegion;
import com.terrafex.terrafexmod.world.TerrafexGenerationPipeline;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.server.level.WorldGenRegion;

import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class TerrafexChunkGenerator extends ChunkGenerator {

    private static final int SEA_LEVEL = 63;
    private static final int OCEAN_FLOOR_DEPTH = 15;

    public static final MapCodec<TerrafexChunkGenerator> CODEC =
            RecordCodecBuilder.mapCodec(instance ->
                    instance.group(
                            BiomeSource.CODEC
                                    .fieldOf("biome_source")
                                    .forGetter(
                                            TerrafexChunkGenerator::getBiomeSource
                                    ),

                            NoiseGeneratorSettings.CODEC
                                    .fieldOf("settings")
                                    .forGetter(
                                            TerrafexChunkGenerator::generatorSettings
                                    )
                    ).apply(
                            instance,
                            TerrafexChunkGenerator::new
                    )
            );

    private final Holder<NoiseGeneratorSettings> settings;

    private final NoiseBasedChunkGenerator vanillaGenerator;

    private volatile PipelineCache pipelineCache;

    public TerrafexChunkGenerator(
            BiomeSource biomeSource,
            Holder<NoiseGeneratorSettings> settings
    ) {
        super(biomeSource);

        if (settings == null) {
            throw new IllegalArgumentException(
                    "Noise generator settings cannot be null."
            );
        }

        this.settings = settings;

        this.vanillaGenerator = new NoiseBasedChunkGenerator(
                biomeSource,
                settings
        );
    }

    public Holder<NoiseGeneratorSettings> generatorSettings() {
        return settings;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(
            ChunkAccess chunk,
            Blender blender,
            RandomState randomState,
            StructureManager structureManager,
            WorldGenRegion carverBiomeRegion,
            Set<Holder<Biome>> possibleBiomes
    ) {
        return vanillaGenerator.buildTerrain(
                chunk,
                blender,
                randomState,
                structureManager,
                carverBiomeRegion,
                possibleBiomes
        ).thenApply(generatedChunk -> {

            TerrafexGenerationPipeline pipeline =
                    getPipeline(randomState.seed());

            applyTerrafexTerrain(
                    generatedChunk,
                    randomState,
                    pipeline
            );

            return generatedChunk;
        });
    }

    @Override
    public NoiseColumn getBaseColumn(
            int x,
            int z,
            net.minecraft.world.level.LevelHeightAccessor heightAccessor,
            RandomState randomState
    ) {
        return vanillaGenerator.getBaseColumn(
                x,
                z,
                heightAccessor,
                randomState
        );
    }

    @Override
    public int getGenDepth() {
        return vanillaGenerator.getGenDepth();
    }

    @Override
    public int getMinY() {
        return vanillaGenerator.getMinY();
    }

    @Override
    public int getSeaLevel() {
        return vanillaGenerator.getSeaLevel();
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion worldGenRegion) {
        vanillaGenerator.spawnOriginalMobs(worldGenRegion);
    }

    @Override
    public void addDebugScreenInfo(
            BiConsumer<String, String> addFact,
            RandomState randomState,
            BlockPos feetPos,
            net.minecraft.world.level.levelgen.densityfunction.SamplerContext samplerContext
    ) {
        vanillaGenerator.addDebugScreenInfo(
                addFact,
                randomState,
                feetPos,
                samplerContext
        );
    }

    private void applyTerrafexTerrain(
            ChunkAccess chunk,
            RandomState randomState,
            TerrafexGenerationPipeline pipeline
    ) {
        ChunkPos chunkPos = chunk.getPos();

        int minY = chunk.getMinY();
        int maxY = chunk.getMaxY();

        TerrafexCaveGenerator caveGenerator =
                new TerrafexCaveGenerator(randomState.seed());

        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {

                int worldX = chunkPos.getMinBlockX() + localX;
                int worldZ = chunkPos.getMinBlockZ() + localZ;

                OptionalInt sampledHeight =
                        pipeline.surfaceHeightAt(worldX, worldZ);

                // Empty means this coordinate remains vanilla terrain.
                if (sampledHeight.isEmpty()) {
                    continue;
                }

                BiomeType biome = pipeline.biomeAt(
                        worldX,
                        worldZ
                ).orElse(BiomeType.GRASSLAND);

                int targetHeight = sampledHeight.getAsInt();

                if (biome == BiomeType.OCEAN) {
                    targetHeight = SEA_LEVEL - OCEAN_FLOOR_DEPTH;
                }

                targetHeight = Math.max(
                        minY + 4,
                        Math.min(maxY - 2, targetHeight)
                );

                OptionalInt inlandWaterSurface =
                        pipeline.waterSurfaceHeightAt(worldX, worldZ);

                boolean hasInlandWater =
                        inlandWaterSurface.isPresent();

                boolean isRiver =
                        !hasInlandWater
                                && pipeline.riverAt(worldX, worldZ).isPresent();

                int waterLevel = Integer.MIN_VALUE;

                if (hasInlandWater) {
                    waterLevel = inlandWaterSurface.getAsInt();
                } else if (biome == BiomeType.OCEAN) {
                    waterLevel = SEA_LEVEL;
                } else if (isRiver) {
                    int riverDepth = (int) Math.round(
                            pipeline.riverDepthAt(worldX, worldZ)
                    );

                    waterLevel = targetHeight
                            + Math.max(0, riverDepth - 1);
                }

                NoiseColumn vanillaColumn =
                        vanillaGenerator.getBaseColumn(
                                worldX,
                                worldZ,
                                chunk,
                                randomState
                        );

                int vanillaSurface =
                        vanillaColumn.findTopSolidBlockY();

                if (vanillaSurface < minY) {
                    vanillaSurface = minY - 1;
                }

// Add terrain above the original vanilla surface.
// Carve deterministic cave passages into the additional stone.
                boolean cavesAllowed =
                        biome != BiomeType.OCEAN
                                && !hasInlandWater
                                && !isRiver;

                for (
                        int y = Math.max(minY, vanillaSurface + 1);
                        y < targetHeight - 3;
                        y++
                ) {
                    boolean carve = cavesAllowed
                            && caveGenerator.shouldCarve(
                            worldX,
                            y,
                            worldZ,
                            targetHeight,
                            minY
                    );

                    setBlock(
                            chunk,
                            worldX,
                            y,
                            worldZ,
                            carve
                                    ? Blocks.AIR.defaultBlockState()
                                    : Blocks.STONE.defaultBlockState()
                    );
                }

                BlockState filler = fillerBlockFor(
                        biome,
                        hasInlandWater,
                        isRiver
                );

                BlockState surface = surfaceBlockFor(
                        biome,
                        hasInlandWater,
                        isRiver
                );

                for (
                        int y = Math.max(minY, targetHeight - 3);
                        y < targetHeight;
                        y++
                ) {
                    setBlock(
                            chunk,
                            worldX,
                            y,
                            worldZ,
                            filler
                    );
                }

                setBlock(
                        chunk,
                        worldX,
                        targetHeight,
                        worldZ,
                        surface
                );

                // Fill the water body and clear blocks above it.
                for (
                        int y = targetHeight + 1;
                        y < maxY;
                        y++
                ) {
                    BlockState state = y <= waterLevel
                            ? Blocks.WATER.defaultBlockState()
                            : Blocks.AIR.defaultBlockState();

                    setBlock(
                            chunk,
                            worldX,
                            y,
                            worldZ,
                            state
                    );
                }
            }
        }
    }

    private static void setBlock(
            ChunkAccess chunk,
            int x,
            int y,
            int z,
            BlockState state
    ) {
        chunk.setBlockState(
                new BlockPos(x, y, z),
                state,
                0
        );
    }

    private static BlockState surfaceBlockFor(
            BiomeType biome,
            boolean hasInlandWater,
            boolean isRiver
    ) {
        if (hasInlandWater || isRiver) {
            return Blocks.GRAVEL.defaultBlockState();
        }

        return switch (biome) {
            case OCEAN, DESERT ->
                    Blocks.SAND.defaultBlockState();

            case TUNDRA, SNOWY_MOUNTAINS ->
                    Blocks.SNOW_BLOCK.defaultBlockState();

            case MOUNTAINS ->
                    Blocks.STONE.defaultBlockState();

            default ->
                    Blocks.GRASS_BLOCK.defaultBlockState();
        };
    }

    private static BlockState fillerBlockFor(
            BiomeType biome,
            boolean hasInlandWater,
            boolean isRiver
    ) {
        if (hasInlandWater || isRiver) {
            return Blocks.GRAVEL.defaultBlockState();
        }

        return switch (biome) {
            case OCEAN, DESERT ->
                    Blocks.SAND.defaultBlockState();

            case MOUNTAINS, SNOWY_MOUNTAINS ->
                    Blocks.STONE.defaultBlockState();

            default ->
                    Blocks.DIRT.defaultBlockState();
        };
    }

    private TerrafexGenerationPipeline getPipeline(long worldSeed) {
        PipelineCache current = pipelineCache;

        if (current != null && current.seed() == worldSeed) {
            return current.pipeline();
        }

        synchronized (this) {
            current = pipelineCache;

            if (current != null && current.seed() == worldSeed) {
                return current.pipeline();
            }

            WorldConfig config = createDevelopmentConfig(worldSeed);

            List<GeographicRegion> continents =
                    new ContinentalGenerator(config).generate();

            TerrafexGenerationPipeline pipeline =
                    new TerrafexGenerationPipeline(
                            config,
                            continents,
                            0,
                            0
                    );

            pipelineCache = new PipelineCache(
                    worldSeed,
                    pipeline
            );

            return pipeline;
        }
    }

    private static WorldConfig createDevelopmentConfig(long seed) {
        return new WorldConfig(
                seed,
                55.0,
                1,
                ContinentalDistribution.HYBRID,
                WorldBoundaryConfig.defaultConfig(),
                20.0,
                12.0,
                35.0,
                15.0,
                40.0,
                10.0
        );
    }

    private record PipelineCache(
            long seed,
            TerrafexGenerationPipeline pipeline
    ) {
    }
}
