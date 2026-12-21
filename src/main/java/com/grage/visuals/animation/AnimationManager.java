package com.grage.visuals.animation;

import java.util.ArrayList;
import java.util.List;

public final class AnimationManager {
    private final List<Animator> animators = new ArrayList<>();

    public Animator create(double initial) {
        Animator animator = new Animator(initial);
        animators.add(animator);
        return animator;
    }

    public void tick(double deltaSeconds) {
        for (Animator animator : animators) animator.update(deltaSeconds, 14.0);
    }
}
