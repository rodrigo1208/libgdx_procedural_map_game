package com.proceduralmap.engine.solver;

import static com.proceduralmap.engine.physics.PhysicsConstants.MOVE_SPEED;
import static com.proceduralmap.engine.world.TileMap.TILE_SIZE;

final class SolverSettings {
    static final int MAX_MACRO_FRAMES = 300;
    static final int WALK_FRAMES = (int) (TILE_SIZE / MOVE_SPEED);
    static final int MAX_SETTLE_STEPS = TILE_SIZE;
    static final int[] WALK_DIRECTIONS = {-1, 1};
    static final int[] JUMP_DIRECTIONS = {0, -1, 1};
    static final int[] DOUBLE_JUMP_FRAMES = {3, 7, 11, 15, 20};
    static final int[] DIRECTION_SWITCH_FRAMES = {4, 8, 14, 22};
    static final int NONE = -1;

    private SolverSettings() {
    }
}
