package com.proceduralmap.engine.level;

public record RoomCoord(int column, int row) {
    public RoomCoord step(Direction direction) {
        return new RoomCoord(column + direction.dx(), row + direction.dy());
    }
}
