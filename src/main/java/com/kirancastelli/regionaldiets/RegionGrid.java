package com.kirancastelli.regionaldiets;

record RegionGrid(int size, int originX, int originZ) {
    private static final int SAMPLE_SPACING = 8;
    private static final int SAMPLE_OFFSET = 4;
    static final int SAMPLES_PER_CHUNK = 4;

    Cell cellAt(int blockX, int blockZ) {
        return new Cell(Math.floorDiv((long) blockX - originX, size), Math.floorDiv((long) blockZ - originZ, size));
    }

    Bounds bounds(Cell cell) {
        long minX = originX + cell.x() * size;
        long minZ = originZ + cell.z() * size;
        return new Bounds(minX, minZ, minX + size, minZ + size);
    }

    static int sampleX(int index) {
        return SAMPLE_OFFSET + index % 2 * SAMPLE_SPACING;
    }

    static int sampleZ(int index) {
        return SAMPLE_OFFSET + index / 2 * SAMPLE_SPACING;
    }

    private static long sampleColumns(long min, long maxExclusive) {
        return Math.floorDiv(maxExclusive - 1 - SAMPLE_OFFSET, SAMPLE_SPACING)
            - Math.floorDiv(min - 1 - SAMPLE_OFFSET, SAMPLE_SPACING);
    }

    record Cell(long x, long z) {
    }

    record Bounds(long minX, long minZ, long maxXExclusive, long maxZExclusive) {
        long possibleSamples() {
            return sampleColumns(minX, maxXExclusive) * sampleColumns(minZ, maxZExclusive);
        }
    }
}
