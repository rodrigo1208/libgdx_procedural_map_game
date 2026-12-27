package com.proceduralmap.engine.solver;

public record SolverStats(int reachablePositions, long simulations, long simulatedFrames) {
    public static SolverStats none() {
        return new SolverStats(0, 0, 0);
    }
}
