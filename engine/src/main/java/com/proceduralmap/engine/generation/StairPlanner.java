package com.proceduralmap.engine.generation;

import static com.proceduralmap.engine.generation.RoomRules.HOLE_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.LOWEST_STAIR_ROW;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MAX_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MAX_RISE;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MAX_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MIN_COLUMN;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MIN_RISE;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_MIN_WIDTH;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_ROW_LIMIT;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_TOP_ROW;
import static com.proceduralmap.engine.generation.RoomRules.STAIR_TOP_WIDTH;

import com.proceduralmap.engine.random.Rng;
import java.util.ArrayList;
import java.util.List;

final class StairPlanner {
    private record Step(Platform platform, int direction) {
    }

    private final Rng rng;

    StairPlanner(Rng rng) {
        this.rng = rng;
    }

    List<Platform> plan(int holeColumn) {
        int direction = chooseDirection(holeColumn);
        int firstColumn = direction > 0 ? holeColumn + HOLE_WIDTH - 1 : holeColumn - 2;
        Platform current = new Platform(STAIR_TOP_ROW, firstColumn, firstColumn + STAIR_TOP_WIDTH - 1);
        List<Platform> stairs = new ArrayList<>();
        stairs.add(current);

        int row = STAIR_TOP_ROW;
        while (row < LOWEST_STAIR_ROW) {
            row = Math.min(row + rng.nextInt(STAIR_MIN_RISE, STAIR_MAX_RISE), STAIR_ROW_LIMIT);
            Step next = placeBelow(current, row, direction, rng.nextInt(STAIR_MIN_WIDTH, STAIR_MAX_WIDTH));
            if (next == null) {
                break;
            }
            current = next.platform();
            direction = next.direction();
            stairs.add(current);
        }
        return stairs;
    }

    private int chooseDirection(int holeColumn) {
        boolean canGoRight = holeColumn + HOLE_WIDTH + 1 <= STAIR_MAX_COLUMN;
        boolean canGoLeft = holeColumn - 2 >= STAIR_MIN_COLUMN;
        if (canGoRight && canGoLeft) {
            int rightSpace = STAIR_MAX_COLUMN - (holeColumn + HOLE_WIDTH + 1);
            int leftSpace = holeColumn - 2 - STAIR_MIN_COLUMN;
            return rng.nextDouble() * (rightSpace + leftSpace + 2) < rightSpace + 1 ? 1 : -1;
        }
        return canGoRight ? 1 : -1;
    }

    private static Step placeBelow(Platform above, int row, int preferredDirection, int preferredWidth) {
        for (int width : new int[] {preferredWidth, STAIR_MIN_WIDTH}) {
            for (int direction : new int[] {preferredDirection, -preferredDirection}) {
                int first = direction > 0 ? above.lastColumn() + 2 : above.firstColumn() - 1 - width;
                int last = first + width - 1;
                if (first >= STAIR_MIN_COLUMN && last <= STAIR_MAX_COLUMN) {
                    return new Step(new Platform(row, first, last), direction);
                }
            }
        }
        return null;
    }
}
