package com.proceduralmap.engine.physics;

import static com.proceduralmap.engine.physics.PhysicsConstants.DOUBLE_JUMP_VELOCITY;
import static com.proceduralmap.engine.physics.PhysicsConstants.GRAVITY;
import static com.proceduralmap.engine.physics.PhysicsConstants.JUMP_VELOCITY;
import static com.proceduralmap.engine.physics.PhysicsConstants.MAX_FALL_SPEED;
import static com.proceduralmap.engine.physics.PhysicsConstants.MAX_JUMPS;
import static com.proceduralmap.engine.physics.PhysicsConstants.MOVE_SPEED;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_HEIGHT;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_WIDTH;
import static com.proceduralmap.engine.world.TileMap.TILE_SIZE;

import com.proceduralmap.engine.world.Rect;
import com.proceduralmap.engine.world.TileMap;

public final class PlayerPhysics {
    private PlayerPhysics() {
    }

    public static void step(TileMap map, Player player, Action action) {
        boolean jumpPressed = action.jump() && !player.jumpHeld;
        player.jumpHeld = action.jump();
        if (jumpPressed) {
            startJump(player);
        }
        player.vx = action.direction() * MOVE_SPEED;
        player.vy = Math.min(player.vy + GRAVITY, MAX_FALL_SPEED);
        moveHorizontally(map, player);
        moveVertically(map, player);
        updateJumpCount(player);
    }

    public static boolean touches(Player player, Rect rect) {
        return player.x < rect.x() + rect.width()
                && player.x + PLAYER_WIDTH > rect.x()
                && player.y < rect.y() + rect.height()
                && player.y + PLAYER_HEIGHT > rect.y();
    }

    private static void startJump(Player player) {
        if (player.onGround) {
            player.vy = JUMP_VELOCITY;
            player.jumpsUsed = 1;
            player.onGround = false;
        } else if (player.jumpsUsed < MAX_JUMPS) {
            player.vy = DOUBLE_JUMP_VELOCITY;
            player.jumpsUsed = MAX_JUMPS;
        }
    }

    private static void updateJumpCount(Player player) {
        if (player.onGround) {
            player.jumpsUsed = 0;
        } else if (player.jumpsUsed == 0) {
            player.jumpsUsed = 1;
        }
    }

    private static void moveHorizontally(TileMap map, Player player) {
        if (player.vx == 0) {
            return;
        }
        player.x += player.vx;
        int top = firstTile(player.y);
        int bottom = lastTile(player.y + PLAYER_HEIGHT);
        if (player.vx > 0) {
            int column = lastTile(player.x + PLAYER_WIDTH);
            if (anySolidInColumn(map, column, top, bottom)) {
                player.x = column * TILE_SIZE - PLAYER_WIDTH;
            }
        } else {
            int column = firstTile(player.x);
            if (anySolidInColumn(map, column, top, bottom)) {
                player.x = (column + 1) * TILE_SIZE;
            }
        }
    }

    private static void moveVertically(TileMap map, Player player) {
        player.onGround = false;
        if (player.vy == 0) {
            return;
        }
        player.y += player.vy;
        int left = firstTile(player.x);
        int right = lastTile(player.x + PLAYER_WIDTH);
        if (player.vy > 0) {
            int row = lastTile(player.y + PLAYER_HEIGHT);
            if (anySolidInRow(map, row, left, right)) {
                player.y = row * TILE_SIZE - PLAYER_HEIGHT;
                player.vy = 0;
                player.onGround = true;
            }
        } else {
            int row = firstTile(player.y);
            if (anySolidInRow(map, row, left, right)) {
                player.y = (row + 1) * TILE_SIZE;
                player.vy = 0;
            }
        }
    }

    private static int firstTile(double position) {
        return (int) Math.floor(position / TILE_SIZE);
    }

    private static int lastTile(double edge) {
        return (int) Math.ceil(edge / TILE_SIZE) - 1;
    }

    private static boolean anySolidInColumn(TileMap map, int column, int fromRow, int toRow) {
        for (int row = fromRow; row <= toRow; row++) {
            if (map.isSolid(column, row)) {
                return true;
            }
        }
        return false;
    }

    private static boolean anySolidInRow(TileMap map, int row, int fromColumn, int toColumn) {
        for (int column = fromColumn; column <= toColumn; column++) {
            if (map.isSolid(column, row)) {
                return true;
            }
        }
        return false;
    }
}
