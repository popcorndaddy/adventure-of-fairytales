package com.aof.buddies.mind;

import java.util.UUID;

/** Something that happened to the creature, reported by the adapter as it happens (not polled). */
public record Event(Kind kind, UUID source, String detail) {
    public enum Kind { HURT, FED, PETTED, TAMED, STARTLED, TASK_DONE, TASK_FAILED, CORRECTED, KIN_HELPED, OWNER_LEFT, GIFTED }
    public static Event of(Kind k, UUID source) { return new Event(k, source, null); }
    public static Event of(Kind k, UUID source, String detail) { return new Event(k, source, detail); }
}
