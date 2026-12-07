import importlib, ores; importlib.reload(ores)
from ores import *
from look import sheet
sheet([("emberstone_ore", ore(EMBER, "ember")), ("deepslate_emberstone", ore(EMBER, "ember", True)),
       ("moonsilver_ore", ore(MOON, "moon")), ("deepslate_moonsilver", ore(MOON, "moon", True))], "/tmp/v4_ores.png", cols=4)
