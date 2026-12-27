package com.proceduralmap.engine.generation;

import static com.proceduralmap.engine.generation.RoomRules.HOLE_MAX_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.HOLE_MIN_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.HOLE_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.MARKER_CANDIDATES;
import static com.proceduralmap.engine.generation.RoomRules.MARKER_MAX_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.MARKER_MIN_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.ROOM_WIDTH;

import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.level.RoomKind;
import com.proceduralmap.engine.random.Rng;
import java.util.ArrayList;
import java.util.List;

final class RoomPlanner {
    private final Rng rng;
    private final StairPlanner stairPlanner;
    private final FloorPlanner floorPlanner;
    private final FloatingPlatformPlanner floatingPlatformPlanner;

    RoomPlanner(Rng rng) {
        this.rng = rng;
        this.stairPlanner = new StairPlanner(rng);
        this.floorPlanner = new FloorPlanner(rng);
        this.floatingPlatformPlanner = new FloatingPlatformPlanner(rng);
    }

    RoomPlan plan(LayoutCell cell, int holeFromRoomAbove) {
        RoomPlan room = new RoomPlan(cell);
        if (cell.hasExit(Direction.NORTH)) {
            room.setHoleNorth(holeFromRoomAbove);
            room.setStairs(stairPlanner.plan(holeFromRoomAbove));
        }
        if (cell.hasExit(Direction.SOUTH)) {
            room.setHoleSouth(chooseHoleSouth(room));
        }
        if (cell.kind() == RoomKind.START) {
            room.setStartColumn(chooseMarkerColumn(room, true));
        }
        if (cell.kind() == RoomKind.GOAL) {
            room.setGoalColumn(chooseMarkerColumn(room, false));
        }
        room.setFloorBumps(floorPlanner.plan(room));
        room.setFloatingPlatforms(floatingPlatformPlanner.plan(room));
        return room;
    }

    private int chooseHoleSouth(RoomPlan room) {
        ColumnMask blocked = new ColumnMask();
        room.stairFootprint().ifPresent(stairs -> blocked.mark(stairs.widen(2)));
        int fewestConflicts = Integer.MAX_VALUE;
        List<Integer> candidates = new ArrayList<>();
        for (int column = HOLE_MIN_COLUMN; column <= HOLE_MAX_COLUMN; column++) {
            int conflicts = blocked.countMarked(column - 1, column + HOLE_WIDTH);
            if (conflicts < fewestConflicts) {
                fewestConflicts = conflicts;
                candidates.clear();
            }
            if (conflicts == fewestConflicts) {
                candidates.add(column);
            }
        }
        return rng.pick(candidates);
    }

    private int chooseMarkerColumn(RoomPlan room, boolean fromLeft) {
        ColumnMask blocked = new ColumnMask();
        room.holeSouthSpan().ifPresent(hole -> blocked.mark(hole.widen(1)));
        room.stairFootprint().ifPresent(stairs -> blocked.mark(stairs.widen(1)));
        List<Integer> candidates = new ArrayList<>();
        for (int offset = MARKER_MIN_COLUMN; offset <= MARKER_MAX_COLUMN && candidates.size() < MARKER_CANDIDATES; offset++) {
            int column = fromLeft ? offset : ROOM_WIDTH - 1 - offset;
            if (!blocked.isMarked(column)) {
                candidates.add(column);
            }
        }
        if (candidates.isEmpty()) {
            return fromLeft ? MARKER_MIN_COLUMN : MARKER_MAX_COLUMN;
        }
        return rng.pick(candidates);
    }
}
