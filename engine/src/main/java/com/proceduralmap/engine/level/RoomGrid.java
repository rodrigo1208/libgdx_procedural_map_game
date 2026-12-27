package com.proceduralmap.engine.level;

import java.util.List;

public record RoomGrid(
        int columns,
        int rows,
        int roomWidth,
        int roomHeight,
        List<RoomInfo> rooms,
        List<RoomCoord> mainPath,
        List<Direction> mainPathMoves) {

    public RoomGrid {
        if (rooms.size() != columns * rows) {
            throw new IllegalArgumentException("A grade precisa ter exatamente " + columns * rows + " salas.");
        }
        rooms = List.copyOf(rooms);
        mainPath = List.copyOf(mainPath);
        mainPathMoves = List.copyOf(mainPathMoves);
    }

    public int roomCount() {
        return rooms.size();
    }

    public int indexOf(RoomCoord coord) {
        return coord.row() * columns + coord.column();
    }

    public RoomInfo room(int index) {
        return rooms.get(index);
    }

    public RoomInfo room(RoomCoord coord) {
        return rooms.get(indexOf(coord));
    }

    public boolean contains(RoomCoord coord) {
        return coord.column() >= 0 && coord.row() >= 0 && coord.column() < columns && coord.row() < rows;
    }

    public RoomCoord roomAtTile(int tileColumn, int tileRow) {
        int column = clamp(Math.floorDiv(tileColumn, roomWidth), columns - 1);
        int row = clamp(Math.floorDiv(tileRow, roomHeight), rows - 1);
        return new RoomCoord(column, row);
    }

    private static int clamp(int value, int max) {
        return Math.max(0, Math.min(max, value));
    }

    public int climbs() {
        return countMoves(Direction.NORTH);
    }

    public int descents() {
        return countMoves(Direction.SOUTH);
    }

    private int countMoves(Direction direction) {
        return (int) mainPathMoves.stream().filter(move -> move == direction).count();
    }
}
