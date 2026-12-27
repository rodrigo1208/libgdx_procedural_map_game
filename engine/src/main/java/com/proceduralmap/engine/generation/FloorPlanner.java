package com.proceduralmap.engine.generation;

import static com.proceduralmap.engine.generation.RoomRules.BUMP_FLAT_CHANCE;
import static com.proceduralmap.engine.generation.RoomRules.BUMP_LOW_CHANCE;
import static com.proceduralmap.engine.generation.RoomRules.BUMP_MAX_SEGMENT;
import static com.proceduralmap.engine.generation.RoomRules.BUMP_MIN_SEGMENT;
import static com.proceduralmap.engine.generation.RoomRules.DOOR_FLAT_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.FIRST_INNER_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.LAST_INNER_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.MAX_BUMP;
import static com.proceduralmap.engine.generation.RoomRules.ROOM_WIDTH;

import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.random.Rng;

final class FloorPlanner {
    private final Rng rng;

    FloorPlanner(Rng rng) {
        this.rng = rng;
    }

    int[] plan(RoomPlan room) {
        ColumnMask flat = flatColumns(room);
        int[] bumps = new int[ROOM_WIDTH];
        int column = FIRST_INNER_COLUMN;
        while (column <= LAST_INNER_COLUMN) {
            int segment = rng.nextInt(BUMP_MIN_SEGMENT, BUMP_MAX_SEGMENT);
            int height = bumpHeight(rng.nextDouble());
            for (int i = 0; i < segment && column <= LAST_INNER_COLUMN; i++, column++) {
                bumps[column] = flat.isMarked(column) ? 0 : height;
            }
        }
        return bumps;
    }

    private static ColumnMask flatColumns(RoomPlan room) {
        ColumnMask flat = new ColumnMask();
        if (room.hasExit(Direction.WEST)) {
            flat.mark(FIRST_INNER_COLUMN, FIRST_INNER_COLUMN + DOOR_FLAT_WIDTH - 1);
        }
        if (room.hasExit(Direction.EAST)) {
            flat.mark(LAST_INNER_COLUMN - DOOR_FLAT_WIDTH + 1, LAST_INNER_COLUMN);
        }
        room.holeSouthSpan().ifPresent(hole -> flat.mark(hole.widen(1)));
        room.stairFootprint().ifPresent(stairs -> flat.mark(stairs.widen(2)));
        room.markerColumns().forEach(column -> flat.markAround(column, 1));
        return flat;
    }

    private static int bumpHeight(double roll) {
        if (roll < BUMP_FLAT_CHANCE) {
            return 0;
        }
        return roll < BUMP_LOW_CHANCE ? 1 : MAX_BUMP;
    }
}
