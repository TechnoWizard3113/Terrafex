package com.terrafex.terrafexmod.rivers;

import com.terrafex.terrafexmod.climate.ClimateData;
import com.terrafex.terrafexmod.climate.ClimateGenerator;
import com.terrafex.terrafexmod.config.WorldConfig;
import com.terrafex.terrafexmod.terrain.TerrainHeightSampler;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.PriorityQueue;

public final class RiverGenerator implements RiverDepthSampler {

    private static final int SEA_LEVEL = 63;
    private static final int MIN_GRID_SPACING = 256;
    private static final int MAX_GRID_CELLS = 500_000;

    private static final double MIN_RIVER_ACCUMULATION = 12.0;

    private static final double MIN_RIVER_WIDTH = 4.0;
    private static final double MAX_RIVER_WIDTH = 24.0;

    private static final double MIN_RIVER_DEPTH = 2.0;
    private static final double MAX_RIVER_DEPTH = 8.0;

    private final double originX;
    private final double originZ;

    private final int gridSpacing;
    private final int gridWidth;
    private final int gridDepth;

    private final int[] downstream;
    private final double[] flowAccumulation;
    private final boolean[] riverSegments;

    private final int sampledPointCount;
    private final int riverSegmentCount;

    public RiverGenerator(
            WorldConfig config,
            TerrainHeightSampler terrainSampler,
            ClimateGenerator climateGenerator,
            int spawnX,
            int spawnZ
    ) {
        this(
                config,
                terrainSampler,
                climateGenerator,
                spawnX,
                spawnZ,
                calculateGridSpacing(config)
        );
    }

    public RiverGenerator(
            WorldConfig config,
            TerrainHeightSampler terrainSampler,
            ClimateGenerator climateGenerator,
            int spawnX,
            int spawnZ,
            int gridSpacingBlocks
    ) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        if (terrainSampler == null) {
            throw new IllegalArgumentException(
                    "Terrain sampler cannot be null."
            );
        }

        if (climateGenerator == null) {
            throw new IllegalArgumentException(
                    "Climate generator cannot be null."
            );
        }

        if (gridSpacingBlocks < 64) {
            throw new IllegalArgumentException(
                    "River grid spacing must be at least 64 blocks."
            );
        }

        double radius = config.boundaryConfig().radiusBlocks();

        if (!Double.isFinite(radius) || radius <= 0.0) {
            throw new IllegalArgumentException(
                    "World radius must be positive and finite."
            );
        }

        this.gridSpacing = gridSpacingBlocks;

        this.gridWidth = calculateGridDimension(
                radius,
                gridSpacing
        );

        this.gridDepth = gridWidth;

        long totalCells = (long) gridWidth * gridDepth;

        if (totalCells > MAX_GRID_CELLS) {
            throw new IllegalArgumentException(
                    "River grid exceeds the maximum supported size."
            );
        }

        this.originX = spawnX - radius;
        this.originZ = spawnZ - radius;

        int cellCount = (int) totalCells;

        int[] heights = new int[cellCount];
        boolean[] valid = new boolean[cellCount];

        this.downstream = new int[cellCount];
        this.flowAccumulation = new double[cellCount];
        this.riverSegments = new boolean[cellCount];

        Arrays.fill(downstream, -1);

        int validCount = 0;

        for (int row = 0; row < gridDepth; row++) {
            for (int column = 0; column < gridWidth; column++) {

                int index = indexOf(column, row);

                int blockX = worldXAt(column);
                int blockZ = worldZAt(row);

                OptionalInt sampledHeight =
                        terrainSampler.surfaceHeightAt(
                                blockX,
                                blockZ
                        );

                if (sampledHeight.isEmpty()) {
                    continue;
                }

                int height = sampledHeight.getAsInt();

                heights[index] = height;
                valid[index] = true;
                validCount++;

                if (height <= SEA_LEVEL) {
                    flowAccumulation[index] = 0.0;
                    continue;
                }

                ClimateData climate = climateGenerator.climateAt(
                        blockX,
                        blockZ,
                        height
                );

                flowAccumulation[index] = clamp(
                        climate.annualPrecipitationMm() / 1000.0,
                        0.1,
                        5.0
                );
            }
        }

