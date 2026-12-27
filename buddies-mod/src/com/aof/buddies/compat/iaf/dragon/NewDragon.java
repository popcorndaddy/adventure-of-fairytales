package com.aof.buddies.compat.iaf.dragon;

/** One of our own dragon types built on Ice and Fire's dragon (owner, 26 Dec 2026): Dune, Astral, Thorn and Umbral. */
public interface NewDragon {
    /** The folder of its textures under assets/aof_buddies/textures/dragon/, e.g. "dunedragon". */
    String textureFolder();
    /** Which Ice and Fire body it borrows: 0 fire, 1 ice, 2 lightning (model, eyes, rider seat, armor). */
    int body();
}
