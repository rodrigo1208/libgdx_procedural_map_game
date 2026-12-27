package com.proceduralmap.engine.solver;

import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_HEIGHT;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_WIDTH;
import static com.proceduralmap.engine.solver.SolverSettings.MAX_MACRO_FRAMES;
import static com.proceduralmap.engine.solver.SolverSettings.MAX_SETTLE_STEPS;
import static com.proceduralmap.engine.solver.SolverSettings.NONE;
import static com.proceduralmap.engine.solver.SolverSettings.WALK_FRAMES;
import static com.proceduralmap.engine.world.TileMap.TILE_SIZE;

import com.proceduralmap.engine.physics.Action;
import com.proceduralmap.engine.physics.Player;
import com.proceduralmap.engine.physics.PlayerPhysics;
import com.proceduralmap.engine.world.Rect;
import com.proceduralmap.engine.world.TileMap;
import java.util.Arrays;

final class MacroSimulator {
    static final int FAILED = -1;

    private final TileMap map;
    private final Rect goal;
    private final int goalNode;
    private final Player player = new Player(0, 0);
    private final byte[] actions = new byte[MAX_MACRO_FRAMES + MAX_SETTLE_STEPS + 1];
    private int length;
    private int freeFrames;
    private boolean fell;
    private long simulations;
    private long frames;

    MacroSimulator(TileMap map, Rect goal, int goalNode) {
        this.map = map;
        this.goal = goal;
        this.goalNode = goalNode;
    }

    int walk(int startNode, int direction, boolean holdWhileFalling) {
        begin(startNode);
        fell = false;
        for (int t = 0; t < MAX_MACRO_FRAMES; t++) {
            perform(Action.of(fell && !holdWhileFalling ? 0 : direction, false));
            if (touchesGoal()) {
                return finish(t, goalNode);
            }
            if (!player.onGround()) {
                fell = true;
            } else if (fell || t >= WALK_FRAMES - 1) {
                return finish(t, settle());
            }
        }
        return finish(MAX_MACRO_FRAMES, FAILED);
    }

    int jump(int startNode, int initialDirection, int switchFrame, int switchedDirection, int doubleJumpFrame) {
        begin(startNode);
        for (int t = 0; t < MAX_MACRO_FRAMES; t++) {
            int direction = switchFrame != NONE && t >= switchFrame ? switchedDirection : initialDirection;
            perform(Action.of(direction, t == 0 || t == doubleJumpFrame));
            if (touchesGoal()) {
                return finish(t, goalNode);
            }
            if (t > 0 && player.onGround()) {
                return finish(t, settle());
            }
        }
        return finish(MAX_MACRO_FRAMES, FAILED);
    }

    boolean fell() {
        return fell;
    }

    int freeFrames() {
        return freeFrames;
    }

    byte[] recordedActions() {
        return Arrays.copyOf(actions, length);
    }

    long simulations() {
        return simulations;
    }

    long frames() {
        return frames;
    }

    private void begin(int startNode) {
        player.placeStanding(StandingNodes.x(map, startNode), StandingNodes.y(map, startNode));
        length = 0;
        simulations++;
    }

    private int finish(int frame, int result) {
        freeFrames = frame;
        return result;
    }

    private void perform(Action action) {
        PlayerPhysics.step(map, player, action);
        actions[length++] = (byte) action.index();
        frames++;
    }

    private boolean touchesGoal() {
        return PlayerPhysics.touches(player, goal);
    }

    private int settle() {
        double groundRow = (player.y() + PLAYER_HEIGHT) / TILE_SIZE;
        if (groundRow != Math.floor(groundRow)) {
            return FAILED;
        }
        int row = (int) groundRow;
        int column = supportingColumn(row);
        if (column == FAILED) {
            return FAILED;
        }
        double target = column * TILE_SIZE + StandingNodes.CENTER_OFFSET;
        int direction = (int) Math.signum(target - player.x());
        for (int step = 0; player.x() != target; step++) {
            if (step > MAX_SETTLE_STEPS) {
                return FAILED;
            }
            perform(Action.of(direction, false));
            if (touchesGoal()) {
                return goalNode;
            }
            if (!player.onGround()) {
                return FAILED;
            }
        }
        if (player.y() + PLAYER_HEIGHT != row * TILE_SIZE) {
            return FAILED;
        }
        return StandingNodes.node(map, column, row);
    }

    private int supportingColumn(int groundRow) {
        int center = (int) Math.floor((player.x() + PLAYER_WIDTH / 2.0) / TILE_SIZE);
        if (map.isSolid(center, groundRow)) {
            return center;
        }
        int left = (int) Math.floor(player.x() / TILE_SIZE);
        int right = (int) Math.floor((player.x() + PLAYER_WIDTH - 1) / TILE_SIZE);
        int other = left != center ? left : right;
        return map.isSolid(other, groundRow) ? other : FAILED;
    }
}
