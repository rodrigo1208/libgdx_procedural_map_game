package com.proceduralmap.client.render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;

final class PixelDisplay implements Disposable {
    static final int BASE_WIDTH = 480;
    static final int BASE_HEIGHT = 272;

    private final OrthographicCamera viewCamera = new OrthographicCamera();
    private final OrthographicCamera screenCamera = new OrthographicCamera();
    private final SpriteBatch blitBatch = new SpriteBatch();
    private FrameBuffer frameBuffer;
    private int screenWidth;
    private int screenHeight;
    private int viewWidth = BASE_WIDTH;
    private int viewHeight = BASE_HEIGHT;
    private int scale = 1;

    void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        screenWidth = width;
        screenHeight = height;
        scale = Math.max(1, Math.min(width / BASE_WIDTH, height / BASE_HEIGHT));
        viewWidth = divideRoundingUp(width, scale);
        viewHeight = divideRoundingUp(height, scale);
        if (frameBuffer != null) {
            frameBuffer.dispose();
        }
        frameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, viewWidth, viewHeight, false);
        frameBuffer.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        viewCamera.setToOrtho(false, viewWidth, viewHeight);
        screenCamera.setToOrtho(false, screenWidth, screenHeight);
    }

    boolean isReady() {
        return frameBuffer != null;
    }

    void begin() {
        frameBuffer.begin();
        ScreenUtils.clear(Palette.PAPER);
    }

    void end() {
        frameBuffer.end();
        ScreenUtils.clear(Palette.PAPER);
        int outputWidth = viewWidth * scale;
        int outputHeight = viewHeight * scale;
        blitBatch.setProjectionMatrix(screenCamera.combined);
        blitBatch.begin();
        blitBatch.draw(frameBuffer.getColorBufferTexture(), 0, screenHeight - outputHeight, outputWidth, outputHeight,
                0, 0, viewWidth, viewHeight, false, true);
        blitBatch.end();
    }

    Matrix4 projection() {
        return viewCamera.combined;
    }

    int viewWidth() {
        return viewWidth;
    }

    int viewHeight() {
        return viewHeight;
    }

    private static int divideRoundingUp(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }

    @Override
    public void dispose() {
        blitBatch.dispose();
        if (frameBuffer != null) {
            frameBuffer.dispose();
        }
    }
}
