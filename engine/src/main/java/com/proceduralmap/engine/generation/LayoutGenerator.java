package com.proceduralmap.engine.generation;

import com.proceduralmap.engine.level.Direction;
import com.proceduralmap.engine.level.RoomCoord;
import com.proceduralmap.engine.level.RoomKind;
import com.proceduralmap.engine.random.Rng;
import java.util.ArrayList;
import java.util.List;

final class LayoutGenerator {
    private record Neighbor(Direction direction, LayoutCell cell) {
    }

    private final Rng rng;
    private final GeneratorSettings settings;
    private final int columns;
    private final int rows;
    private final List<LayoutCell> cells = new ArrayList<>();
    private final List<LayoutCell> mainPath = new ArrayList<>();
    private final List<Direction> moves = new ArrayList<>();

    LayoutGenerator(Rng rng, GeneratorSettings settings) {
        this.rng = rng;
        this.settings = settings;
        this.columns = settings.gridColumns();
        this.rows = settings.gridRows();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                cells.add(new LayoutCell(new RoomCoord(column, row)));
            }
        }
    }

    RoomLayout generate() {
        buildMainPath();
        growBranches();
        return new RoomLayout(columns, rows, List.copyOf(cells), List.copyOf(mainPath), List.copyOf(moves));
    }

    private void buildMainPath() {
        int row = rng.nextInt(0, rows - 1);
        visit(cellAt(0, row));
        for (int column = 0; column < columns; column++) {
            int target = chooseTargetRow(row);
            while (row != target) {
                Direction move = target < row ? Direction.NORTH : Direction.SOUTH;
                advance(cellAt(column, row), move);
                row += move.dy();
            }
            if (column < columns - 1) {
                advance(cellAt(column, row), Direction.EAST);
            }
        }
        mainPath.get(0).markAs(RoomKind.START);
        mainPath.get(mainPath.size() - 1).markAs(RoomKind.GOAL);
    }

    private int chooseTargetRow(int currentRow) {
        if (rows <= 1 || !rng.chance(settings.verticalChance())) {
            return currentRow;
        }
        int target = rng.nextInt(0, rows - 2);
        return target >= currentRow ? target + 1 : target;
    }

    private void advance(LayoutCell from, Direction move) {
        LayoutCell to = neighbor(from, move);
        connect(from, to, move);
        moves.add(move);
        visit(to);
    }

    private void visit(LayoutCell cell) {
        cell.markAs(RoomKind.PATH);
        mainPath.add(cell);
    }

    private void growBranches() {
        int wanted = rng.nextInt(settings.minBranches(), settings.maxBranches());
        int branches = 0;
        for (LayoutCell origin : rng.shuffled(mainPath)) {
            if (branches >= wanted) {
                break;
            }
            if (growBranch(origin) > 0) {
                branches++;
            }
        }
    }

    private int growBranch(LayoutCell origin) {
        LayoutCell current = origin;
        int length = rng.nextInt(1, RoomRules.MAX_BRANCH_LENGTH);
        int grown = 0;
        for (int i = 0; i < length; i++) {
            List<Neighbor> options = freeNeighbors(current);
            if (options.isEmpty()) {
                break;
            }
            Neighbor next = rng.pick(options);
            next.cell().markAs(RoomKind.BRANCH);
            connect(current, next.cell(), next.direction());
            current = next.cell();
            grown++;
        }
        return grown;
    }

    private List<Neighbor> freeNeighbors(LayoutCell cell) {
        List<Neighbor> result = new ArrayList<>(Direction.values().length);
        for (Direction direction : Direction.values()) {
            LayoutCell candidate = neighbor(cell, direction);
            if (candidate != null && !candidate.isUsed()) {
                result.add(new Neighbor(direction, candidate));
            }
        }
        return result;
    }

    private LayoutCell neighbor(LayoutCell cell, Direction direction) {
        RoomCoord target = cell.coord().step(direction);
        boolean inside = target.column() >= 0 && target.row() >= 0 && target.column() < columns && target.row() < rows;
        return inside ? cellAt(target.column(), target.row()) : null;
    }

    private LayoutCell cellAt(int column, int row) {
        return cells.get(row * columns + column);
    }

    private static void connect(LayoutCell from, LayoutCell to, Direction direction) {
        from.openExit(direction);
        to.openExit(direction.opposite());
    }
}
