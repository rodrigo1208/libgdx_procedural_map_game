package com.proceduralmap.engine.solver;

import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_HEIGHT;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_WIDTH;
import static com.proceduralmap.engine.world.TileMap.TILE_SIZE;

import com.proceduralmap.engine.world.TileMap;

public final class StandingNodes {
    public static final int NOT_STANDING = -1;
    public static final int CENTER_OFFSET = (TILE_SIZE - PLAYER_WIDTH) / 2;

    private StandingNodes() {
    }

    public static int nodeAt(TileMap map, double x, double y) {
        double row = (y + PLAYER_HEIGHT) / TILE_SIZE;
        double column = (x - CENTER_OFFSET) / TILE_SIZE;
        if (row != Math.floor(row) || column != Math.floor(column)) {
            return NOT_STANDING;
        }
        int r = (int) row;
        int c = (int) column;
        if (!map.isSolid(c, r) || map.isSolid(c, r - 1)) {
            return NOT_STANDING;
        }
        return node(map, c, r);
    }

    public static int node(TileMap map, int column, int groundRow) {
        return groundRow * map.width() + column;
    }

    public static double x(TileMap map, int node) {
        return (node % map.width()) * TILE_SIZE + CENTER_OFFSET;
    }

    public static double y(TileMap map, int node) {
        return (node / map.width()) * TILE_SIZE - PLAYER_HEIGHT;
    }
}
