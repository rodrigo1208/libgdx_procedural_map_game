package com.proceduralmap.client.render;

import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_WIDTH;
import static com.proceduralmap.engine.world.TileMap.TILE_SIZE;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.proceduralmap.engine.level.Level;
import com.proceduralmap.engine.world.Rect;
import com.proceduralmap.engine.world.SpawnPoint;
import com.proceduralmap.engine.world.TileMap;
import java.nio.ByteBuffer;
import java.util.Arrays;

final class LevelBackgroundFactory {
    private static final int BYTES_PER_PIXEL = 4;
    private static final int HATCH_MASK = 3;
    private static final int SIGN_SIZE = 11;
    private static final int SIGN_RISE = 16;
    private static final int SIGN_STEM_HEIGHT = 3;
    private static final int DOOR_INSET = 2;
    private static final int DOOR_GLYPH_TOP = 6;
    private static final double DOOR_KNOB_HEIGHT_RATIO = 0.6;

    private LevelBackgroundFactory() {
    }

    static Texture create(Level level) {
        TileMap tiles = level.tiles();
        Pixmap pixmap = new Pixmap(tiles.pixelWidth(), tiles.pixelHeight(), Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        writeTiles(pixmap, tiles);
        drawStartSign(pixmap, level.start());
        drawGoalDoor(pixmap, level.goal());
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pixmap.dispose();
        return texture;
    }

    private static void writeTiles(Pixmap pixmap, TileMap tiles) {
        int width = pixmap.getWidth();
        byte[] rgba = new byte[width * pixmap.getHeight() * BYTES_PER_PIXEL];
        Arrays.fill(rgba, (byte) 0xff);
        for (int row = 0; row < tiles.height(); row++) {
            for (int column = 0; column < tiles.width(); column++) {
                if (tiles.isSolid(column, row)) {
                    paintTile(rgba, width, column, row, !tiles.isSolid(column + 1, row), !tiles.isSolid(column, row + 1));
                }
            }
        }
        ByteBuffer pixels = pixmap.getPixels();
        pixels.position(0);
        pixels.put(rgba);
        pixels.position(0);
    }

    private static void paintTile(byte[] rgba, int imageWidth, int column, int row, boolean openRight, boolean openBelow) {
        for (int y = 0; y < TILE_SIZE; y++) {
            int rowStart = ((row * TILE_SIZE + y) * imageWidth + column * TILE_SIZE) * BYTES_PER_PIXEL;
            for (int x = 0; x < TILE_SIZE; x++) {
                boolean edge = x == 0 || y == 0 || (x == TILE_SIZE - 1 && openRight) || (y == TILE_SIZE - 1 && openBelow);
                boolean hatch = ((x + y) & HATCH_MASK) == 0;
                if (edge || hatch) {
                    int index = rowStart + x * BYTES_PER_PIXEL;
                    rgba[index] = 0;
                    rgba[index + 1] = 0;
                    rgba[index + 2] = 0;
                }
            }
        }
    }

    private static void drawStartSign(Pixmap pixmap, SpawnPoint start) {
        int x = start.x() + PLAYER_WIDTH / 2 - (SIGN_SIZE + 1) / 2;
        int y = start.y() - SIGN_RISE;
        pixmap.setColor(Palette.PAPER);
        pixmap.fillRectangle(x, y, SIGN_SIZE, SIGN_SIZE);
        pixmap.setColor(Palette.INK);
        pixmap.drawRectangle(x, y, SIGN_SIZE, SIGN_SIZE);
        PixelGlyphs.draw(pixmap, 'A', x + (SIGN_SIZE - PixelGlyphs.WIDTH) / 2, y + (SIGN_SIZE - PixelGlyphs.HEIGHT) / 2);
        pixmap.fillRectangle(x + SIGN_SIZE / 2, y + SIGN_SIZE, 1, SIGN_STEM_HEIGHT);
    }

    private static void drawGoalDoor(Pixmap pixmap, Rect goal) {
        pixmap.setColor(Palette.PAPER);
        pixmap.fillRectangle(goal.x(), goal.y(), goal.width(), goal.height());
        pixmap.setColor(Palette.INK);
        pixmap.drawRectangle(goal.x(), goal.y(), goal.width(), goal.height());
        pixmap.drawRectangle(goal.x() + DOOR_INSET, goal.y() + DOOR_INSET, goal.width() - 2 * DOOR_INSET, goal.height() - DOOR_INSET);
        PixelGlyphs.draw(pixmap, 'B', goal.x() + (goal.width() - PixelGlyphs.WIDTH) / 2, goal.y() + DOOR_GLYPH_TOP);
        pixmap.fillRectangle(goal.x() + goal.width() - 5, goal.y() + (int) (goal.height() * DOOR_KNOB_HEIGHT_RATIO), 1, 2);
    }
}
