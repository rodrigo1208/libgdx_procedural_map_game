package com.proceduralmap.engine.game;

public record StepResult(GameState state, boolean won, boolean done, boolean truncated, int frame) {
}
