package com.proceduralmap.engine.world;

import java.util.Arrays;

public final class TileMap {
    public static final int TILE_SIZE = 16;
    public static final byte EMPTY = 0;
    public static final byte SOLID = 1;

    private final int width;
    private final int height;
    private final byte[] tiles;

    public TileMap(int width, int height, byte[] tiles) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("O mapa precisa ter largura e altura positivas.");
        }
        if (tiles.length != width * height) {
            throw new IllegalArgumentException("O número de tiles não corresponde a " + width + " × " + height + ".");
        }
        this.width = width;
        this.height = height;
        this.tiles = tiles.clone();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int pixelWidth() {
        return width * TILE_SIZE;
    }

    public int pixelHeight() {
        return height * TILE_SIZE;
    }

    public boolean contains(int column, int row) {
        return column >= 0 && row >= 0 && column < width && row < height;
    }

    public byte tileAt(int column, int row) {
        return contains(column, row) ? tiles[row * width + column] : SOLID;
    }

    public boolean isSolid(int column, int row) {
        return tileAt(column, row) == SOLID;
    }

    public byte[] toArray() {
        return tiles.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TileMap map
                && map.width == width
                && map.height == height
                && Arrays.equals(map.tiles, tiles);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * width + height) + Arrays.hashCode(tiles);
    }
}
