package com.aof.buddies.mind;

import java.util.UUID;

/**
 * What the mind wants the body to do now. The adapter carries it out with the creature's capabilities
 * (path to the target, play the animation, open the chest...). {@code action} is a verb such as "hide", "flee",
 * "follow", "stalk", "warn", "attack", "sort", "greet", "wander", "rest"; species verbs ("peek", "circle") are allowed.
 */
public record Intent(String action, UUID target, double speed, String behaviour, long place) {
    public Intent(String action, UUID target, double speed, String behaviour) { this(action, target, speed, behaviour, Perception.NOWHERE); }
    public static final Intent IDLE = new Intent("idle", null, 0, "none");
    /** A place to go to (a flower, a resting spot), or {@link Perception#NOWHERE}. */
    public boolean hasPlace() { return place != Perception.NOWHERE; }
    public boolean is(String a) { return action.equals(a); }
}
