package com.proceduralmap.engine.solver;

import com.proceduralmap.engine.physics.ActionSequence;

public record SolveResult(boolean solvable, String failureReason, ActionSequence solution, int trappedPositions, SolverStats stats) {
    static SolveResult solved(ActionSequence solution, SolverStats stats) {
        return new SolveResult(true, null, solution, 0, stats);
    }

    static SolveResult failed(String reason, int trappedPositions, SolverStats stats) {
        return new SolveResult(false, reason, ActionSequence.empty(), trappedPositions, stats);
    }
}
