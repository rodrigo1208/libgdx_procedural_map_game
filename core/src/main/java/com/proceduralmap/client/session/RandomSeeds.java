package com.proceduralmap.client.session;

import java.util.concurrent.ThreadLocalRandom;

public final class RandomSeeds {
    private static final int SEED_BOUND = 1_000_000;

    private RandomSeeds() {
    }

    public static String next() {
        return Integer.toString(ThreadLocalRandom.current().nextInt(SEED_BOUND));
    }
}
