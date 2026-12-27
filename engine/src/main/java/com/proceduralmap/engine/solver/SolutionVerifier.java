package com.proceduralmap.engine.solver;

import com.proceduralmap.engine.physics.ActionSequence;
import com.proceduralmap.engine.physics.Player;
import com.proceduralmap.engine.physics.PlayerPhysics;
import com.proceduralmap.engine.world.LevelGeometry;

public final class SolutionVerifier {
    private SolutionVerifier() {
    }

    public static boolean reachesGoalOnLastFrame(LevelGeometry geometry, ActionSequence solution) {
        Player player = new Player(geometry.start().x(), geometry.start().y());
        for (int i = 0; i < solution.size(); i++) {
            PlayerPhysics.step(geometry.tiles(), player, solution.get(i));
            if (PlayerPhysics.touches(player, geometry.goal())) {
                return i == solution.size() - 1;
            }
        }
        return false;
    }
}
