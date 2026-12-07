"""Export the rebuilt sea ruins and camps: Pearlhollow (tide_village), the broken Drowned Cathedral, Vel'Mara on its
trench (great_city), and the five camps."""
import numpy as np, os, sys
import export as ex
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/'
ex.BOOKS.update({
    'charter': ex.lore_book('The Tide Charter', [
        "When the Crown broke, the sea took the low towns. Those of us who stayed grew our houses out of the great shells on the reef and learned to live beneath the water.",
        "Keep the conduit on the spire clean and its frame whole, for it is the only reason any of us still breathe. Close every door behind you. The sea is patient. Share the catch.",
        "Past the trench lies Vel'Mara. Its bells still ring at low tide. We do not go there, and we do not let the children listen."]),
    'vigil': ex.lore_book('The Last Vigil', [
        "The water came up the steps during evening prayer. We barred the doors. It did not matter. It came through the windows.",
        "Then the floor split under the crossing and the whole nave went down into the dark like a ship. Father Aldous would not leave the altar. He said the bells would call the city back up.",
        "They ring still. I can hear them from the crypt. The dead below do not rest. Leave what the Bishop hid, whoever you are."]),
    'annals': ex.lore_book("The Annals of Vel'Mara", [
        "Vel'Mara was the first city and the last to fall. It was built on the lip of the deep, where the fire under the sea keeps the water warm.",
        "When the Crown broke, the conduits failed one by one. The Tidewards drowned in a single night. The King sealed himself under the glass crown on his hall and waited.",
        "He is waiting still, they say, on the gold throne. The statues at his bridge were carved in his likeness. They do not sleep either."]),
    'tourney': ex.lore_book('Lists at the Long Meadow', [
        "Third day of the tourney. Sir Halden broke four lances on the Blue and still lost on points. He says the judges were paid. They were not. He is just slow.",
        "The Captain says these games keep the lads sharp now there's no King to send us anywhere. I think they keep us from looking at the road too long.",
        "If you are reading this and you can ride, stay a while. We are short of challengers, and the cook has made too much stew again."]),
})
import camp_export_books  # noqa: F401  (the camp books from before: orders, last_entry, ledger)

def go(w, path, prefix, ground, books, fill='minecraft:air', light='land', corpse='land'):
    g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
    ex.META = dict(getattr(w, 'meta', {}))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    print(os.path.basename(path), ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': [list(s) for s in w.spawns]}, path, prefix=prefix, ground=ground,
                                            books=books, fill=fill, light=light, corpse=corpse), g[:, :t, :].shape)

which = sys.argv[1:] or ['reef', 'drowned', 'velmara', 'camps']
if 'reef' in which:
    import reef; w = reef.build(); go(w, OUT + 'velmara/tide_village.nbt', 'pearlhollow', w.GY, ['charter'], fill='minecraft:water', light='sea', corpse='sea')
if 'drowned' in which:
    import drowned; w = drowned.build(); go(w, OUT + 'velmara/drowned_cathedral.nbt', 'drowned_cathedral', w.GY, ['vigil'], fill='minecraft:water', light='sea', corpse='sea')
if 'velmara' in which:
    import velmara; w = velmara.build(); go(w, OUT + 'velmara/great_city.nbt', 'velmara', w.GY, ['annals'], fill='minecraft:water', light='sea', corpse='sea')
if 'camps' in which:
    import camps2
    jobs = [('tourney', 'knight_camp_1', 'tourney_camp', ['tourney']), ('fort', 'knight_camp_2', 'road_fort', ['orders']),
            ('stream', 'knight_camp_3', 'stream_camp', ['orders']), ('siege', 'abandoned_camp', 'siege_camp', ['last_entry']),
            ('hideout', 'deserter_camp', 'deserter_hideout', ['ledger'])]
    for (k, name, prefix, books) in jobs:
        w = camps2.ALL[k]()
        first = True
        w.spawns = [list(s) for s in w.spawns]
        for s in w.spawns:
            if s[3] == 'knight': s[3] = 'aof_buddies:errant_knight' if first else 'aof_buddies:sworn_knight'; first = False
            elif s[3] == 'deserter': s[3] = 'aof_buddies:deserter'
        w.spawns = [tuple(s) for s in w.spawns]
        go(w, OUT + 'camps/' + name + '.nbt', prefix, w.GY, books, corpse='mossy' if k == 'siege' else 'land')
