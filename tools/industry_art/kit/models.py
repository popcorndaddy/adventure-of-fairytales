"""Storage & Industry machine models, painted face by face with the material kit (kit.py): the Mechanical Press (and
its tiers), its platen and nut, the Hand Crank, the Ember Boiler and the Brass Heat Pipe. Models face north.

    python3 tools/industry_art/kit/models.py <assets/aof_industry>
"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kit import Model, octagon

POSTS = [(x, z) for x in (1, 13) for z in (1, 13)]

def press_body():
    m = Model('mechanical_press')
    m.add([0, 0, 0], [16, 2, 16], {'all': 'panel', 'up': 'tread'})                 # heavy base
    m.add([0, 2, 0], [16, 3, 16], 'band', hide=('down',))                          # copper strip
    m.add([1, 3, 1], [15, 4, 15], {'all': 'plate', 'up': 'tread'})                # platform
    m.add([3, 4, 3], [13, 5, 13], {'all': 'plate', 'up': 'panel'})                # bed
    m.add([5, 5, 5], [11, 6, 11], {'all': 'bar', 'up': 'tread'})                  # the die face
    for x, z in POSTS:
        m.add([x - 1, 4, z - 1], [x + 3, 6, z + 3], 'band')                       # copper feet
        m.add([x, 6, z], [x + 2, 12, z + 2], 'bar', hide=('up', 'down'))          # turned steel posts
        m.add([x - 1, 12, z - 1], [x + 3, 13, z + 3], 'band')                     # collars
        m.add([x - 1, 13, z - 1], [x + 3, 15, z + 3], 'panel')                    # caps
    m.add([3, 13, 0], [13, 15, 3], 'panel')                                        # front beam
    m.add([3, 13, 13], [13, 15, 16], 'panel')                                      # back beam
    m.add([0, 15, 0], [4, 16, 16], 'band')                                         # copper side beams
    m.add([12, 15, 0], [16, 16, 16], 'band')
    m.add([4, 15, 3], [12, 16, 13], {'all': 'plate', 'up': 'tread'})              # top plate
    m.add([6, 16, 6], [10, 17, 10], 'band')                                        # hub
    for x, z in POSTS: m.add([x, 16, z], [x + 2, 16.5, z + 2], 'flange')           # rivet heads on the corners
    return m

def press_head():
    m = Model('mechanical_press_head')
    m.add([7, 13, 7], [9, 15, 9], 'bar', hide=('up',))                            # the screw
    m.add([6, 12, 6], [10, 13, 10], 'band')                                        # copper block
    m.add([3, 10, 3], [13, 12, 13], {'all': 'panel', 'north': 'band', 'south': 'band'})   # platen: brass-faced front
    m.add([4, 9, 4], [12, 10, 12], {'all': 'dark', 'down': 'tread'})              # striking face
    return m

def press_nut():
    m = Model('mechanical_press_wheel')
    m.add([6.5, 17, 7], [9.5, 18, 9], 'flange'); m.add([7, 17, 6.5], [9, 18, 9.5], 'flange')   # a six-sided nut
    return m

def crank_base():
    m = Model('hand_crank')
    m.add([5, 5, 15], [11, 11, 16], 'panel')                                       # mounting plate
    m.add([6, 6, 13], [10, 10, 15], 'band')                                        # hub
    return m

def crank_arm():
    m = Model('hand_crank_arm')
    m.add([7, 7, 12], [9, 15, 13], 'band')                                         # arm
    m.add([7, 13, 8], [9, 15, 12], 'wood')                                         # handle
    m.add([7.5, 13.5, 7.5], [8.5, 14.5, 8], 'flange')                              # end cap
    return m

def boiler(lit):
    m = Model('ember_boiler')
    m.add([0, 0, 0], [16, 2, 16], {'all': 'panel', 'up': 'tread'})                # plinth
    m.add([0, 2, 0], [16, 3, 16], 'band', hide=('down',))
    m.add([2, 3, 2], [14, 8, 14], 'brick')                                         # fire-brick fire-box
    for x, z in ((1, 1), (13, 1), (1, 13), (13, 13)):
        m.add([x, 3, z], [x + 2, 8, z + 2], 'iron', hide=('up',))                  # iron corner posts
    m.add([3, 3, 1], [13, 8, 2], 'iron')                                           # front frame
    m.add([5, 3.5, 0.5], [11, 7.5, 1], 'door_lit' if lit else 'door', hide=('south',))   # fire door
    m.add([4, 3, 0], [12, 3.5, 1], 'dark')                                         # ash lip
    m.add([1, 8, 1], [15, 9, 15], 'band')                                          # deck band
    octagon(m, 8, 8, 12, 9, 15, {'all': 'tank', 'up': 'plate'}, cut=2)          # the drum
    octagon(m, 8, 8, 13, 10, 11, 'band', cut=2)                                    # hoops
    octagon(m, 8, 8, 13, 13, 14, 'band', cut=2)
    octagon(m, 8, 8, 8, 15, 16, 'panel', cut=2)                                    # dome
    octagon(m, 8, 8, 4, 16, 17, 'band', cut=1)
    m.add([5.5, 10, 0.5], [10.5, 15, 1.5], {'all': 'band', 'north': 'dial'}, hide=('south',))   # pressure gauge, proud of the hoops
    m.add([7.5, 15, 1], [8.5, 16, 2], 'bar')                                       # its stem
    octagon(m, 11.5, 11.5, 3, 15, 20, 'bar', cut=1)                               # flue
    octagon(m, 11.5, 11.5, 5, 20, 21, 'flange', cut=1)                           # its cap
    m.add([4, 16, 4], [5, 18, 5], 'bar'); m.add([3.5, 18, 3.5], [5.5, 18.5, 5.5], 'flange')   # safety valve
    m.add([14.5, 11, 7], [15, 13, 9], 'pipe', hide=('east', 'west')); m.add([15, 10.5, 6.5], [16, 13.5, 9.5], 'flange')  # steam outlet
    return m

def pipe(kind, hot):
    m = Model('brass_heat_pipe_' + kind + ('_hot' if hot else ''))
    sk = 'pipe_hot' if hot else 'pipe'
    if kind == 'core':
        m.add([5, 5, 5], [11, 11, 11], 'flange')
    else:
        m.add([6, 6, 0], [10, 10, 5], sk, hide=('north', 'south'))
        m.add([5, 5, 0], [11, 11, 1], 'flange', hide=('south',))
    return m

def write(A):
    w = lambda p, o: json.dump(o, open(os.path.join(A, p), 'w'), indent=2)
    for tier in ('', 'iron', 'emberbrass', 'moonsilver'):
        name = (tier + '_' if tier else '') + 'mechanical_press'
        body = press_body().build(A, tier)
        w(f'models/block/{name}.json', body)
        item = press_body(); item.els += press_head().els + press_nut().els
        item.name = 'mechanical_press_item'
        w(f'models/item/{name}.json', item.build(A, tier))
    w('models/block/mechanical_press_head.json', press_head().build(A))
    w('models/block/mechanical_press_wheel.json', press_nut().build(A))
    w('models/block/hand_crank.json', crank_base().build(A))
    w('models/block/hand_crank_arm.json', crank_arm().build(A))
    c = crank_base(); c.els += crank_arm().els; c.name = 'hand_crank_item'
    w('models/item/hand_crank.json', c.build(A))
    w('models/block/ember_boiler.json', boiler(False).build(A))
    b = boiler(True); b.name = 'ember_boiler_on'
    w('models/block/ember_boiler_on.json', b.build(A))
    for kind in ('core', 'arm'):
        for hot in (False, True):
            w(f'models/block/brass_heat_pipe_{kind}{"_hot" if hot else ""}.json', pipe(kind, hot).build(A))
    it = Model('brass_heat_pipe_item'); it.add([6, 6, 0], [10, 10, 16], 'pipe'); it.add([5, 5, 0], [11, 11, 1], 'flange'); it.add([5, 5, 15], [11, 11, 16], 'flange')
    w('models/item/brass_heat_pipe.json', it.build(A))

if __name__ == '__main__':
    write(sys.argv[1])
