package com.proceduralmap.engine.generation;

import static com.proceduralmap.engine.generation.RoomRules.FLOOR_ROW;
import static com.proceduralmap.engine.generation.RoomRules.GOAL_HEIGHT;
import static com.proceduralmap.engine.generation.RoomRules.GOAL_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.ROOM_HEIGHT;
import static com.proceduralmap.engine.generation.RoomRules.ROOM_WIDTH;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_HEIGHT;
import static com.proceduralmap.engine.world.TileMap.TILE_SIZE;

import com.proceduralmap.engine.level.RoomKind;
import com.proceduralmap.engine.random.Rng;
import com.proceduralmap.engine.solver.StandingNodes;
import com.proceduralmap.engine.world.LevelGeometry;
import com.proceduralmap.engine.world.Rect;
import com.proceduralmap.engine.world.SpawnPoint;
import com.proceduralmap.engine.world.TileMap;
import java.util.Arrays;
import java.util.Objects;

final class LevelBuilder {
    private final Rng rng;
    private final GeneratorSettings settings;

    LevelBuilder(Rng rng, GeneratorSettings settings) {
        this.rng = rng;
        this.settings = settings;
    }

    LevelDraft build() {
        RoomLayout layout = new LayoutGenerator(rng, settings).generate();
        RoomPlan[] plans = planRooms(layout);
        TileCanvas canvas = new TileCanvas(layout.columns() * ROOM_WIDTH, layout.rows() * ROOM_HEIGHT, TileMap.SOLID);
        Arrays.stream(plans).filter(Objects::nonNull).forEach(plan -> RoomCarver.carve(canvas, plan));
        LevelGeometry geometry = new LevelGeometry(canvas.toTileMap(), spawnPoint(find(plans, RoomKind.START)), goalRect(find(plans, RoomKind.GOAL)));
        return new LevelDraft(geometry, layout.toRoomGrid());
    }

    private RoomPlan[] planRooms(RoomLayout layout) {
        RoomPlanner planner = new RoomPlanner(rng);
        RoomPlan[] plans = new RoomPlan[layout.columns() * layout.rows()];
        for (int column = 0; column < layout.columns(); column++) {
            for (int row = 0; row < layout.rows(); row++) {
                LayoutCell cell = layout.cell(column, row);
                if (!cell.isUsed()) {
                    continue;
                }
                RoomPlan above = row > 0 ? plans[(row - 1) * layout.columns() + column] : null;
                int holeAbove = above == null ? RoomPlan.NONE : above.holeSouth();
                plans[row * layout.columns() + column] = planner.plan(cell, holeAbove);
            }
        }
        return plans;
    }

    private static RoomPlan find(RoomPlan[] plans, RoomKind kind) {
        return Arrays.stream(plans)
                .filter(plan -> plan != null && plan.kind() == kind)
                .findFirst()
                .orElseThrow();
    }

    private static SpawnPoint spawnPoint(RoomPlan room) {
        int column = room.coord().column() * ROOM_WIDTH + room.startColumn();
        int row = groundRow(room, room.startColumn());
        return new SpawnPoint(column * TILE_SIZE + StandingNodes.CENTER_OFFSET, row * TILE_SIZE - PLAYER_HEIGHT, column, row);
    }

    private static Rect goalRect(RoomPlan room) {
        int column = room.coord().column() * ROOM_WIDTH + room.goalColumn();
        int row = groundRow(room, room.goalColumn());
        return new Rect(column * TILE_SIZE, row * TILE_SIZE - GOAL_HEIGHT, GOAL_WIDTH, GOAL_HEIGHT);
    }

    private static int groundRow(RoomPlan room, int localColumn) {
        return room.coord().row() * ROOM_HEIGHT + FLOOR_ROW - room.floorBump(localColumn);
    }
}
