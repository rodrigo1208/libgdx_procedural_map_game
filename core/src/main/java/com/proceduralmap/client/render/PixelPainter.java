package com.proceduralmap.client.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

final class PixelPainter implements Disposable {
    private final SpriteBatch batch = new SpriteBatch();
    private final Texture pixel;
    private int viewHeight;

    PixelPainter() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Palette.PAPER);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
    }

    void begin(Matrix4 projection, int height) {
        this.viewHeight = height;
        batch.setProjectionMatrix(projection);
        batch.begin();
    }

    void end() {
        batch.end();
    }

    void fill(int x, int y, int width, int height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, viewHeight - y - height, width, height);
    }

    void outline(int x, int y, int width, int height, Color color) {
        fill(x, y, width, 1, color);
        fill(x, y + height - 1, width, 1, color);
        fill(x, y, 1, height, color);
        fill(x + width - 1, y, 1, height, color);
    }

    void image(Texture texture, int x, int y) {
        batch.setColor(Palette.PAPER);
        batch.draw(texture, x, viewHeight - y - texture.getHeight());
    }

    @Override
    public void dispose() {
        batch.dispose();
        pixel.dispose();
    }
}
