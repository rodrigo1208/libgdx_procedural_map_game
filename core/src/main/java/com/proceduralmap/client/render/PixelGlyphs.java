package com.proceduralmap.client.render;

import com.badlogic.gdx.graphics.Pixmap;
import java.util.Map;

final class PixelGlyphs {
    static final int WIDTH = 5;
    static final int HEIGHT = 7;

    private static final Map<Character, String[]> GLYPHS = Map.of(
            'A', new String[] {".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
            'B', new String[] {"####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."});

    private PixelGlyphs() {
    }

    static void draw(Pixmap pixmap, char glyph, int x, int y) {
        String[] rows = GLYPHS.get(glyph);
        if (rows == null) {
            throw new IllegalArgumentException("Glifo não disponível: " + glyph);
        }
        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < rows[row].length(); column++) {
                if (rows[row].charAt(column) == '#') {
                    pixmap.drawPixel(x + column, y + row);
                }
            }
        }
    }
}
