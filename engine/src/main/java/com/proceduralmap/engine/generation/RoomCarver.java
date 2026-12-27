package com.proceduralmap.engine.generation;

import static com.proceduralmap.engine.generation.RoomRules.CEILING_ROW;
import static com.proceduralmap.engine.generation.RoomRules.DOOR_BOTTOM_ROW;
import static com.proceduralmap.engine.generation.RoomRules.DOOR_TOP_ROW;
import static com.proceduralmap.engine.generation.RoomRules.FIRST_INNER_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.FLOOR_ROW;
import static com.proceduralmap.engine.generation.RoomRules.HOLE_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.LAST_INNER_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.ROOM_HEIGHT;
import static com.proceduralmap.engine.generation.RoomRules.ROOM_WIDTH;

import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.world.TileMap;

final class RoomCarver {
    private final TileCanvas canvas;
    private final RoomPlan room;
    private final int originColumn;
    private final int originRow;

    private RoomCarver(TileCanvas canvas, RoomPlan room) {
        this.canvas = canvas;
        this.room = room;
        this.originColumn = room.coord().column() * ROOM_WIDTH;
        this.originRow = room.coord().row() * ROOM_HEIGHT;
    }

    static void carve(TileCanvas canvas, RoomPlan room) {
        new RoomCarver(canvas, room).carve();
    }

    private void carve() {
        clearInterior();
        raiseFloor();
        room.stairs().forEach(this::placePlatform);
        room.floatingPlatforms().forEach(this::placePlatform);
        openDoors();
        openHoles();
    }

    private void clearInterior() {
        for (int row = CEILING_ROW + 1; row < FLOOR_ROW; row++) {
            for (int column = FIRST_INNER_COLUMN; column <= LAST_INNER_COLUMN; column++) {
                set(column, row, TileMap.EMPTY);
            }
        }
    }

    private void raiseFloor() {
        for (int column = FIRST_INNER_COLUMN; column <= LAST_INNER_COLUMN; column++) {
            for (int level = 1; level <= room.floorBump(column); level++) {
                set(column, FLOOR_ROW - level, TileMap.SOLID);
            }
        }
    }

    private void placePlatform(Platform platform) {
        for (int column = platform.firstColumn(); column <= platform.lastColumn(); column++) {
            set(column, platform.row(), TileMap.SOLID);
        }
    }

    private void openDoors() {
        for (int row = DOOR_TOP_ROW; row <= DOOR_BOTTOM_ROW; row++) {
            if (room.hasExit(Direction.WEST)) {
                set(0, row, TileMap.EMPTY);
            }
            if (room.hasExit(Direction.EAST)) {
                set(ROOM_WIDTH - 1, row, TileMap.EMPTY);
            }
        }
    }

    private void openHoles() {
        for (int offset = 0; offset < HOLE_WIDTH; offset++) {
            if (room.holeNorth() != RoomPlan.NONE) {
                set(room.holeNorth() + offset, CEILING_ROW, TileMap.EMPTY);
            }
            if (room.holeSouth() != RoomPlan.NONE) {
                set(room.holeSouth() + offset, FLOOR_ROW, TileMap.EMPTY);
            }
        }
    }

    private void set(int localColumn, int localRow, byte tile) {
        canvas.set(originColumn + localColumn, originRow + localRow, tile);
    }
}
