package com.proceduralmap.engine.generation;

final class RoomRules {
    static final int ROOM_WIDTH = 20;
    static final int ROOM_HEIGHT = 12;
    static final int FIRST_INNER_COLUMN = 1;
    static final int LAST_INNER_COLUMN = ROOM_WIDTH - 2;
    static final int CEILING_ROW = 0;
    static final int FLOOR_ROW = ROOM_HEIGHT - 1;

    static final int HOLE_WIDTH = 3;
    static final int HOLE_MIN_COLUMN = 3;
    static final int HOLE_MAX_COLUMN = ROOM_WIDTH - 3 - HOLE_WIDTH;

    static final int DOOR_HEIGHT = 3;
    static final int DOOR_TOP_ROW = FLOOR_ROW - DOOR_HEIGHT;
    static final int DOOR_BOTTOM_ROW = ROOM_HEIGHT - 2;
    static final int DOOR_FLAT_WIDTH = 3;

    static final int STAIR_MIN_COLUMN = 3;
    static final int STAIR_MAX_COLUMN = ROOM_WIDTH - 4;
    static final int STAIR_TOP_ROW = 3;
    static final int STAIR_TOP_WIDTH = 3;
    static final int STAIR_MIN_RISE = 2;
    static final int STAIR_MAX_RISE = 3;
    static final int STAIR_MIN_WIDTH = 2;
    static final int STAIR_MAX_WIDTH = 3;
    static final int LOWEST_STAIR_ROW = FLOOR_ROW - STAIR_MAX_RISE;
    static final int STAIR_ROW_LIMIT = FLOOR_ROW - STAIR_MIN_RISE;

    static final int MAX_BUMP = 2;
    static final int BUMP_MIN_SEGMENT = 2;
    static final int BUMP_MAX_SEGMENT = 5;
    static final double BUMP_FLAT_CHANCE = 0.5;
    static final double BUMP_LOW_CHANCE = 0.8;

    static final int MIN_FLOATS = 0;
    static final int MAX_FLOATS = 2;
    static final int FLOAT_MIN_WIDTH = 2;
    static final int FLOAT_MAX_WIDTH = 4;
    static final int FLOAT_MIN_ROW = 5;
    static final int FLOAT_MAX_ROW = 7;
    static final int FLOAT_PLACEMENT_TRIES = 8;

    static final int MARKER_MIN_COLUMN = 2;
    static final int MARKER_MAX_COLUMN = ROOM_WIDTH - 3;
    static final int MARKER_CANDIDATES = 4;

    static final int MAX_BRANCH_LENGTH = 2;

    static final int GOAL_WIDTH = 16;
    static final int GOAL_HEIGHT = 32;

    private RoomRules() {
    }
}
