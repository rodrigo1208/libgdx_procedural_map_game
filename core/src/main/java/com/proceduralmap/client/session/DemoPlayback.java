package com.proceduralmap.client.session;

import com.proceduralmap.engine.physics.Action;
import com.proceduralmap.engine.physics.ActionSequence;

final class DemoPlayback implements ActionSource {
    private final ActionSequence solution;
    private int position;

    DemoPlayback(ActionSequence solution) {
        this.solution = solution;
    }

    @Override
    public Action nextAction() {
        return position < solution.size() ? solution.get(position++) : Action.NOOP;
    }

    void rewind() {
        position = 0;
    }
}
