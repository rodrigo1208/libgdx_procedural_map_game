package com.proceduralmap.client.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TiledDrawable;
import com.proceduralmap.client.render.Palette;

final class UiSkinFactory {
    static final String PANEL = "panel";
    static final String RULE = "rule";

    private static final String PIXEL = "pixel";
    private static final String FONT_PATH = "com/badlogic/gdx/utils/lsans-15";
    private static final int FONT_ALPHA_THRESHOLD = 128;
    private static final int OPAQUE_WHITE = 0xffffffff;
    private static final int TRANSPARENT = 0x00000000;
    private static final int BORDER = 2;
    private static final int PATCH_SIZE = BORDER * 2 + 2;
    private static final int PANEL_PADDING = 16;

    private UiSkinFactory() {
    }

    static Skin create() {
        Skin skin = new Skin();
        BitmapFont font = createFont();
        skin.add("default", font);
        skin.add(PIXEL, solidTexture(Palette.PAPER), Texture.class);

        Drawable frame = framed(skin, "frame-texture", Palette.PAPER, 8, 4);
        Drawable inverted = framed(skin, "inverted-texture", Palette.INK, 8, 4);
        skin.add(PANEL, framed(skin, "panel-texture", Palette.PAPER, PANEL_PADDING, PANEL_PADDING), Drawable.class);
        skin.add(RULE, skin.newDrawable(PIXEL, Palette.INK), Drawable.class);

        skin.add("default", new Label.LabelStyle(font, Palette.INK));
        skin.add("default", buttonStyle(font, frame, inverted));
        skin.add("default", textFieldStyle(skin, font, framed(skin, "field-texture", Palette.PAPER, 6, 4)));
        return skin;
    }

    private static BitmapFont createFont() {
        Pixmap source = new Pixmap(Gdx.files.classpath(FONT_PATH + ".png"));
        Pixmap binary = binarize(source);
        source.dispose();
        Texture glyphs = new Texture(binary);
        binary.dispose();
        glyphs.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        BitmapFont font = new BitmapFont(Gdx.files.classpath(FONT_PATH + ".fnt"), new TextureRegion(glyphs), false);
        font.setOwnsTexture(true);
        font.setUseIntegerPositions(true);
        return font;
    }

    private static Pixmap binarize(Pixmap source) {
        Pixmap result = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
        result.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int alpha = source.getPixel(x, y) & 0xff;
                result.drawPixel(x, y, alpha >= FONT_ALPHA_THRESHOLD ? OPAQUE_WHITE : TRANSPARENT);
            }
        }
        return result;
    }

    private static TextButton.TextButtonStyle buttonStyle(BitmapFont font, Drawable up, Drawable active) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle(up, active, null, font);
        style.over = active;
        style.fontColor = Palette.INK;
        style.overFontColor = Palette.PAPER;
        style.downFontColor = Palette.PAPER;
        return style;
    }

    private static TextField.TextFieldStyle textFieldStyle(Skin skin, BitmapFont font, Drawable background) {
        TextField.TextFieldStyle style = new TextField.TextFieldStyle();
        style.font = font;
        style.fontColor = Palette.INK;
        style.background = background;
        style.cursor = skin.newDrawable(PIXEL, Palette.INK);
        style.selection = ditherDrawable(skin);
        return style;
    }

    private static Drawable framed(Skin skin, String textureName, Color fill, int horizontalPadding, int verticalPadding) {
        Pixmap pixmap = new Pixmap(PATCH_SIZE, PATCH_SIZE, Pixmap.Format.RGBA8888);
        pixmap.setColor(Palette.INK);
        pixmap.fill();
        pixmap.setColor(fill);
        pixmap.fillRectangle(BORDER, BORDER, PATCH_SIZE - 2 * BORDER, PATCH_SIZE - 2 * BORDER);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        skin.add(textureName, texture, Texture.class);
        NinePatch patch = new NinePatch(texture, BORDER, BORDER, BORDER, BORDER);
        patch.setPadding(horizontalPadding, horizontalPadding, verticalPadding, verticalPadding);
        return new NinePatchDrawable(patch);
    }

    private static Drawable ditherDrawable(Skin skin) {
        Pixmap pixmap = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pixmap.setColor(Palette.PAPER);
        pixmap.fill();
        pixmap.setColor(Palette.INK);
        pixmap.drawPixel(0, 0);
        pixmap.drawPixel(1, 1);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        texture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        skin.add("dither-texture", texture, Texture.class);
        return new TiledDrawable(new TextureRegion(texture));
    }

    private static Texture solidTexture(Color color) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }
}
