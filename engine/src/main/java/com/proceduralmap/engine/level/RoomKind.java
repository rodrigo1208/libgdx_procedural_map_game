package com.proceduralmap.engine.level;

public enum RoomKind {
    UNUSED,
    START,
    GOAL,
    PATH,
    BRANCH;

    public boolean isUsed() {
        return this != UNUSED;
    }

    public boolean isOnMainPath() {
        return this == START || this == GOAL || this == PATH;
    }
}
