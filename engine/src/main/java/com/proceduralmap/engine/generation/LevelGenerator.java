package com.proceduralmap.engine.generation;

import com.proceduralmap.engine.level.Level;
import com.proceduralmap.engine.random.Rng;
import com.proceduralmap.engine.random.SeedHash;
import com.proceduralmap.engine.solver.LevelSolver;
import com.proceduralmap.engine.solver.SolutionVerifier;
import com.proceduralmap.engine.solver.SolveResult;

public final class LevelGenerator {
    private final GeneratorSettings settings;
    private final LevelSolver solver = new LevelSolver();

    public LevelGenerator() {
        this(GeneratorSettings.DEFAULT);
    }

    public LevelGenerator(GeneratorSettings settings) {
        this.settings = settings;
    }

    public GeneratorSettings settings() {
        return settings;
    }

    public Level generate(String seed) {
        String seedKey = SeedHash.normalize(seed);
        String lastFailure = "nenhuma tentativa";
        for (int attempt = 0; attempt < settings.maxAttempts(); attempt++) {
            Rng rng = Rng.fromKey(seedKey + "#" + attempt);
            LevelDraft draft = new LevelBuilder(rng, settings).build();
            SolveResult result = solver.solve(draft.geometry());
            if (!result.solvable()) {
                lastFailure = result.failureReason();
                continue;
            }
            if (!SolutionVerifier.reachesGoalOnLastFrame(draft.geometry(), result.solution())) {
                lastFailure = "replay da solução não chegou ao B";
                continue;
            }
            return new Level(seedKey, draft.geometry(), draft.rooms(), result.solution(), attempt + 1, result.stats());
        }
        throw new LevelGenerationException("Não foi possível gerar uma fase válida para a seed \"" + seedKey + "\" em "
                + settings.maxAttempts() + " tentativas (último motivo: " + lastFailure + ").");
    }
}
