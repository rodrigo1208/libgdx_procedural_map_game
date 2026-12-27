package com.proceduralmap.engine.physics;

public enum Action {
    NOOP(0, false),
    LEFT(-1, false),
    RIGHT(1, false),
    JUMP(0, true),
    LEFT_JUMP(-1, true),
    RIGHT_JUMP(1, true);

    public static final int COUNT = 6;

    private static final Action[] BY_INDEX = values();

    private final int direction;
    private final boolean jump;

    Action(int direction, boolean jump) {
        this.direction = direction;
        this.jump = jump;
    }

    public int direction() {
        return direction;
    }

    public boolean jump() {
        return jump;
    }

    public int index() {
        return ordinal();
    }

    public static Action fromIndex(int index) {
        if (index < 0 || index >= COUNT) {
            throw new IllegalArgumentException("Ação inválida: " + index + " (esperado inteiro de 0 a " + (COUNT - 1) + ")");
        }
        return BY_INDEX[index];
    }

    public static Action of(int direction, boolean jump) {
        int sign = Integer.signum(direction);
        if (jump) {
            return sign < 0 ? LEFT_JUMP : sign > 0 ? RIGHT_JUMP : JUMP;
        }
        return sign < 0 ? LEFT : sign > 0 ? RIGHT : NOOP;
    }
}
