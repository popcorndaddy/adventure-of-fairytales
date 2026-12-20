package com.aof.industry.pipe;


/** What one side of an Item Pipe looks like: nothing, joined to another pipe, or an end on a container. An Import end puts
 *  items into the container; an Output end takes them out of it. */
public enum Link implements net.minecraft.util.StringRepresentable {
    NONE, PIPE, IMPORT, OUTPUT;
    @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    public boolean end() { return this == IMPORT || this == OUTPUT; }
}
