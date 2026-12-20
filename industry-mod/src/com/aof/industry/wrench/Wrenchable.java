package com.aof.industry.wrench;

import net.minecraft.core.Direction;

/** A block entity of ours whose faces the Artificer's Wrench can set. */
public interface Wrenchable {
    Faces faces();
    /** Called after a face changed: save, tell clients, and refresh what pipes and hoppers see. */
    void facesChanged();
    default FaceMode face(Direction d) { return d == null ? FaceMode.BOTH : faces().get(d.get3DDataValue()); }
}