        this.sampledPointCount = validCount;

        if (validCount == 0) {
            this.riverSegmentCount = 0;
            return;
        }

        int[] filledHeights = new int[cellCount];
        boolean[] visited = new boolean[cellCount];
        int[] processingOrder = new int[validCount];

        floodTerrain(
                heights,
                valid,
                filledHeights,
                visited,
                processingOrder,
                validCount
        );

        accumulateFlow(processingOrder, validCount);

        int segmentCount = 0;

        for (int index = 0; index < cellCount; index++) {

            int parent = downstream[index];

            if (
                    parent >= 0
                            && flowAccumulation[index] >= MIN_RIVER_ACCUMULATION
                            && flowAccumulation[parent] >= MIN_RIVER_ACCUMULATION
            ) {
                riverSegments[index] = true;
                segmentCount++;
            }
        }

        this.riverSegmentCount = segmentCount;
    }

    public Optional<RiverProfile> riverAt(
            int blockX,
            int blockZ
    ) {
        int approximateColumn = (int) Math.floor(
                (blockX - originX) / gridSpacing
        );

        int approximateRow = (int) Math.floor(
                (blockZ - originZ) / gridSpacing
        );

        RiverProfile nearestProfile = null;

        double nearestDistance =
                Double.POSITIVE_INFINITY;

        for (
                int row = approximateRow - 2;
                row <= approximateRow + 2;
                row++
        ) {
            for (
                    int column = approximateColumn - 2;
                    column <= approximateColumn + 2;
                    column++
            ) {
                if (!isInsideGrid(column, row)) {
                    continue;
                }

                int index = indexOf(column, row);

                if (!riverSegments[index]) {
                    continue;
                }

                int parent = downstream[index];

                int startX = worldXAt(column);
                int startZ = worldZAt(row);

                int parentColumn = parent % gridWidth;
                int parentRow = parent / gridWidth;

                int endX = worldXAt(parentColumn);
                int endZ = worldZAt(parentRow);

                double distance = distanceToSegment(
                        blockX,
                        blockZ,
                        startX,
                        startZ,
                        endX,
                        endZ
                );

                double width = calculateRiverWidth(
                        flowAccumulation[index]
                );

                if (
                        distance <= width / 2.0
                                && distance < nearestDistance
                ) {
                    nearestDistance = distance;

                    nearestProfile = new RiverProfile(
                            distance,
                            width,
                            calculateRiverDepth(
                                    flowAccumulation[index]
                            ),
                            flowAccumulation[index]
                    );
                }
            }
        }

        return Optional.ofNullable(nearestProfile);
    }

    public double riverDepthAt(int blockX, int blockZ) {
        Optional<RiverProfile> result =
                riverAt(blockX, blockZ);

        if (result.isEmpty()) {
            return 0.0;
        }

        RiverProfile profile = result.get();

        double normalizedDistance = Math.min(
                1.0,
                profile.distanceToCenterline()
                        / (profile.widthBlocks() / 2.0)
        );

        double remainingDepth = 1.0 - normalizedDistance;

        double smoothDepth = remainingDepth
                * remainingDepth
                * (3.0 - 2.0 * remainingDepth);

        return profile.depthBlocks() * smoothDepth;
    }

    public int gridSpacingBlocks() {
        return gridSpacing;
    }

    public int sampledPointCount() {
        return sampledPointCount;
    }

    public int riverSegmentCount() {
        return riverSegmentCount;
    }

    private void floodTerrain(
            int[] heights,
            boolean[] valid,
            int[] filledHeights,
            boolean[] visited,
            int[] processingOrder,
            int validCount
    ) {
        PriorityQueue<FloodNode> queue =
                new PriorityQueue<>(
                        Comparator
                                .comparingInt(FloodNode::filledHeight)
                                .thenComparingInt(FloodNode::index)
                );

        int oceanCount = 0;

        for (int index = 0; index < valid.length; index++) {
            if (valid[index] && heights[index] <= SEA_LEVEL) {
                addOutlet(
                        index,
                        heights,
                        visited,
                        filledHeights,
                        queue
                );

                oceanCount++;
            }
        }

        if (oceanCount == 0) {
            for (int row = 0; row < gridDepth; row++) {
                for (int column = 0; column < gridWidth; column++) {

                    if (
                            column != 0
                                    && row != 0
                                    && column != gridWidth - 1
                                    && row != gridDepth - 1
                    ) {
                        continue;
                    }

                    int index = indexOf(column, row);

                    if (valid[index]) {
                        addOutlet(
                                index,
                                heights,
                                visited,
                                filledHeights,
                                queue
                        );
                    }
                }
            }
        }

        int orderCount = 0;

        while (orderCount < validCount) {

            while (!queue.isEmpty()) {
                FloodNode current = queue.poll();

                int currentIndex = current.index();

                processingOrder[orderCount++] = currentIndex;

                int currentColumn =
                        currentIndex % gridWidth;

                int currentRow =
                        currentIndex / gridWidth;

                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    for (int offsetX = -1; offsetX <= 1; offsetX++) {

                        if (offsetX == 0 && offsetZ == 0) {
                            continue;
                        }

                        int neighborColumn =
                                currentColumn + offsetX;

                        int neighborRow =
                                currentRow + offsetZ;

                        if (!isInsideGrid(
                                neighborColumn,
                                neighborRow
                        )) {
                            continue;
                        }

                        int neighborIndex = indexOf(
                                neighborColumn,
                                neighborRow
                        );

                        if (
                                !valid[neighborIndex]
                                        || visited[neighborIndex]
                        ) {
                            continue;
                        }

                        visited[neighborIndex] = true;

                        filledHeights[neighborIndex] = Math.max(
                                heights[neighborIndex],
                                current.filledHeight()
                        );

                        downstream[neighborIndex] = currentIndex;

                        queue.add(
                                new FloodNode(
                                        neighborIndex,
                                        filledHeights[neighborIndex]
                                )
                        );
                    }
                }
            }

            if (orderCount >= validCount) {
                break;
            }

            int nextOutlet = findLowestUnvisited(
                    heights,
                    valid,
                    visited
            );

            if (nextOutlet < 0) {
                break;
            }

            addOutlet(
                    nextOutlet,
                    heights,
                    visited,
                    filledHeights,
                    queue
            );
        }
    }

    private void accumulateFlow(
            int[] processingOrder,
            int orderCount
    ) {
        for (int i = orderCount - 1; i >= 0; i--) {

            int index = processingOrder[i];
            int parent = downstream[index];

            if (parent >= 0) {
                flowAccumulation[parent] +=
                        flowAccumulation[index];
            }
        }
    }

    private void addOutlet(
            int index,
            int[] heights,
            boolean[] visited,
            int[] filledHeights,
            PriorityQueue<FloodNode> queue
    ) {
        if (visited[index]) {
            return;
        }

        visited[index] = true;
        filledHeights[index] = heights[index];

        queue.add(
                new FloodNode(
                        index,
                        heights[index]
                )
        );
    }

    private int findLowestUnvisited(
            int[] heights,
            boolean[] valid,
            boolean[] visited
    ) {
        int lowestIndex = -1;
        int lowestHeight = Integer.MAX_VALUE;

        for (int index = 0; index < heights.length; index++) {
            if (
                    valid[index]
                            && !visited[index]
                            && heights[index] < lowestHeight
            ) {
                lowestHeight = heights[index];
                lowestIndex = index;
            }
        }

        return lowestIndex;
    }

    private double calculateRiverWidth(double accumulation) {
        double growth = Math.log1p(
                accumulation / MIN_RIVER_ACCUMULATION
        ) / Math.log(2.0);

        return Math.min(
                MAX_RIVER_WIDTH,
                MIN_RIVER_WIDTH + growth * 2.0
        );
    }

    private double calculateRiverDepth(double accumulation) {
        double growth = Math.log1p(
                accumulation / MIN_RIVER_ACCUMULATION
        ) / Math.log(2.0);

        return Math.min(
                MAX_RIVER_DEPTH,
                MIN_RIVER_DEPTH + growth
        );
    }

    private static double distanceToSegment(
            double pointX,
            double pointZ,
            double startX,
            double startZ,
            double endX,
            double endZ
    ) {
        double segmentX = endX - startX;
        double segmentZ = endZ - startZ;

        double lengthSquared =
                segmentX * segmentX + segmentZ * segmentZ;

        if (lengthSquared == 0.0) {
            return Math.hypot(
                    pointX - startX,
                    pointZ - startZ
            );
        }

        double projection = (
                (pointX - startX) * segmentX
                        + (pointZ - startZ) * segmentZ
        ) / lengthSquared;

        projection = clamp(projection, 0.0, 1.0);

        double closestX = startX + projection * segmentX;
        double closestZ = startZ + projection * segmentZ;

        return Math.hypot(
                pointX - closestX,
                pointZ - closestZ
        );
    }

    private static int calculateGridSpacing(WorldConfig config) {
        if (config == null) {
            throw new IllegalArgumentException(
                    "World configuration cannot be null."
            );
        }

        double radius = config.boundaryConfig().radiusBlocks();

        if (!Double.isFinite(radius) || radius <= 0.0) {
            throw new IllegalArgumentException(
                    "World radius must be positive and finite."
            );
        }

        double requiredSpacing =
                (2.0 * radius)
                        / (Math.sqrt(MAX_GRID_CELLS) - 1.0);

        double roundedSpacing = Math.max(
                MIN_GRID_SPACING,
                Math.ceil(
                        requiredSpacing / MIN_GRID_SPACING
                ) * MIN_GRID_SPACING
        );

        if (roundedSpacing > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "World radius is too large for river generation."
            );
        }

        int spacing = (int) roundedSpacing;

        while (true) {
            int dimension = calculateGridDimension(
                    radius,
                    spacing
            );

            if ((long) dimension * dimension <= MAX_GRID_CELLS) {
                return spacing;
            }

            if (spacing > Integer.MAX_VALUE - MIN_GRID_SPACING) {
                throw new IllegalArgumentException(
                        "World radius is too large for river generation."
                );
            }

            spacing += MIN_GRID_SPACING;
        }
    }

    private static int calculateGridDimension(
            double radius,
            int spacing
    ) {
        double dimension =
                Math.ceil((2.0 * radius) / spacing) + 1.0;

        if (
                !Double.isFinite(dimension)
                        || dimension < 1.0
                        || dimension > Integer.MAX_VALUE
        ) {
            throw new IllegalArgumentException(
                    "Invalid river grid dimensions."
            );
        }

        return (int) dimension;
    }

    private int worldXAt(int column) {
        return checkedWorldCoordinate(
                originX + (double) column * gridSpacing
        );
    }

    private int worldZAt(int row) {
        return checkedWorldCoordinate(
                originZ + (double) row * gridSpacing
        );
    }

    private static int checkedWorldCoordinate(double coordinate) {
        long rounded = Math.round(coordinate);

        if (
                rounded < Integer.MIN_VALUE
                        || rounded > Integer.MAX_VALUE
        ) {
            throw new IllegalArgumentException(
                    "River grid coordinate exceeds block coordinate limits."
            );
        }

        return (int) rounded;
    }

    private int indexOf(int column, int row) {
        return row * gridWidth + column;
    }

    private boolean isInsideGrid(int column, int row) {
        return column >= 0
                && column < gridWidth
                && row >= 0
                && row < gridDepth;
    }

    private static double clamp(
            double value,
            double minimum,
            double maximum
    ) {
        return Math.max(
                minimum,
                Math.min(maximum, value)
        );
    }

    private record FloodNode(
            int index,
            int filledHeight
    ) {
    }
}
