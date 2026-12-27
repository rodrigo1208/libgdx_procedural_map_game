package com.proceduralmap.engine.generation;

import static com.proceduralmap.engine.generation.RoomRules.FLOAT_MAX_ROW;
import static com.proceduralmap.engine.generation.RoomRules.FLOAT_MAX_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.FLOAT_MIN_ROW;
import static com.proceduralmap.engine.generation.RoomRules.FLOAT_MIN_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.FLOAT_PLACEMENT_TRIES;
import static com.proceduralmap.engine.generation.RoomRules.MAX_FLOATS;
import static com.proceduralmap.engine.generation.RoomRules.MIN_FLOATS;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MAX_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MIN_COLUMN;

import com.proceduralmap.engine.random.Rng;
import java.util.ArrayList;
import java.util.List;

final class FloatingPlatformPlanner {
    private final Rng rng;

    FloatingPlatformPlanner(Rng rng) {
        this.rng = rng;
    }

    List<Platform> plan(RoomPlan room) {
        ColumnMask blocked = blockedColumns(room);
        List<Platform> platforms = new ArrayList<>();
        int count = rng.nextInt(MIN_FLOATS, MAX_FLOATS);
        for (int i = 0; i < count; i++) {
            for (int attempt = 0; attempt < FLOAT_PLACEMENT_TRIES; attempt++) {
                int width = rng.nextInt(FLOAT_MIN_WIDTH, FLOAT_MAX_WIDTH);
                int first = rng.nextInt(STAIR_MIN_COLUMN, STAIR_MAX_COLUMN - width + 1);
                int row = rng.nextInt(FLOAT_MIN_ROW, FLOAT_MAX_ROW);
                if (blocked.anyMarked(first - 1, first + width)) {
                    continue;
                }
                platforms.add(new Platform(row, first, first + width - 1));
                blocked.mark(first - 2, first + width + 1);
                break;
            }
        }
        return platforms;
    }

    private static ColumnMask blockedColumns(RoomPlan room) {
        ColumnMask blocked = new ColumnMask();
        room.stairFootprint().ifPresent(stairs -> blocked.mark(stairs.widen(2)));
        room.holeNorthSpan().ifPresent(hole -> blocked.mark(hole.widen(2)));
        room.holeSouthSpan().ifPresent(hole -> blocked.mark(hole.widen(2)));
        room.markerColumns().forEach(column -> blocked.markAround(column, 2));
        return blocked;
    }
}
