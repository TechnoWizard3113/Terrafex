package com.terrafex.terrafexmod.worldgen;

public final class TerrafexCaveGenerator {

    private static final int MIN_CAVE_DEPTH = 10;
    private static final int MAX_CAVE_DEPTH = 180;
    private static final int MIN_BOTTOM_CLEARANCE = 8;

    private static final double WARP_FREQUENCY = 0.0045;
    private static final double TUNNEL_FREQUENCY_XZ = 0.021;
    private static final double TUNNEL_FREQUENCY_Y = 0.028;
    private static final double DETAIL_FREQUENCY = 0.052;
    private static final double CAVERN_FREQUENCY_XZ = 0.007;
    private static final double CAVERN_FREQUENCY_Y = 0.009;

    private final long warpSeedX;
    private final long warpSeedY;
    private final long warpSeedZ;
    private final long tunnelSeed;
    private final long detailSeed;
    private final long cavernSeed;

    public TerrafexCaveGenerator(long worldSeed) {
        this.warpSeedX = mixSeed(worldSeed + 0x13A5BA1DL);
        this.warpSeedY = mixSeed(worldSeed + 0x27D4EB2FL);
        this.warpSeedZ = mixSeed(worldSeed + 0x51ED270BL);
        this.tunnelSeed = mixSeed(worldSeed + 0x632BE59BL);
        this.detailSeed = mixSeed(worldSeed + 0x7F4A7C15L);
        this.cavernSeed = mixSeed(worldSeed + 0x94D049BBL);
    }

    public boolean shouldCarve(
            int x,
            int y,
            int z,
            int surfaceHeight,
            int minY
    ) {
        int depth = surfaceHeight - y;

        if (y <= minY + MIN_BOTTOM_CLEARANCE) {
            return false;
        }

        if (depth < MIN_CAVE_DEPTH || depth > MAX_CAVE_DEPTH) {
            return false;
        }

        double warpX = noise3D(
                x * WARP_FREQUENCY,
                y * WARP_FREQUENCY,
                z * WARP_FREQUENCY,
                warpSeedX
        ) * 10.0;

        double warpY = noise3D(
                x * WARP_FREQUENCY,
                y * WARP_FREQUENCY,
                z * WARP_FREQUENCY,
                warpSeedY
        ) * 6.0;

        double warpZ = noise3D(
                x * WARP_FREQUENCY,
                y * WARP_FREQUENCY,
                z * WARP_FREQUENCY,
                warpSeedZ
        ) * 10.0;

        double tunnelNoise = noise3D(
                (x + warpX) * TUNNEL_FREQUENCY_XZ,
                (y + warpY) * TUNNEL_FREQUENCY_Y,
                (z + warpZ) * TUNNEL_FREQUENCY_XZ,
                tunnelSeed
        );

        double detailNoise = noise3D(
                x * DETAIL_FREQUENCY,
                y * DETAIL_FREQUENCY,
                z * DETAIL_FREQUENCY,
                detailSeed
        );

        double tunnelWidth =
                0.045 + ((detailNoise + 1.0) * 0.5) * 0.025;

        boolean tunnel = Math.abs(tunnelNoise) < tunnelWidth;

        double cavernNoise = noise3D(
                x * CAVERN_FREQUENCY_XZ,
                y * CAVERN_FREQUENCY_Y,
                z * CAVERN_FREQUENCY_XZ,
                cavernSeed
        );

        boolean cavern =
                cavernNoise > 0.58
                        && detailNoise > -0.20;

        return tunnel || cavern;
    }

    private static double noise3D(
            double x,
            double y,
            double z,
            long seed
    ) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        int z0 = (int) Math.floor(z);

        int x1 = x0 + 1;
        int y1 = y0 + 1;
        int z1 = z0 + 1;

        double dx = x - x0;
        double dy = y - y0;
        double dz = z - z0;

        double u = fade(dx);
        double v = fade(dy);
        double w = fade(dz);

        double n000 = gradient(
                hash(x0, y0, z0, seed),
                dx, dy, dz
        );

        double n100 = gradient(
                hash(x1, y0, z0, seed),
                dx - 1.0, dy, dz
        );

        double n010 = gradient(
                hash(x0, y1, z0, seed),
                dx, dy - 1.0, dz
        );

        double n110 = gradient(
                hash(x1, y1, z0, seed),
                dx - 1.0, dy - 1.0, dz
        );

        double n001 = gradient(
                hash(x0, y0, z1, seed),
                dx, dy, dz - 1.0
        );

        double n101 = gradient(
                hash(x1, y0, z1, seed),
                dx - 1.0, dy, dz - 1.0
        );

        double n011 = gradient(
                hash(x0, y1, z1, seed),
                dx, dy - 1.0, dz - 1.0
        );

        double n111 = gradient(
                hash(x1, y1, z1, seed),
                dx - 1.0, dy - 1.0, dz - 1.0
        );

        double nx00 = lerp(u, n000, n100);
        double nx10 = lerp(u, n010, n110);
        double nx01 = lerp(u, n001, n101);
        double nx11 = lerp(u, n011, n111);

        double nxy0 = lerp(v, nx00, nx10);
        double nxy1 = lerp(v, nx01, nx11);

        return lerp(w, nxy0, nxy1);
    }

    private static double gradient(
            int hash,
            double x,
            double y,
            double z
    ) {
        int h = hash & 15;

        double u = h < 8 ? x : y;

        double v = h < 4
                ? y
                : (h == 12 || h == 14 ? x : z);

        double first = (h & 1) == 0 ? u : -u;
        double second = (h & 2) == 0 ? v : -v;

        return first + second;
    }

    private static int hash(
            int x,
            int y,
            int z,
            long seed
    ) {
        long value = seed;

        value ^= (long) x * 0x9E3779B97F4A7C15L;
        value = Long.rotateLeft(value, 21);

        value ^= (long) y * 0xC2B2AE3D27D4EB4FL;
        value = Long.rotateLeft(value, 17);

        value ^= (long) z * 0x165667B19E3779F9L;

        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;

        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;

        value ^= value >>> 31;

        return (int) (value ^ (value >>> 32));
    }

    private static long mixSeed(long value) {
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;

        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;

        value ^= value >>> 31;

        return value;
    }

    private static double fade(double value) {
        return value * value * value
                * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(
            double amount,
            double start,
            double end
    ) {
        return start + amount * (end - start);
    }
}