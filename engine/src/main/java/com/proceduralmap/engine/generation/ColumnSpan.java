package com.proceduralmap.engine.generation;

record ColumnSpan(int first, int last) {
    ColumnSpan widen(int amount) {
        return new ColumnSpan(first - amount, last + amount);
    }
}
