package com.proceduralmap.client.render;

import com.badlogic.gdx.utils.Disposable;
import com.proceduralmap.client.session.PlaySession;
import com.proceduralmap.engine.game.Game;
import com.proceduralmap.engine.level.Level;

public final class SceneRenderer implements Disposable {
    private final PixelDisplay display = new PixelDisplay();
    private final PixelPainter painter = new PixelPainter();
    private final WorldRenderer world = new WorldRenderer();
    private final MinimapRenderer minimap = new MinimapRenderer();

    public void resize(int width, int height) {
        display.resize(width, height);
    }

    public void showLevel(Level level) {
        world.show(level);
    }

    public void render(PlaySession session) {
        if (!display.isReady()) {
            return;
        }
        display.begin();
        if (session.isActive()) {
            Game game = session.game();
            painter.begin(display.projection(), display.viewHeight());
            world.draw(painter, display.viewWidth(), display.viewHeight(), game.state());
            minimap.draw(painter, display.viewWidth(), game.level().rooms(), session.visitedRooms(),
                    game.level().rooms().indexOf(game.currentRoom()));
            painter.end();
        }
        display.end();
    }

    @Override
    public void dispose() {
        world.dispose();
        painter.dispose();
        display.dispose();
    }
}
