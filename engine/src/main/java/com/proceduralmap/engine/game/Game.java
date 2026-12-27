package com.proceduralmap.engine.game;

import static com.proceduralmap.engine.physics.PhysicsConstants.FPS;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_HEIGHT;
import static com.proceduralmap.engine.physics.PhysicsConstants.PLAYER_WIDTH;
import static com.proceduralmap.engine.world.TileMap.TILE_SIZE;

import com.proceduralmap.engine.generation.LevelGenerator;
import com.proceduralmap.engine.level.Level;
import com.proceduralmap.engine.level.RoomCoord;
import com.proceduralmap.engine.physics.Action;
import com.proceduralmap.engine.physics.Player;
import com.proceduralmap.engine.physics.PlayerPhysics;

public final class Game {
    private final int maxSteps;
    private final LevelGenerator generator;
    private String seed;
    private Level level;
    private Player player;
    private int frame;
    private boolean won;
    private boolean truncated;

    public Game() {
        this(GameOptions.DEFAULT);
    }

    public Game(GameOptions options) {
        this.maxSteps = options.maxSteps();
        this.generator = new LevelGenerator(options.generator());
        reset(options.seed());
    }

    public GameState reset(String newSeed) {
        Level generated = generator.generate(newSeed);
        this.seed = newSeed;
        this.level = generated;
        return restart();
    }

    public GameState reset(long newSeed) {
        return reset(Long.toString(newSeed));
    }

    public GameState reset() {
        return reset(seed);
    }

    public GameState restart() {
        player = new Player(level.start().x(), level.start().y());
        frame = 0;
        won = false;
        truncated = false;
        return state();
    }

    public StepResult step(int actionIndex) {
        return step(Action.fromIndex(actionIndex));
    }

    public StepResult step(Action action) {
        if (!isDone()) {
            PlayerPhysics.step(level.tiles(), player, action);
            frame++;
            if (PlayerPhysics.touches(player, level.goal())) {
                won = true;
            } else if (maxSteps > 0 && frame >= maxSteps) {
                truncated = true;
            }
        }
        return new StepResult(state(), won, isDone(), truncated, frame);
    }

    public GameState state() {
        return new GameState(
                player.x(),
                player.y(),
                player.vx(),
                player.vy(),
                player.onGround(),
                player.jumpsUsed(),
                player.jumpHeld(),
                level.goal(),
                frame,
                seed);
    }

    public RoomCoord currentRoom() {
        int tileColumn = (int) Math.floor((player.x() + PLAYER_WIDTH / 2.0) / TILE_SIZE);
        int tileRow = (int) Math.floor((player.y() + PLAYER_HEIGHT / 2.0) / TILE_SIZE);
        return level.rooms().roomAtTile(tileColumn, tileRow);
    }

    public Level level() {
        return level;
    }

    public String seed() {
        return seed;
    }

    public int frame() {
        return frame;
    }

    public int maxSteps() {
        return maxSteps;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isTruncated() {
        return truncated;
    }

    public boolean isDone() {
        return won || truncated;
    }

    public double timeSeconds() {
        return (double) frame / FPS;
    }
}
