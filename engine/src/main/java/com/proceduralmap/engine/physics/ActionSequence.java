package com.proceduralmap.engine.physics;

import java.util.Arrays;

public final class ActionSequence {
    private static final ActionSequence EMPTY = new ActionSequence(new byte[0]);

    private final byte[] actions;

    private ActionSequence(byte[] actions) {
        this.actions = actions;
    }

    public static ActionSequence empty() {
        return EMPTY;
    }

    public static ActionSequence copyOf(byte[] actionIndexes) {
        for (byte index : actionIndexes) {
            Action.fromIndex(index);
        }
        return new ActionSequence(actionIndexes.clone());
    }

    public int size() {
        return actions.length;
    }

    public boolean isEmpty() {
        return actions.length == 0;
    }

    public Action get(int position) {
        return Action.fromIndex(actions[position]);
    }

    public int[] toIndexArray() {
        int[] result = new int[actions.length];
        for (int i = 0; i < actions.length; i++) {
            result[i] = actions[i];
        }
        return result;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ActionSequence sequence && Arrays.equals(sequence.actions, actions);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(actions);
    }
}
