package com.proceduralmap.engine.solver;

import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.function.Supplier;

final class ReachabilityGraph {
    private static final int NO_PARENT = -1;

    private final int start;
    private final int goal;
    private final boolean[] visited;
    private final int[] parent;
    private final byte[][] parentActions;
    private final IntList[] predecessors;
    private final int[] lastEdgeSource;
    private final IntList frontier = new IntList(256);
    private int cursor;

    ReachabilityGraph(int nodeCount, int start, int goal) {
        this.start = start;
        this.goal = goal;
        this.visited = new boolean[nodeCount];
        this.parent = new int[nodeCount];
        this.parentActions = new byte[nodeCount][];
        this.predecessors = new IntList[nodeCount];
        this.lastEdgeSource = new int[nodeCount];
        Arrays.fill(parent, NO_PARENT);
        Arrays.fill(lastEdgeSource, NO_PARENT);
        visited[start] = true;
        frontier.add(start);
    }

    boolean hasUnexpanded() {
        return cursor < frontier.size();
    }

    int nextUnexpanded() {
        return frontier.get(cursor++);
    }

    void connect(int from, int to, Supplier<byte[]> actions) {
        if (to == from || lastEdgeSource[to] == from) {
            return;
        }
        lastEdgeSource[to] = from;
        predecessorsOf(to).add(from);
        if (visited[to]) {
            return;
        }
        visited[to] = true;
        parent[to] = from;
        parentActions[to] = actions.get();
        if (to != goal) {
            frontier.add(to);
        }
    }

    boolean reachesGoal() {
        return visited[goal];
    }

    int reachableCount() {
        return frontier.size();
    }

    int countTrappedNodes() {
        boolean[] canReachGoal = nodesThatReachGoal();
        int trapped = 0;
        for (int i = 0; i < frontier.size(); i++) {
            if (!canReachGoal[frontier.get(i)]) {
                trapped++;
            }
        }
        return trapped;
    }

    byte[] actionsToGoal() {
        Deque<byte[]> chunks = new ArrayDeque<>();
        for (int node = goal; node != start; node = parent[node]) {
            chunks.push(parentActions[node]);
        }
        ByteArrayOutputStream path = new ByteArrayOutputStream();
        for (byte[] chunk : chunks) {
            path.writeBytes(chunk);
        }
        return path.toByteArray();
    }

    private boolean[] nodesThatReachGoal() {
        boolean[] reaches = new boolean[visited.length];
        IntList pending = new IntList(frontier.size() + 1);
        reaches[goal] = true;
        pending.add(goal);
        for (int i = 0; i < pending.size(); i++) {
            IntList sources = predecessors[pending.get(i)];
            if (sources == null) {
                continue;
            }
            for (int j = 0; j < sources.size(); j++) {
                int source = sources.get(j);
                if (!reaches[source]) {
                    reaches[source] = true;
                    pending.add(source);
                }
            }
        }
        return reaches;
    }

    private IntList predecessorsOf(int node) {
        IntList list = predecessors[node];
        if (list == null) {
            list = new IntList(4);
            predecessors[node] = list;
        }
        return list;
    }
}
