package com.proceduralmap.engine.solver;

import static com.proceduralmap.engine.solver.SolverSettings.DIRECTION_SWITCH_FRAMES;
import static com.proceduralmap.engine.solver.SolverSettings.DOUBLE_JUMP_FRAMES;
import static com.proceduralmap.engine.solver.SolverSettings.JUMP_DIRECTIONS;
import static com.proceduralmap.engine.solver.SolverSettings.NONE;
import static com.proceduralmap.engine.solver.SolverSettings.WALK_DIRECTIONS;

final class MacroExplorer {
    private final MacroSimulator simulator;
    private final ReachabilityGraph graph;
    private final int[] doubleJumpOptions = new int[DOUBLE_JUMP_FRAMES.length + 1];
    private final int[] freeFramesByOption = new int[DOUBLE_JUMP_FRAMES.length + 1];

    MacroExplorer(MacroSimulator simulator, ReachabilityGraph graph) {
        this.simulator = simulator;
        this.graph = graph;
    }

    void expand(int node) {
        exploreWalks(node);
        for (int direction : JUMP_DIRECTIONS) {
            exploreJumps(node, direction);
        }
    }

    private void exploreWalks(int node) {
        for (int direction : WALK_DIRECTIONS) {
            record(node, simulator.walk(node, direction, true));
            if (simulator.fell()) {
                record(node, simulator.walk(node, direction, false));
            }
        }
    }

    private void exploreJumps(int node, int initialDirection) {
        int options = exploreDoubleJumpTimings(node, initialDirection);
        for (int option = 0; option < options; option++) {
            for (int switchFrame : DIRECTION_SWITCH_FRAMES) {
                if (switchFrame > freeFramesByOption[option]) {
                    break;
                }
                for (int switchedDirection : JUMP_DIRECTIONS) {
                    if (switchedDirection != initialDirection) {
                        record(node, simulator.jump(node, initialDirection, switchFrame, switchedDirection, doubleJumpOptions[option]));
                    }
                }
            }
        }
    }

    private int exploreDoubleJumpTimings(int node, int initialDirection) {
        record(node, simulator.jump(node, initialDirection, NONE, 0, NONE));
        int baseFreeFrames = simulator.freeFrames();
        doubleJumpOptions[0] = NONE;
        freeFramesByOption[0] = baseFreeFrames;
        int options = 1;
        for (int doubleJumpFrame : DOUBLE_JUMP_FRAMES) {
            if (doubleJumpFrame > baseFreeFrames) {
                break;
            }
            record(node, simulator.jump(node, initialDirection, NONE, 0, doubleJumpFrame));
            doubleJumpOptions[options] = doubleJumpFrame;
            freeFramesByOption[options] = simulator.freeFrames();
            options++;
        }
        return options;
    }

    private void record(int from, int to) {
        if (to != MacroSimulator.FAILED) {
            graph.connect(from, to, simulator::recordedActions);
        }
    }
}
