package com.proceduralmap.engine.level;

import com.proceduralmap.engine.physics.ActionSequence;
import com.proceduralmap.engine.solver.SolverStats;
import com.proceduralmap.engine.world.LevelGeometry;
import com.proceduralmap.engine.world.Rect;
import com.proceduralmap.engine.world.SpawnPoint;
import com.proceduralmap.engine.world.TileMap;

public record Level(
        String seedKey,
        LevelGeometry geometry,
        RoomGrid rooms,
        ActionSequence solution,
        int attempts,
        SolverStats solverStats) {

    public TileMap tiles() {
        return geometry.tiles();
    }

    public SpawnPoint start() {
        return geometry.start();
    }

    public Rect goal() {
        return geometry.goal();
    }

    public int width() {
        return geometry.tiles().width();
    }

    public int height() {
        return geometry.tiles().height();
    }
}
