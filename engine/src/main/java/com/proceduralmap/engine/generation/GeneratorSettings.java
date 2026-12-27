package com.proceduralmap.engine.generation;

public record GeneratorSettings(
        int gridColumns,
        int gridRows,
        int maxAttempts,
        double verticalChance,
        int minBranches,
        int maxBranches) {

    public static final GeneratorSettings DEFAULT = new GeneratorSettings(6, 4, 40, 0.75, 2, 5);

    public GeneratorSettings {
        if (gridColumns < 2 || gridRows < 1) {
            throw new IllegalArgumentException("A grade de salas precisa ter pelo menos 2 × 1 salas.");
        }
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("É preciso permitir pelo menos 1 tentativa de geração.");
        }
        if (verticalChance < 0 || verticalChance > 1) {
            throw new IllegalArgumentException("verticalChance precisa estar entre 0 e 1.");
        }
        if (minBranches < 0 || maxBranches < minBranches) {
            throw new IllegalArgumentException("O intervalo de ramos sem saída é inválido.");
        }
    }

    public GeneratorSettings withGrid(int columns, int rows) {
        return new GeneratorSettings(columns, rows, maxAttempts, verticalChance, minBranches, maxBranches);
    }

    public GeneratorSettings withMaxAttempts(int attempts) {
        return new GeneratorSettings(gridColumns, gridRows, attempts, verticalChance, minBranches, maxBranches);
    }
}
