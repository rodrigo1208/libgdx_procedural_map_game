package com.proceduralmap.client.input;

import com.badlogic.gdx.Gdx;
import com.proceduralmap.client.session.ActionSource;
import com.proceduralmap.engine.physics.Action;
import java.util.List;

public final class KeyboardActionSource implements ActionSource {
    @Override
    public Action nextAction() {
        boolean left = anyPressed(KeyBindings.MOVE_LEFT);
        boolean right = anyPressed(KeyBindings.MOVE_RIGHT);
        int direction = (right ? 1 : 0) - (left ? 1 : 0);
        return Action.of(direction, anyPressed(KeyBindings.JUMP));
    }

    private static boolean anyPressed(List<Integer> keys) {
        for (int key : keys) {
            if (Gdx.input.isKeyPressed(key)) {
                return true;
            }
        }
        return false;
    }
}
