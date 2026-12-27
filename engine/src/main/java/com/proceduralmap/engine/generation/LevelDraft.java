package com.proceduralmap.engine.generation;

import com.proceduralmap.engine.level.RoomGrid;
import com.proceduralmap.engine.world.LevelGeometry;

record LevelDraft(LevelGeometry geometry, RoomGrid rooms) {
}
