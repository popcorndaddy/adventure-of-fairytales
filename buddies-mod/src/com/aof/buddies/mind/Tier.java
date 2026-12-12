package com.aof.buddies.mind;

/** How urgent a behaviour is. A higher tier (lower ordinal) always beats a lower one and may interrupt it. */
public enum Tier { REFLEX, URGENT, TASK, NEED, IDLE }
