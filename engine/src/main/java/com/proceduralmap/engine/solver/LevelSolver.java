package com.proceduralmap.engine.solver;

import com.proceduralmap.engine.physics.ActionSequence;
import com.proceduralmap.engine.world.LevelGeometry;
import com.proceduralmap.engine.world.TileMap;

public final class LevelSolver {
    public SolveResult solve(LevelGeometry geometry) {
        TileMap map = geometry.tiles();
        int goalNode = map.width() * map.height();
        int startNode = StandingNodes.nodeAt(map, geometry.start().x(), geometry.start().y());
        if (startNode == StandingNodes.NOT_STANDING) {
            return SolveResult.failed("ponto A não é uma posição em pé válida", 0, SolverStats.none());
        }

        MacroSimulator simulator = new MacroSimulator(map, geometry.goal(), goalNode);
        ReachabilityGraph graph = new ReachabilityGraph(goalNode + 1, startNode, goalNode);
        MacroExplorer explorer = new MacroExplorer(simulator, graph);
        while (graph.hasUnexpanded()) {
            explorer.expand(graph.nextUnexpanded());
        }

        SolverStats stats = new SolverStats(graph.reachableCount(), simulator.simulations(), simulator.frames());
        if (!graph.reachesGoal()) {
            return SolveResult.failed("ponto B inalcançável", 0, stats);
        }
        int trapped = graph.countTrappedNodes();
        if (trapped > 0) {
            return SolveResult.failed("soft-lock em " + trapped + " posição(ões)", trapped, stats);
        }
        return SolveResult.solved(ActionSequence.copyOf(graph.actionsToGoal()), stats);
    }
}
