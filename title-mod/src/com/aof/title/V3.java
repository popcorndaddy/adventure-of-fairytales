package com.aof.title;

/** A small double vector, and 3x3 frames stored as three columns. */
record V3(double x, double y, double z) {
    static final V3 ZERO = new V3(0, 0, 0), UP = new V3(0, 1, 0);
    V3 add(V3 o) { return new V3(x + o.x, y + o.y, z + o.z); }
    V3 sub(V3 o) { return new V3(x - o.x, y - o.y, z - o.z); }
    V3 mul(double k) { return new V3(x * k, y * k, z * k); }
    double dot(V3 o) { return x * o.x + y * o.y + z * o.z; }
    V3 cross(V3 o) { return new V3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x); }
    double len() { return Math.sqrt(dot(this)); }
    V3 unit() { double l = len() + 1e-9; return new V3(x / l, y / l, z / l); }
    static V3 mix(V3 a, V3 b, double t) { return a.mul(1 - t).add(b.mul(t)); }

    /** Columns a, b, c. For the player these are his right, up and forward. */
    record M3(V3 a, V3 b, V3 c) {
        V3 mul(V3 v) { return a.mul(v.x).add(b.mul(v.y)).add(c.mul(v.z)); }
        V3 mul(double x, double y, double z) { return a.mul(x).add(b.mul(y)).add(c.mul(z)); }
        M3 mul(M3 o) { return new M3(mul(o.a), mul(o.b), mul(o.c)); }
        static M3 rx(double t) { double c = Math.cos(t), s = Math.sin(t); return new M3(new V3(1, 0, 0), new V3(0, c, s), new V3(0, -s, c)); }
        static M3 ry(double t) { double c = Math.cos(t), s = Math.sin(t); return new M3(new V3(c, 0, -s), new V3(0, 1, 0), new V3(s, 0, c)); }
        static M3 rz(double t) { double c = Math.cos(t), s = Math.sin(t); return new M3(new V3(c, s, 0), new V3(-s, c, 0), new V3(0, 0, 1)); }
        /** tilt: up leans to the right */
        static M3 tilt(double t) { double c = Math.cos(t), s = Math.sin(t); return new M3(new V3(c, -s, 0), new V3(s, c, 0), new V3(0, 0, 1)); }
        /** the bone's frame from its direction and the axis it bends around */
        static M3 bone(V3 down, V3 right) {
            V3 u = down.unit().mul(-1), r = right.sub(u.mul(right.dot(u))).unit();
            return new M3(r, u, u.cross(r));
        }
    }
}
