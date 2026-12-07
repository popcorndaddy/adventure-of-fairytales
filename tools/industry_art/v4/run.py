import importlib, items, shapes; importlib.reload(items); importlib.reload(shapes)
from pal import sprite
from look import sheet
from shapes import *
its = [(k + "_die", die(k)) for k in ("crushing", "plate", "gear", "wire")]
its += [(k + "_upgrade", upgrade(k)) for k in ("frame", "speed", "parallel", "efficiency", "output")]
sheet(its, "/tmp/v4_parts.png")
