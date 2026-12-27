package com.proceduralmap.client.render;

import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_HEIGHT;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_WIDTH;

import com.proceduralmap.engine.game.GameState;

record CameraFrame(int x, int y) {
    static CameraFrame following(GameState player, int viewWidth, int viewHeight, int worldWidth, int worldHeight) {
        int x = axis(player.x() + PLAYER_WIDTH / 2.0, viewWidth, worldWidth);
        int y = axis(player.y() + PLAYER_HEIGHT / 2.0, viewHeight, worldHeight);
        return new CameraFrame(x, y);
    }

    private static int axis(double focus, int view, int world) {
        if (world <= view) {
            return -(view - world) / 2;
        }
        int centered = (int) Math.round(focus - view / 2.0);
        return Math.max(0, Math.min(world - view, centered));
    }
}
