# Cave Dweller skeleton: joints (px, Blender axes, front = -Y, feet at z=0) and the triangle -> bone assignment
import numpy as np
# bone: (parent, pivot, [segments the bone's flesh hugs])
def M(p): return (-p[0], p[1], p[2])
B = {}
B["root"] = (None, (0, 0, 0), [])
B["body"] = ("root", (0, 14, 22), [((0, 20, 24), (0, 6, 26)), ((0, 18, 20), (0, 19, 9))])
B["chest"] = ("body", (0, 6, 25), [((0, 6, 26), (0, -5, 27)), ((-6, 0, 26), (6, 0, 26))])
B["head"] = ("chest", (1, -6, 26), [((1, -8, 27), (1, -16, 27)), ((1, -12, 31), (1, -12, 21))])
B["jaw"] = ("head", (1, -11, 19), [((1, -12, 17), (1, -13, 7)), ((1, -14, 7), (2, -24, 2))])
for s, sx in (("L", -1), ("R", 1)):
    def X(v): return (v[0] * sx, v[1], v[2])
    B["upperarm_" + s] = ("chest", X((10, -1, 25)), [(X((11, -1, 25)), X((12, -2, 11)))])
    B["forearm_" + s] = ("upperarm_" + s, X((12, -2, 10)), [(X((12, -3, 10)), X((12, -14, 5)))])
    B["hand_" + s] = ("forearm_" + s, X((12, -15, 5)), [(X((12, -16, 4)), X((12, -24, 1))), (X((7, -20, 2)), X((17, -20, 2)))])
B["thigh_L"] = ("body", (-9, 14, 22), [((-10, 14, 24), (-12, 14, 14))])
B["shin_L"] = ("thigh_L", (-12, 14, 13), [((-12, 15, 12), (-14, 20, 4))])
B["foot_L"] = ("shin_L", (-14, 20, 4), [((-14, 20, 3), (-15, 25, 1)), ((-19, 19, 2), (-9, 22, 2))])
B["thigh_R"] = ("body", (9, 14, 22), [((10, 14, 24), (12, 14, 13))])
B["shin_R"] = ("thigh_R", (12, 14, 12), [((12, 14, 12), (14, 13, 5))])
B["foot_R"] = ("shin_R", (14, 13, 4), [((14, 12, 3), (15, 0, 2)), ((11, 6, 2), (17, 6, 2))])

def seg_dist(P, a, b):
    a = np.array(a, float); b = np.array(b, float); d = b - a
    t = np.clip(((P - a) @ d) / max(d @ d, 1e-9), 0, 1)
    return np.linalg.norm(P - (a + t[:, None] * d), axis=1)

def assign(C):
    names = [n for n in B if B[n][2]]
    D = np.stack([np.min([seg_dist(C, a, b) for a, b in B[n][2]], axis=0) for n in names], 1)
    return np.array(names)[D.argmin(1)]
