package com.proceduralmap.client.session;

import com.proceduralmap.engine.physics.Action;

public interface ActionSource {
    Action nextAction();
}
