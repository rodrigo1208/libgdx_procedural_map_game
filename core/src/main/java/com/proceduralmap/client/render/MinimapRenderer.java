package com.proceduralmap.client.render;

import com.proceduralmap.client.session.VisitedRooms;
import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.level.RoomGrid;
import com.proceduralmap.engine.level.RoomInfo;

final class MinimapRenderer {
    private static final int CELL_WIDTH = 8;
    private static final int CELL_HEIGHT = 5;
    private static final int GAP = 2;
    private static final int PADDING = 3;
    private static final int MARGIN = 4;

    void draw(PixelPainter painter, int viewWidth, RoomGrid rooms, VisitedRooms visited, int currentRoom) {
        int width = rooms.columns() * (CELL_WIDTH + GAP) - GAP + PADDING * 2;
        int height = rooms.rows() * (CELL_HEIGHT + GAP) - GAP + PADDING * 2;
        int originX = viewWidth - width - MARGIN;
        int originY = MARGIN;
        painter.fill(originX, originY, width, height, Palette.PAPER);
        painter.outline(originX, originY, width, height, Palette.INK);

        for (int index = 0; index < rooms.roomCount(); index++) {
            if (!isSeen(visited, currentRoom, index)) {
                continue;
            }
            RoomInfo room = rooms.room(index);
            int x = originX + PADDING + room.coord().column() * (CELL_WIDTH + GAP);
            int y = originY + PADDING + room.coord().row() * (CELL_HEIGHT + GAP);
            if (index == currentRoom) {
                painter.fill(x, y, CELL_WIDTH, CELL_HEIGHT, Palette.INK);
            } else {
                painter.outline(x, y, CELL_WIDTH, CELL_HEIGHT, Palette.INK);
            }
            if (room.hasExit(Direction.EAST) && isSeen(visited, currentRoom, index + 1)) {
                painter.fill(x + CELL_WIDTH, y + CELL_HEIGHT / 2, GAP, 1, Palette.INK);
            }
            if (room.hasExit(Direction.SOUTH) && isSeen(visited, currentRoom, index + rooms.columns())) {
                painter.fill(x + CELL_WIDTH / 2 - 1, y + CELL_HEIGHT, 2, GAP, Palette.INK);
            }
        }
    }

    private static boolean isSeen(VisitedRooms visited, int currentRoom, int index) {
        return index == currentRoom || visited.contains(index);
    }
}
