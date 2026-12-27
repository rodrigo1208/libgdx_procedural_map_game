package com.proceduralmap.client.render;

import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_HEIGHT;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_WIDTH;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.proceduralmap.engine.game.GameState;
import com.proceduralmap.engine.level.Level;

final class WorldRenderer implements Disposable {
    private Texture background;

    void show(Level level) {
        dispose();
        background = LevelBackgroundFactory.create(level);
    }

    void draw(PixelPainter painter, int viewWidth, int viewHeight, GameState player) {
        if (background == null) {
            return;
        }
        CameraFrame camera = CameraFrame.following(player, viewWidth, viewHeight, background.getWidth(), background.getHeight());
        painter.image(background, -camera.x(), -camera.y());
        int playerX = (int) Math.round(player.x()) - camera.x();
        int playerY = (int) Math.round(player.y()) - camera.y();
        painter.fill(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT, Palette.INK);
    }

    @Override
    public void dispose() {
        if (background != null) {
            background.dispose();
            background = null;
        }
    }
}
