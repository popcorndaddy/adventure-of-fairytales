package com.aof.industry.anim;

/**
 * The shared machine state every animated block entity reports (design bible §8). The server sends only a change of
 * state and the tick it started; clients play the motion. The network id is the ordinal, so new states go at the END
 * of this list and existing ones are never reordered.
 */
public enum AnimState {
    IDLE(true), ACTIVATE(false), OPERATE(true), PAUSE(true), STARVED(true), SHUTDOWN(false), JAMMED(false), AWAKENING(false);

    /** Looping states repeat their motion; the others play once and hold their last pose. */
    public final boolean looping;

    AnimState(boolean looping) { this.looping = looping; }

    public int id() { return ordinal(); }

    public static AnimState byId(int id) {
        AnimState[] v = values();
        return id >= 0 && id < v.length ? v[id] : IDLE;   // an unknown id (newer server) falls back to a calm idle
    }

    /** States where the machine is doing its job; idle-like states make no particles and no work sound. */
    public boolean busy() { return this == ACTIVATE || this == OPERATE || this == AWAKENING; }
}
