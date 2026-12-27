package com.proceduralmap.engine.random;

import java.util.ArrayList;
import java.util.List;

public final class Rng {
    private static final int MULBERRY_INCREMENT = 0x6d2b79f5;
    private static final double TWO_POW_32 = 4294967296.0;

    private int state;

    public Rng(int seed) {
        this.state = seed;
    }

    public static Rng fromKey(String key) {
        return new Rng(SeedHash.hash(key));
    }

    public double nextDouble() {
        state += MULBERRY_INCREMENT;
        int t = state;
        t = (t ^ (t >>> 15)) * (t | 1);
        t = (t + (t ^ (t >>> 7)) * (t | 61)) ^ t;
        return ((t ^ (t >>> 14)) & 0xffffffffL) / TWO_POW_32;
    }

    public int nextInt(int min, int max) {
        return min + (int) Math.floor(nextDouble() * (max - min + 1));
    }

    public boolean chance(double probability) {
        return nextDouble() < probability;
    }

    public <T> T pick(List<T> items) {
        return items.get((int) Math.floor(nextDouble() * items.size()));
    }

    public <T> List<T> shuffled(List<T> items) {
        List<T> result = new ArrayList<>(items);
        for (int i = result.size() - 1; i > 0; i--) {
            int j = (int) Math.floor(nextDouble() * (i + 1));
            T swap = result.get(i);
            result.set(i, result.get(j));
            result.set(j, swap);
        }
        return result;
    }
}
