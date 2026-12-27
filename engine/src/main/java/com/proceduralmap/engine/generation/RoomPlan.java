package com.proceduralmap.engine.generation;

import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.level.RoomCoord;
import com.proceduralmap.engine.level.RoomKind;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

final class RoomPlan {
    static final int NONE = -1;

    private final LayoutCell cell;
    private int holeNorth = NONE;
    private int holeSouth = NONE;
    private List<Platform> stairs = List.of();
    private List<Platform> floatingPlatforms = List.of();
    private int[] floorBumps = new int[RoomRules.ROOM_WIDTH];
    private int startColumn = NONE;
    private int goalColumn = NONE;

    RoomPlan(LayoutCell cell) {
        this.cell = cell;
    }

    RoomCoord coord() {
        return cell.coord();
    }

    RoomKind kind() {
        return cell.kind();
    }

    boolean hasExit(Direction direction) {
        return cell.hasExit(direction);
    }

    int holeNorth() {
        return holeNorth;
    }

    void setHoleNorth(int column) {
        this.holeNorth = column;
    }

    int holeSouth() {
        return holeSouth;
    }

    void setHoleSouth(int column) {
        this.holeSouth = column;
    }

    List<Platform> stairs() {
        return stairs;
    }

    void setStairs(List<Platform> stairs) {
        this.stairs = List.copyOf(stairs);
    }

    List<Platform> floatingPlatforms() {
        return floatingPlatforms;
    }

    void setFloatingPlatforms(List<Platform> platforms) {
        this.floatingPlatforms = List.copyOf(platforms);
    }

    int floorBump(int column) {
        return floorBumps[column];
    }

    void setFloorBumps(int[] bumps) {
        this.floorBumps = bumps.clone();
    }

    int startColumn() {
        return startColumn;
    }

    void setStartColumn(int column) {
        this.startColumn = column;
    }

    int goalColumn() {
        return goalColumn;
    }

    void setGoalColumn(int column) {
        this.goalColumn = column;
    }

    Optional<ColumnSpan> stairFootprint() {
        if (stairs.isEmpty()) {
            return Optional.empty();
        }
        int first = Integer.MAX_VALUE;
        int last = Integer.MIN_VALUE;
        for (Platform step : stairs) {
            first = Math.min(first, step.firstColumn());
            last = Math.max(last, step.lastColumn());
        }
        return Optional.of(new ColumnSpan(first, last));
    }

    Optional<ColumnSpan> holeSouthSpan() {
        return holeSouth == NONE ? Optional.empty() : Optional.of(new ColumnSpan(holeSouth, holeSouth + RoomRules.HOLE_WIDTH - 1));
    }

    Optional<ColumnSpan> holeNorthSpan() {
        return holeNorth == NONE ? Optional.empty() : Optional.of(new ColumnSpan(holeNorth, holeNorth + RoomRules.HOLE_WIDTH - 1));
    }

    List<Integer> markerColumns() {
        return IntStream.of(startColumn, goalColumn).filter(column -> column != NONE).boxed().toList();
    }
}
