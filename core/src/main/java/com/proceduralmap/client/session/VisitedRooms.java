package com.proceduralmap.client.session;

import java.util.Arrays;

public final class VisitedRooms {
    private final boolean[] visited;

    VisitedRooms(int roomCount) {
        this.visited = new boolean[roomCount];
    }

    void mark(int roomIndex) {
        visited[roomIndex] = true;
    }

    void clear() {
        Arrays.fill(visited, false);
    }

    public boolean contains(int roomIndex) {
        return roomIndex >= 0 && roomIndex < visited.length && visited[roomIndex];
    }
}
