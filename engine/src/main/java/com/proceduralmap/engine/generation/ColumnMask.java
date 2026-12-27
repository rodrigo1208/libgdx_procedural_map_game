package com.proceduralmap.engine.generation;

final class ColumnMask {
    private final boolean[] marked;

    ColumnMask() {
        this.marked = new boolean[RoomRules.ROOM_WIDTH];
    }

    void mark(ColumnSpan span) {
        mark(span.first(), span.last());
    }

    void mark(int first, int last) {
        for (int column = Math.max(0, first); column <= Math.min(marked.length - 1, last); column++) {
            marked[column] = true;
        }
    }

    void markAround(int column, int margin) {
        mark(column - margin, column + margin);
    }

    boolean isMarked(int column) {
        return column >= 0 && column < marked.length && marked[column];
    }

    boolean anyMarked(int first, int last) {
        return countMarked(first, last) > 0;
    }

    int countMarked(int first, int last) {
        int count = 0;
        for (int column = first; column <= last; column++) {
            if (isMarked(column)) {
                count++;
            }
        }
        return count;
    }
}
