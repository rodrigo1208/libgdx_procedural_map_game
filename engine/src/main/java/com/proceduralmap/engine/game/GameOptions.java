package com.proceduralmap.engine.game;

import com.proceduralmap.engine.generation.GeneratorSettings;

public record GameOptions(String seed, int maxSteps, GeneratorSettings generator) {
    public static final GameOptions DEFAULT = new GameOptions("0", 0, GeneratorSettings.DEFAULT);

    public GameOptions {
        if (maxSteps < 0) {
            throw new IllegalArgumentException("maxSteps deve ser um inteiro >= 0");
        }
        seed = seed == null ? "0" : seed;
        generator = generator == null ? GeneratorSettings.DEFAULT : generator;
    }

    public GameOptions withSeed(String newSeed) {
        return new GameOptions(newSeed, maxSteps, generator);
    }

    public GameOptions withSeed(long newSeed) {
        return withSeed(Long.toString(newSeed));
    }

    public GameOptions withMaxSteps(int newMaxSteps) {
        return new GameOptions(seed, newMaxSteps, generator);
    }

    public GameOptions withGenerator(GeneratorSettings newGenerator) {
        return new GameOptions(seed, maxSteps, newGenerator);
    }
}
