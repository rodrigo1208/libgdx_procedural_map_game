package com.proceduralmap.engine.generation;

import com.proceduralmap.engine.world.TileMap;
import java.util.Arrays;

final class TileCanvas {
    private final int width;
    private final int height;
    private final byte[] tiles;

    TileCanvas(int width, int height, byte fill) {
        this.width = width;
        this.height = height;
        this.tiles = new byte[width * height];
        Arrays.fill(tiles, fill);
    }

    void set(int column, int row, byte tile) {
        tiles[row * width + column] = tile;
    }

    TileMap toTileMap() {
        return new TileMap(width, height, tiles);
    }
}
