package com.aof.buddies.mind.storage;

/** Whether a container can be used right now. Unloaded means "known, but can't be checked or used". */
public enum Access { OK, UNLOADED, MISSING, DENIED }
