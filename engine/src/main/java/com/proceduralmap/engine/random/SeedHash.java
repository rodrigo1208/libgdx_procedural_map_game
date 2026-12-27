package com.proceduralmap.engine.random;

public final class SeedHash {
    private static final int FNV_OFFSET_BASIS = 0x811c9dc5;
    private static final int FNV_PRIME = 0x01000193;
    private static final int AVALANCHE_FIRST = 0x85ebca6b;
    private static final int AVALANCHE_SECOND = 0xc2b2ae35;

    private SeedHash() {
    }

    public static String normalize(String seed) {
        return seed == null ? "0" : seed.strip();
    }

    public static int hash(String text) {
        int h = FNV_OFFSET_BASIS;
        for (int i = 0; i < text.length(); i++) {
            h ^= text.charAt(i);
            h *= FNV_PRIME;
        }
        h ^= h >>> 16;
        h *= AVALANCHE_FIRST;
        h ^= h >>> 13;
        h *= AVALANCHE_SECOND;
        h ^= h >>> 16;
        return h;
    }
}
