package com.proceduralmap.engine.level;

import java.util.Set;

public record RoomInfo(RoomCoord coord, RoomKind kind, Set<Direction> exits) {
    public RoomInfo {
        exits = Set.copyOf(exits);
    }

    public boolean isUsed() {
        return kind.isUsed();
    }

    public boolean isOnMainPath() {
        return kind.isOnMainPath();
    }

    public boolean hasExit(Direction direction) {
        return exits.contains(direction);
    }
}
