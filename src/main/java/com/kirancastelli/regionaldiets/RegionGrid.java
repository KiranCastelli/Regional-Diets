package com.kirancastelli.regionaldiets;

record RegionGrid(int size, int originX, int originZ, int spacing) {
    static final int DEFAULT_SPACING = 8;

    static boolean supportsSpacing(int spacing) {
        return spacing == 4 || spacing == 8 || spacing == 16;
    }

    static int samplesPerChunk(int spacing) {
        int axis = 16 / spacing;
        return axis * axis;
    }

    Cell cellAt(int blockX, int blockZ) {
        return new Cell(Math.floorDiv((long) blockX - originX, size), Math.floorDiv((long) blockZ - originZ, size));
    }

    Bounds bounds(Cell cell) {
        long minX = originX + cell.x() * size;
        long minZ = originZ + cell.z() * size;
        return new Bounds(minX, minZ, minX + size, minZ + size, spacing);
    }

    static int sampleX(int index, int spacing) {
        return spacing / 2 + index % (16 / spacing) * spacing;
    }

    static int sampleZ(int index, int spacing) {
        return spacing / 2 + index / (16 / spacing) * spacing;
    }

    private static long sampleColumns(long min, long maxExclusive, int spacing) {
        return Math.floorDiv(maxExclusive - 1 - spacing / 2, spacing)
            - Math.floorDiv(min - 1 - spacing / 2, spacing);
    }

    record Cell(long x, long z) {
    }

    record Bounds(long minX, long minZ, long maxXExclusive, long maxZExclusive, int spacing) {
        long possibleSamples() {
            return sampleColumns(minX, maxXExclusive, spacing) * sampleColumns(minZ, maxZExclusive, spacing);
        }
    }
}
