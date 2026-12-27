package com.proceduralmap.engine.physics;

public final class Player {
    double x;
    double y;
    double vx;
    double vy;
    boolean onGround;
    int jumpsUsed;
    boolean jumpHeld;

    public Player(double x, double y) {
        placeStanding(x, y);
    }

    public void placeStanding(double x, double y) {
        this.x = x;
        this.y = y;
        this.vx = 0;
        this.vy = 0;
        this.onGround = true;
        this.jumpsUsed = 0;
        this.jumpHeld = false;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double vx() {
        return vx;
    }

    public double vy() {
        return vy;
    }

    public boolean onGround() {
        return onGround;
    }

    public int jumpsUsed() {
        return jumpsUsed;
    }

    public boolean jumpHeld() {
        return jumpHeld;
    }
}
