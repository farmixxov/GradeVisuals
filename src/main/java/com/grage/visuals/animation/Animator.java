package com.grage.visuals.animation;

public final class Animator {
    private double current;
    private double target;
    private double velocity;

    public Animator(double initial) { current = target = initial; }
    public void target(double target) { this.target = target; }
    public double target() { return target; }
    public double current() { return current; }
    public void snap(double value) { current = target = value; velocity = 0.0; }

    public double update(double dt, double speed) {
        current = Animation.expLerp(current, target, speed, dt);
        if (Math.abs(current - target) < 0.0001) current = target;
        return current;
    }

    public double updateSpring(double dt, double stiffness, double damping) {
        double previous = current;
        current = Animation.spring(current, target, velocity, stiffness, damping, dt);
        velocity = dt <= 0.0 ? 0.0 : (current - previous) / dt;
        if (Math.abs(current - target) < 0.001 && Math.abs(velocity) < 0.01) snap(target);
        return current;
    }
}
