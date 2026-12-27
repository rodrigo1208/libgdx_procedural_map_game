package com.proceduralmap.client.input;

import com.badlogic.gdx.Input;
import java.util.List;

public final class KeyBindings {
    public static final List<Integer> MOVE_LEFT = List.of(Input.Keys.LEFT);
    public static final List<Integer> MOVE_RIGHT = List.of(Input.Keys.RIGHT);
    public static final List<Integer> JUMP = List.of(Input.Keys.SPACE, Input.Keys.UP);
    public static final int TOGGLE_MENU = Input.Keys.F2;

    private KeyBindings() {
    }
}
