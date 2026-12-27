package com.proceduralmap.engine.generation;

import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.level.RoomGrid;
import java.util.List;

record RoomLayout(int columns, int rows, List<LayoutCell> cells, List<LayoutCell> mainPath, List<Direction> moves) {
    LayoutCell cell(int column, int row) {
        return cells.get(row * columns + column);
    }

    RoomGrid toRoomGrid() {
        return new RoomGrid(
                columns,
                rows,
                RoomRules.ROOM_WIDTH,
                RoomRules.ROOM_HEIGHT,
                cells.stream().map(LayoutCell::toRoomInfo).toList(),
                mainPath.stream().map(LayoutCell::coord).toList(),
                moves);
    }
}
