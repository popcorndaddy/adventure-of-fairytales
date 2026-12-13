package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.Intent;

/**
 * Implemented by an entity that has its own way of doing some actions (Leafy hides in his pack, the Cave Dweller
 * screams). Return true if the entity handled the intent; false lets the shared runner do it.
 */
public interface MindBody {
    boolean perform(Intent intent);
}
