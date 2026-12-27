package com.proceduralmap.engine.generation;

import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.level.RoomCoord;
import com.proceduralmap.engine.level.RoomInfo;
import com.proceduralmap.engine.level.RoomKind;
import java.util.EnumSet;
import java.util.Set;

final class LayoutCell {
    private final RoomCoord coord;
    private final Set<Direction> exits = EnumSet.noneOf(Direction.class);
    private RoomKind kind = RoomKind.UNUSED;

    LayoutCell(RoomCoord coord) {
        this.coord = coord;
    }

    RoomCoord coord() {
        return coord;
    }

    RoomKind kind() {
        return kind;
    }

    void markAs(RoomKind kind) {
        this.kind = kind;
    }

    boolean isUsed() {
        return kind.isUsed();
    }

    boolean hasExit(Direction direction) {
        return exits.contains(direction);
    }

    void openExit(Direction direction) {
        exits.add(direction);
    }

    RoomInfo toRoomInfo() {
        return new RoomInfo(coord, kind, exits);
    }
}
