package com.proceduralmap.client.session;

import com.proceduralmap.engine.game.Game;

public final class PlaySession {
    private final ActionSource playerInput;
    private Game game;
    private DemoPlayback demo;
    private VisitedRooms visitedRooms;
    private boolean demoActive;

    public PlaySession(ActionSource playerInput) {
        this.playerInput = playerInput;
    }

    public void begin(Game newGame) {
        this.game = newGame;
        this.demo = new DemoPlayback(newGame.level().solution());
        this.visitedRooms = new VisitedRooms(newGame.level().rooms().roomCount());
        this.demoActive = false;
        markCurrentRoom();
    }

    public boolean isActive() {
        return game != null;
    }

    public void tick() {
        if (!isActive() || game.isDone()) {
            return;
        }
        ActionSource source = demoActive ? demo : playerInput;
        game.step(source.nextAction());
        markCurrentRoom();
    }

    public void restart() {
        if (!isActive()) {
            return;
        }
        game.restart();
        demo.rewind();
        visitedRooms.clear();
        markCurrentRoom();
    }

    public void toggleDemo() {
        if (!isActive()) {
            return;
        }
        if (demoActive) {
            demoActive = false;
        } else {
            demoActive = true;
            restart();
        }
    }

    public boolean isDemoActive() {
        return demoActive;
    }

    public boolean isWon() {
        return isActive() && game.isWon();
    }

    public Game game() {
        return game;
    }

    public VisitedRooms visitedRooms() {
        return visitedRooms;
    }

    private void markCurrentRoom() {
        visitedRooms.mark(game.level().rooms().indexOf(game.currentRoom()));
    }
}
