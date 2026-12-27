package com.proceduralmap.engine.game;

import com.proceduralmap.engine.world.Rect;

public record GameState(
        double x,
        double y,
        double vx,
        double vy,
        boolean onGround,
        int jumpsUsed,
        boolean jumpHeld,
        Rect goal,
        int frame,
        String seed) {
}
