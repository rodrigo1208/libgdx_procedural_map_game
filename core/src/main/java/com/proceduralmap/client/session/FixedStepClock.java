package com.proceduralmap.client.session;

public final class FixedStepClock {
    private static final double MAX_FRAME_SECONDS = 0.25;
    private static final int MAX_STEPS_PER_FRAME = 8;

    private final double stepSeconds;
    private double accumulated;

    public FixedStepClock(int stepsPerSecond) {
        this.stepSeconds = 1.0 / stepsPerSecond;
    }

    public int advance(float deltaSeconds) {
        accumulated += Math.min(deltaSeconds, MAX_FRAME_SECONDS);
        int steps = 0;
        while (accumulated >= stepSeconds && steps < MAX_STEPS_PER_FRAME) {
            accumulated -= stepSeconds;
            steps++;
        }
        if (steps == MAX_STEPS_PER_FRAME) {
            accumulated = 0;
        }
        return steps;
    }

    public void reset() {
        accumulated = 0;
    }
}
