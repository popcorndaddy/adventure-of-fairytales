package com.aof.industry.rune;

import com.aof.industry.machine.MachineBlockEntity;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Client side: the machines in loaded chunks that carry sigils or have Reach deliveries in the air, for the marks' renderer. */
public final class SigilBound {
    private SigilBound() {}
    public static final Set<MachineBlockEntity> CLIENT = Collections.newSetFromMap(new WeakHashMap<>());
}
