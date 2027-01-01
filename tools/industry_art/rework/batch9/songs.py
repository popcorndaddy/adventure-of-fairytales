"""The other ten Music Cylinder songs, by the owner-approved method of cog and starlit: every tune, chord and bass line written out here,
played by recorded instruments (FluidR3 GM through FluidSynth), a new lead joining softly over two bars while the old one fades.
python3 songs.py [name ...]   (mband.py beside it)"""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, '/home/user/b1/music')
import mband; from mband import *
GM.update(piano=0, marimba=12, vibes=11, cello=42, horn=60, tuba=58, choir=52, bassoon=70, mandolin=25, dulcimer=15, kalimba=108, sax=65, trombone=57)
QUAL.update({'m7': [0, 3, 7, 10], 'maj7': [0, 4, 7, 11], 'dim': [0, 3, 6], '6': [0, 4, 7, 9]})
# each song: beats a minute, beats a bar, swing (how late the off-beat falls), the sections' chords and tunes, and the order they're
# played in with who leads, what goes under it, the bass, the drums and a second voice
SONGS = {
 'rivet': dict(bpm=112, bar=4, secs={
   'A': ('Dm Dm Bb C Dm Dm Gm A', "D5:.5 D5:.5 F5:.5 D5:.5 A5:1.5 G5:.5|F5:.5 E5:.5 D5:1 A4:2|Bb4:.5 Bb4:.5 D5:.5 Bb4:.5 F5:1.5 E5:.5|E5:.5 D5:.5 C5:1 G4:1 C5:1|D5:.5 D5:.5 F5:.5 D5:.5 A5:1.5 C6:.5|Bb5:.5 A5:.5 G5:.5 F5:.5 D5:2|G5:.5 A5:.5 Bb5:1 A5:.5 G5:.5 F5:1|E5:1 C#5:1 A4:1 r:1"),
   'B': ('F C Gm Dm Bb F C C', "A5:1.5 C6:.5 A5:1 F5:1|G5:1.5 A5:.5 E5:2|D5:1 G5:1 Bb5:1.5 A5:.5|A5:1 F5:1 D5:2|D5:.5 F5:.5 Bb5:1 C6:1 D6:1|C6:1.5 A5:.5 F5:2|E5:1 G5:1 C6:1 Bb5:.5 A5:.5|G5:3 r:1"),
   'C': ('Dm Bb Gm A Dm Bb A A', "A4:2 D5:1 E5:1|F5:3 D5:1|Bb4:2 D5:1 G5:1|E5:3 C#5:1|D5:1 F5:1 A5:2|Bb5:1 A5:1 F5:2|E5:1 G5:1 E5:1 C#5:1|A4:2 r:2")},
   plan=['I:A:horn:stab:pulse:march', 'A:A:horn:stab:pulse:march', 'A:A:horn:stab:pulse:march:trombone', 'B:B:violin:strum:root5:rock', 'A:A:horn:stab:pulse:march:trombone', 'C:C:cello:pad:long:toms', 'B:B:violin:strum:root5:rock:flute', 'A:A:horn:stab:pulse:rock:violin', 'O:A:horn:stab:long:none']),
 'tinker': dict(bpm=138, bar=4, swing=.16, secs={
   'A': ('G E7 Am D7 G E7 A7 D7', "B4:.5 D5:.5 G5:1 r:.5 F#5:.5 G5:1|G#5:.5 E5:.5 B4:1 r:1 E5:1|C5:.5 E5:.5 A5:1 r:.5 G5:.5 A5:1|F#5:.5 D5:.5 C5:1 A4:1 r:1|B4:.5 D5:.5 G5:1 B5:1 A5:.5 G5:.5|G#5:1 B5:.5 G#5:.5 E5:2|A5:.5 G5:.5 E5:.5 C#5:.5 A4:1 C#5:1|D5:1 F#5:1 A5:1 r:1"),
   'B': ('C C G G A7 A7 D7 D7', "E5:1 G5:.5 E5:.5 C5:1 E5:1|G5:1.5 A5:.5 G5:2|D5:1 G5:.5 D5:.5 B4:1 D5:1|G5:1.5 B5:.5 D5:2|E5:.5 A5:.5 C#6:1 A5:1 E5:1|G5:1.5 F#5:.5 E5:2|F#5:.5 A5:.5 D6:1 C6:.5 A5:.5 F#5:1|D5:1 r:.5 D5:.5 E5:.5 F#5:.5 A5:1"),
   'C': ('Em B7 Em A7 Am D7 G D7', "E5:1 G5:1 B5:1.5 A5:.5|F#5:1 D#5:1 B4:2|E5:.5 F#5:.5 G5:1 B5:1 E6:1|C#6:1.5 A5:.5 G5:2|C6:1 B5:.5 A5:.5 E5:1 A5:1|F#5:1 A5:1 D5:2|G5:.5 B5:.5 D6:1 B5:1 G5:1|A5:3 r:1")},
   plan=['I:A:piano:offbeat:walk:none', 'A:A:clarinet:offbeat:walk:swing', 'A:A:clarinet:offbeat:walk:swing:vibes', 'B:B:sax:offbeat:walk:swing', 'A:A:clarinet:offbeat:walk:swing:vibes', 'C:C:vibes:pad:walk:brush', 'B:B:sax:offbeat:walk:swing:clarinet', 'A:A:clarinet:offbeat:walk:swing:vibes', 'A:A:piano:offbeat:walk:swing:clarinet', 'O:A:piano:pad:long:none']),
 'ember': dict(bpm=78, bar=4, secs={
   'A': ('Em C G D Em C Am B', "B4:1 E5:1 F#5:.5 G5:1.5|G5:1 F#5:.5 E5:.5 C5:2|D5:1 G5:1 B5:1.5 A5:.5|F#5:3 D5:1|E5:1 G5:1 B5:1 D6:1|C6:1.5 B5:.5 G5:2|A5:1 C6:.5 B5:.5 A5:1 G5:1|F#5:2 D#5:1 B4:1"),
   'B': ('C D Bm Em C D G G', "G5:1.5 E5:.5 C5:1 G5:1|A5:1.5 F#5:.5 D5:2|F#5:1 B5:1 D6:1 B5:1|G5:1.5 F#5:.5 E5:2|E5:1 G5:1 C6:1.5 B5:.5|A5:1 D6:1 F#5:2|G5:2 B5:1 A5:1|G5:3 r:1"),
   'C': ('Am Em Am Em F C Am B', "E5:2 A5:2|G5:1.5 F#5:.5 E5:2|C5:1 E5:1 A5:1 B5:1|G5:4|A5:1 C6:1 F5:2|E5:1 G5:1 C5:2|A4:1 C5:1 E5:1 A5:1|F#5:3 r:1")},
   plan=['I:A:guitar:arp:long:none', 'A:A:oboe:arp:long:none', 'A:A:oboe:arp:root5:brush:cello', 'B:B:violin:arp:root5:brush', 'C:C:cello:pad:long:none', 'A:A:oboe:arp:root5:brush:violin', 'B:B:violin:arp:root5:brush:oboe', 'O:A:guitar:arp:long:none']),
 'spindle': dict(bpm=176, bar=3, secs={                                       # two bars of three run together as a jig
   'A': ('A A D D E E A A A A D D E E A A', "A4:.5 C#5:.5 E5:.5 A5:1 E5:.5|C#5:.5 E5:.5 A5:.5 C#6:1 A5:.5|F#5:.5 A5:.5 D6:.5 D6:1 A5:.5|F#5:.5 G#5:.5 A5:.5 F#5:1 D5:.5|E5:.5 G#5:.5 B5:.5 B5:1 G#5:.5|E5:.5 F#5:.5 G#5:.5 E5:1 D5:.5|C#5:.5 E5:.5 A5:.5 G#5:.5 F#5:.5 E5:.5|C#5:1 A4:1 E5:1|A4:.5 C#5:.5 E5:.5 A5:1 E5:.5|C#5:.5 E5:.5 A5:.5 C#6:1 E6:.5|D6:.5 C#6:.5 B5:.5 A5:1 F#5:.5|D5:.5 F#5:.5 A5:.5 D6:1 F#5:.5|E5:.5 G#5:.5 B5:.5 E6:1 D6:.5|C#6:.5 B5:.5 A5:.5 G#5:.5 F#5:.5 G#5:.5|A5:1.5 E5:.5 C#5:1|A4:2 r:1"),
   'B': ('F#m F#m C#m C#m D D E E F#m F#m C#m C#m D E A A', "C#6:1.5 A5:.5 F#5:1|A5:.5 G#5:.5 F#5:.5 A5:1 C#6:.5|E6:1.5 C#6:.5 G#5:1|C#6:.5 B5:.5 G#5:.5 E5:1.5|D6:1.5 A5:.5 F#5:1|A5:.5 B5:.5 C#6:.5 D6:1 A5:.5|B5:1.5 G#5:.5 E5:1|G#5:.5 A5:.5 B5:.5 E6:1.5|C#6:1.5 A5:.5 F#5:1|F#5:.5 G#5:.5 A5:.5 C#6:1 F#6:.5|E6:1.5 C#6:.5 G#5:1|G#5:.5 B5:.5 C#6:.5 E6:1.5|D6:1 F#6:.5 E6:.5 D6:1|B5:1 E6:.5 D6:.5 B5:1|A5:.5 C#6:.5 E6:.5 A6:1 E6:.5|C#6:1 A5:1 r:1"),
   'C': ('D D A A E E A A D D A A Bm E A A', "F#5:3|A5:2 D6:1|C#6:3|E5:3|B5:2 G#5:1|E5:3|A5:2 B5:1|C#6:3|D6:3|A5:2 F#5:1|E5:2 A5:1|C#6:3|B5:2 D6:1|G#5:3|A5:3|r:3")},
   plan=['I:A:mandolin:strum:root5:none', 'A:A:flute:strum:root5:jig', 'B:B:violin:strum:root5:jig', 'A:A:flute:strum:root5:jig:violin', 'C:C:recorder:arp:long:tamb', 'B:B:violin:strum:root5:jig:flute', 'A:A:violin:strum:root5:jig:flute', 'B:B:flute:strum:root5:jig:accordion', 'O:A:violin:strum:root5:jig:flute']),
 'lantern': dict(bpm=84, bar=4, secs={
   'A': ('Fmaj7 Am7 Bb C Fmaj7 Am7 Gm C', "C5:1 F5:1 A5:1.5 G5:.5|E5:3 C5:1|D5:1 F5:1 Bb5:1 A5:1|G5:3 r:1|A5:1 C6:1 F6:1.5 E6:.5|C6:2 A5:2|Bb5:1 G5:1 D5:1 F5:1|E5:2 G5:2"),
   'B': ('Dm7 Gm C F Dm7 Gm C C', "F5:1.5 E5:.5 D5:2|G5:1.5 F5:.5 D5:2|E5:1 G5:1 C6:1 Bb5:1|A5:3 r:1|D6:1.5 C6:.5 A5:2|Bb5:1 A5:.5 G5:.5 D5:2|E5:1 F5:1 G5:1 Bb5:1|C6:3 r:1"),
   'C': ('Bb F Gm Dm Bb F C C', "D6:2 Bb5:2|A5:2 F5:2|G5:1 A5:1 Bb5:2|A5:4|D5:1 F5:1 Bb5:2|C6:2 A5:2|G5:4|r:4")},
   plan=['I:A:harp:arp:none:none', 'A:A:celesta:arp:long:none', 'A:A:flute:arp:long:tamb:celesta', 'B:B:flute:pad:root5:brush', 'A:A:celesta:arp:root5:brush:harp', 'C:C:choir:arp:long:none', 'B:B:clarinet:pad:root5:brush:celesta', 'A:A:flute:arp:root5:brush:clarinet', 'O:A:celesta:arp:long:none']),
 'brass': dict(bpm=126, bar=4, secs={
   'A': ('Bb Bb F F F7 F7 Bb Bb', "F5:.5 Bb5:.5 D6:1 D6:.5 C6:.5 Bb5:1|F5:1 D5:1 F5:2|C5:.5 F5:.5 A5:1 A5:.5 G5:.5 F5:1|C5:1 A4:1 C5:2|Eb5:.5 F5:.5 A5:1 C6:.5 A5:.5 F5:1|Eb5:1 C5:1 A5:1 G5:1|F5:.5 G5:.5 A5:.5 Bb5:.5 D6:1 F5:1|Bb5:2 r:2"),
   'B': ('Eb Eb Bb Bb C7 C7 F F', "G5:1 G5:.5 Bb5:.5 Eb6:1 Bb5:1|G5:1.5 F5:.5 Eb5:2|F5:1 F5:.5 Bb5:.5 D6:1 Bb5:1|F5:1.5 D5:.5 Bb4:2|E5:1 G5:.5 Bb5:.5 C6:1 Bb5:1|G5:1 E5:1 C5:2|F5:.5 A5:.5 C6:1 F6:1 Eb6:1|C6:1 A5:1 F5:1 r:1"),
   'C': ('Gm D Gm D Eb Bb C7 F', "D5:1 G5:1 Bb5:1 A5:.5 G5:.5|F#5:1.5 A5:.5 D5:2|Bb5:1 D6:1 G5:1 Bb5:1|A5:3 F#5:1|G5:1 Bb5:1 Eb6:1 D6:.5 C6:.5|D6:1 Bb5:1 F5:2|E5:1 G5:1 C6:1 Bb5:1|A5:2 F5:1 r:1")},
   plan=['I:A:accordion:oom:oom:none', 'A:A:brass:oom:oom:polka', 'A:A:brass:oom:oom:polka:clarinet', 'B:B:clarinet:oom:oom:polka', 'A:A:brass:oom:oom:polka:flute', 'C:C:accordion:oom:oom:brush:violin', 'B:B:clarinet:oom:oom:polka:brass', 'A:A:brass:oom:oom:polka:flute', 'A:A:brass:oom:oom:rock:clarinet', 'O:A:brass:oom:oom:polka']),
 'drift': dict(bpm=66, bar=4, secs={
   'A': ('Cmaj7 Cmaj7 Fmaj7 Fmaj7 Am7 Am7 G G', "G5:3 E5:1|B5:4|A5:3 E5:1|C6:4|B5:1 C6:1 E6:2|D6:2 C6:2|B5:3 G5:1|D5:4"),
   'B': ('Fmaj7 G Em Am7 Fmaj7 G C C', "A5:1 C6:1 E6:2|D6:3 B5:1|G5:1 B5:1 E6:2|C6:3 A5:1|F5:1 A5:1 C6:1 E6:1|D6:2 B5:2|C6:4|r:4"),
   'C': ('Dm7 Am7 Dm7 Am7 Bb F G G', "F5:2 A5:2|E5:3 C5:1|D5:1 F5:1 A5:2|C6:4|D6:2 Bb5:2|A5:2 C6:2|B5:4|r:4")},
   plan=['I:A:piano:arp:none:none', 'A:A:piano:arp:long:none', 'A:A:flute:pad:long:none:piano', 'B:B:violin:pad:long:none', 'C:C:choir:arp:long:none', 'A:A:piano:pad:long:none:flute', 'B:B:violin:arp:long:none:piano', 'O:A:piano:arp:long:none']),
 'sprocket': dict(bpm=144, bar=4, secs={
   'A': ('Cm Cm Ab Ab Fm Fm G G', "C5:.5 Eb5:.5 G5:.5 C6:.5 G5:.5 Eb5:.5 C5:1|D5:.5 Eb5:.5 G5:.5 D6:.5 C6:1 G5:1|C5:.5 Eb5:.5 Ab5:.5 C6:.5 Ab5:.5 Eb5:.5 C5:1|Eb6:1 D6:.5 C6:.5 Ab5:2|F5:.5 Ab5:.5 C6:.5 F6:.5 C6:.5 Ab5:.5 F5:1|G5:.5 Ab5:.5 C6:.5 Ab5:.5 F5:1 C5:1|D5:.5 G5:.5 B5:.5 D6:.5 B5:.5 G5:.5 D5:1|G5:1 F5:.5 Eb5:.5 D5:1 r:1"),
   'B': ('Eb Bb Cm Gm Ab Eb Fm G', "G5:1 Bb5:.5 G5:.5 Eb5:1 G5:1|F5:1 Bb5:.5 F5:.5 D5:2|Eb5:1 G5:.5 C6:.5 Eb6:1 D6:1|Bb5:1.5 A5:.5 G5:2|C6:1 Ab5:.5 C6:.5 Eb6:1 C6:1|Bb5:1 G5:1 Eb5:2|F5:.5 G5:.5 Ab5:1 C6:1 Ab5:1|G5:1 B5:1 D6:1 r:1"),
   'C': ('Cm G Cm G Ab Eb D7 G', "C6:1.5 G5:.5 Eb5:2|D6:1.5 B5:.5 G5:2|Eb6:1.5 C6:.5 G5:2|F6:1 D6:1 B5:2|Eb6:1 C6:1 Ab5:2|G5:1 Bb5:1 Eb6:2|F#5:1 A5:1 C6:1 D6:1|B5:2 G5:1 r:1")},
   plan=['I:A:music_box:tick:none:tick', 'A:A:music_box:tick:pulse:tick', 'A:A:glock:tick:pulse:rock:marimba', 'B:B:dulcimer:strum:pulse:rock', 'A:A:music_box:tick:pulse:rock:glock', 'C:C:violin:pad:root5:tick:pizz', 'B:B:dulcimer:strum:pulse:rock:violin', 'A:A:glock:tick:pulse:rock:marimba', 'A:A:violin:tick:pulse:rock:glock', 'O:A:music_box:tick:long:tick']),
 'cinder': dict(bpm=92, bar=4, secs={
   'A': ('Cm Cm Fm Cm Ab Fm G G', "C5:2 Eb5:1 D5:1|C5:1 G4:3|F5:2 Ab5:1 G5:1|Eb5:4|C6:1.5 Bb5:.5 Ab5:2|Ab5:1 G5:1 F5:2|G5:1 Ab5:.5 G5:.5 D5:2|B4:3 r:1"),
   'B': ('Cm Db Cm Db Fm Cm Db G', "G5:1 G5:.5 Ab5:.5 G5:1 Eb5:1|F5:1 Ab5:1 Db6:2|C6:1 G5:.5 C6:.5 Eb6:1 C6:1|Db6:1 Ab5:1 F5:2|C6:.5 Db6:.5 C6:.5 Ab5:.5 F5:2|Eb5:1 G5:1 C6:2|Db6:1.5 C6:.5 Ab5:1 F5:1|G5:2 B5:1 r:1"),
   'C': ('Ab Eb Bb Fm Ab Eb G G', "C6:2 Ab5:2|Bb5:3 G5:1|F5:1 Bb5:1 D6:2|C6:3 Ab5:1|Eb6:2 C6:2|Bb5:1 G5:1 Eb5:2|D5:1 G5:1 B5:1 D6:1|G5:3 r:1")},
   plan=['I:A:cello:pad:long:none', 'A:A:cello:pad:pulse:toms', 'A:A:bassoon:pad:pulse:toms:cello', 'B:B:horn:stab:pulse:toms', 'C:C:violin:pad:root5:march', 'A:A:cello:pad:pulse:toms:bassoon', 'B:B:horn:stab:pulse:rock:violin', 'O:A:cello:pad:long:toms']),
 'kettle': dict(bpm=108, bar=4, secs={
   'A': ('Gmaj7 Em7 Am7 D7 Gmaj7 Em7 Am7 D7', "D5:.5 G5:1 B5:.5 A5:1 G5:1|E5:.5 G5:1 A5:.5 B5:2|C6:.5 B5:1 A5:.5 E5:1 G5:1|F#5:2.5 r:1.5|B5:.5 D6:1 B5:.5 A5:1 G5:1|G5:.5 A5:1 G5:.5 E5:2|A5:.5 C6:1 B5:.5 A5:1 E5:1|D5:2.5 r:1.5"),
   'B': ('Cmaj7 D7 Bm7 Em7 Cmaj7 D7 G G', "E5:1 G5:1 C6:1.5 B5:.5|A5:1.5 F#5:.5 D5:2|D5:1 F#5:1 B5:1.5 A5:.5|G5:3 r:1|E5:.5 G5:1 C6:.5 E6:1 D6:1|C6:.5 A5:1 F#5:.5 D5:2|G5:1.5 B5:.5 D6:1 B5:1|G5:2.5 r:1.5"),
   'C': ('Em7 A7 Em7 A7 Am7 Am7 D7 D7', "G5:1 B5:1 E6:2|C#6:1.5 B5:.5 A5:2|G5:.5 A5:.5 B5:1 G5:1 E5:1|A5:3 r:1|C6:1 A5:1 E5:2|G5:1.5 A5:.5 C6:2|B5:1 A5:1 F#5:1 A5:1|D5:3 r:1")},
   plan=['I:A:guitar:bossa:root5:none', 'A:A:recorder:bossa:root5:bossa', 'A:A:recorder:bossa:root5:bossa:vibes', 'B:B:clarinet:bossa:root5:bossa', 'A:A:recorder:bossa:root5:bossa:clarinet', 'C:C:vibes:bossa:root5:bossa', 'B:B:clarinet:bossa:root5:bossa:recorder', 'A:A:recorder:bossa:root5:bossa:vibes', 'O:A:guitar:bossa:long:none']),
}
SOFT = {'brass': .62, 'horn': .78, 'trombone': .6, 'sax': .7, 'violin': .76, 'choir': .8, 'accordion': .66, 'glock': .6, 'celesta': .9, 'music_box': .95, 'harp': .9, 'guitar': .92, 'piano': .8, 'cello': .88}


def play(name):
    s = SONGS[name]; n = s['bar']; S = Song(s['bpm'], n); sw = s.get('swing', 0)
    plan = [(p.split(':') + [''])[:7] for p in s['plan']]; secs = {k: (c.split(), m.split('|')) for k, (c, m) in s['secs'].items()}
    for k, (c, m) in secs.items():
        assert len(c) == len(m), (name, k, len(c), len(m))
        for i, b in enumerate(m): assert abs(sum(float(t.split(':')[1]) for t in b.split()) - n) < 1e-6, (name, k, i, b)
    half = lambda kind, L: list(range(L // 2, L)) if kind == 'I' else list(range(L // 2)) if kind == 'O' else list(range(L))     # an opening and a close take half a verse
    bars = [(pi, i) for pi, p in enumerate(plan) for i in half(p[0], len(secs[p[1]][0]))]
    def sung(inst, bar, text, v, up=0):
        """A line of the tune, with the off-beats late when the song swings."""
        b = bar * n
        for tok in text.split():
            note, d = tok.split(':'); d = float(d)
            if note != 'r':
                on = b + (sw if abs(b % 1 - .5) < 1e-6 else 0); S.note(inst, on, midi(note) + 12 * up, d - (on - b), v * SOFT.get(inst, .85) * (1 if abs(b - round(b)) < 1e-6 else .87))
            b += d
    low = {'cello': -1, 'horn': -1, 'trombone': -1, 'bassoon': -1, 'sax': -1, 'guitar': 0, 'glock': 0}
    for x, (pi, i) in enumerate(bars):
        kind, sec, lead, comp, bass, drums, second = plan[pi]; chs, mel = secs[sec]; ch = chs[i]; here = [j for p, j in bars if p == pi]; at = here.index(i); last = at == len(here) - 1
        nxt = secs[plan[bars[x + 1][0]][1]][0][bars[x + 1][1]] if x + 1 < len(bars) else ch
        b = x * n; r, _ = chord(ch); R = r + (36 if r >= 4 else 48); nr, _ = chord(nxt); N = nr + (36 if nr >= 4 else 48); V = voice(ch, 60); F, O = R + 7, R + 12; ap = N - 1 if N != R else R + 2
        quiet = .72 + .26 * at / max(1, len(here) - 1) if kind == 'I' else 1
        if kind != 'I' or lead in ('harp', 'piano', 'guitar', 'music_box', 'cello', 'accordion', 'mandolin'): sung(lead, x, mel[i], .9 * (.94 if kind == 'I' else 1), low.get(lead, 0))
        if second: sung(second, x, mel[i], .5, low.get(second, 0) if second not in ('glock', 'celesta', 'flute') or lead != second else 0) if pi % 2 else [S.note(second, b + k * n / 2, V[(k + 1) % len(V)] + (0 if second in low and low[second] else 12), n / 2, .5 * SOFT.get(second, .85)) for k in (0, 1)]
        if pi + 1 < len(plan) and plan[pi + 1][2] != lead and at >= len(here) - 2: sung(plan[pi + 1][2], x, mel[i], .28 + .2 * (at - len(here) + 2), low.get(plan[pi + 1][2], 0))
        if pi and plan[pi - 1][2] != lead and at < 2: sung(plan[pi - 1][2], x, mel[i], .42 - .2 * at, low.get(plan[pi - 1][2], 0))
        # ---- under it
        q = quiet
        if kind == 'I':                                                                            # the opening swells into the verse, so nothing starts with a jump
            k = (at + 1) / len(here)
            for m in V: S.note('slow_strings', b, m, n, .14 + .3 * k)
            if at: S.note('cello' if s['bpm'] < 100 else 'bass', b, R, n * .95, .3 + .45 * k)
            if at >= len(here) - 2: [S.drum('shaker' if s['bpm'] > 90 else 'ride', b + o * .5, (.16 + .2 * k) * (1 if o % 2 == 0 else .7)) for o in range(n * 2)]
        elif at < 2 and pi == 1: [S.note('slow_strings', b, m, n, .3 - .12 * at) for m in V]
        if comp == 'pad':
            for m in V: S.note('slow_strings' if s['bpm'] < 100 else 'strings', b, m, n, .46 * q)
        elif comp == 'arp':
            for k in range(n * 2): S.note('harp' if name in ('lantern', 'spindle') else 'piano' if name == 'drift' else 'guitar', b + k * .5, sorted(V + [V[0] + 12])[[0, 1, 2, 3, 2, 1, 2, 1][k % 8] % (len(V) + 1)], 1, (.52 if k % 4 == 0 else .4) * q)
            if kind not in 'IO':
                for m in V: S.note('slow_strings', b, m, n, .3)
        elif comp == 'stab':
            for o, d in ((0, .4), (1.5, .4), (2, .4), (3.5, .3)):
                for m in V: S.note('strings', b + o, m, d, .55 * q); S.note('trombone', b + o, m - 12, d, .34 * q) if o in (0, 2) else None
        elif comp == 'strum':
            for k in range(n * 2):
                if n == 3 and k % 3 == 1: continue
                for j, m in enumerate(V): S.note('mandolin' if name == 'spindle' else 'guitar', b + k * .5 + j * .012, m, .45, (.52 if k % (3 if n == 3 else 4) == 0 else .36) * q)
        elif comp == 'offbeat':
            for o in (1, 3):
                for m in V: S.note('piano', b + o + .0, m, .4, .46 * q)
            if at % 2: [S.note('piano', b + 2.5 + sw, m, .3, .36 * q) for m in V]
        elif comp == 'oom':
            for o in (1, 3):
                for m in V: S.note('accordion', b + o, m, .4, .5 * q); S.note('horn', b + o, m, .3, .36 * q)
        elif comp == 'tick':
            for k in range(n * 2): S.note('pizz', b + k * .5, V[[0, 2, 1, 2][k % 4]] + (12 if k % 4 == 1 else 0), .3, (.55 if k % 2 == 0 else .4) * q)
        elif comp == 'bossa':
            for o in (0, 1.5, 3) if at % 2 == 0 else (.5, 2, 3):
                for m in V: S.note('guitar', b + o, m, .6, .5 * q)
        # ---- bass
        who = {'walk': 'upright', 'oom': 'tuba', 'long': 'cello' if s['bpm'] < 100 else 'upright'}.get(bass, 'pizz' if name == 'sprocket' else 'bass')
        pat = {'none': [], 'long': [(0, R, n)], 'root5': [(0, R, 1.5), (n / 2 if n == 4 else 1.5, F, 1), (n - .5, ap, .5)], 'pulse': [(k * .5, R if k % 4 != 3 else O, .4) for k in range(n * 2 - 1)] + [(n - .5, ap, .4)],
               'walk': [(0, R, .9), (1, V[1] - 24 if V[1] - 24 > 28 else V[1] - 12, .9), (2, F, .9), (3, ap, .9)], 'oom': [(0, R, .8), (2, F if not last else R, .8)] + ([(3, ap, .8)] if at % 4 == 3 else [])}[bass]
        for o, m, d in pat: S.note(who, b + o, m if m > 27 else m + 12, d, (.84 if bass != 'long' else .6) * q)
        # ---- drums
        D = lambda nm, o, v: S.drum(nm, b + o, v * (.7 if kind == 'O' else 1))
        if drums == 'march':
            for o in (0, 2): D('kick', o, .85)
            for o, v in ((0, .35), (.5, .3), (1, .7), (1.5, .3), (1.75, .3), (2, .35), (2.5, .3), (3, .7), (3.5, .4), (3.75, .4)): D('snare', o, v)
        elif drums == 'rock':
            for o in (0, 2) + ((2.5,) if at % 2 else ()): D('kick', o, .9)
            for o in (1, 3): D('snare', o, .72)
            for k in range(8): D('hat', k * .5, .5 if k % 2 == 0 else .36)
        elif drums == 'swing':
            for o in (0, 1, 1.5 + sw, 2, 3, 3.5 + sw): D('ride', o, .46)
            for o in (1, 3): D('hat', o, .42)
            D('kick', 0, .55); D('kick', 2, .45)
            if at % 4 == 3: D('snare', 2.5 + sw, .5); D('snare', 3.5 + sw, .45)
        elif drums == 'brush':
            for k in range(n * 2): D('shaker', k * .5, .34 if k % 2 == 0 else .22)
            D('kick', 0, .5); D('rim', n / 2, .38)
        elif drums == 'jig':
            for o, v in ((0, .7), (1.5, .5)): D('kick', o, v)
            for k in range(6): D('tamb' if k % 3 == 0 else 'shaker', k * .5, .42 if k % 3 == 0 else .3)
            if at % 2: D('snare', 1.5, .42)
        elif drums == 'tamb':
            for o in range(0, n, 2): D('tamb', o + 1, .26)
        elif drums == 'polka':
            for o in (0, 2): D('kick', o, .85)
            for o in (1, 3): D('snare', o, .62); D('hat', o, .4)
            if at % 4 == 3: [D('snare', 3 + k * .25, .4 + .1 * k) for k in range(4)]
        elif drums == 'tick':
            for k in range(8): D('rim' if k % 2 == 0 else 'hat', k * .5, .46 if k % 4 == 0 else .3)
        elif drums == 'toms':
            for nm, o, v in (('tom_lo', 0, .85), ('tom_lo', .75, .6), ('tom_mid', 1.5, .65), ('tom_lo', 2, .8), ('tom_mid', 3, .6), ('tom_hi', 3.5, .5)): D(nm, o, v)
        elif drums == 'bossa':
            for o in ((0, 1.5, 3) if at % 2 == 0 else (1, 2)): D('rim', o, .46)
            for k in range(8): D('shaker', k * .5, .32 if k % 2 else .24)
            D('kick', 0, .5); D('kick', 1.5, .4); D('kick', 2, .5)
        if last and kind not in 'IO' and drums in ('march', 'rock', 'polka', 'swing') and n == 4: [D(nm, o, .66) for nm, o in (('tom_hi', 3), ('tom_mid', 3.33), ('tom_lo', 3.66))]
        if at == 0 and pi > 1 and drums in ('rock', 'march', 'polka'): D('crash', 0, .6)
    end = len(bars) * n; r, _ = chord(secs[plan[-1][1]][0][0]); R = r + (36 if r >= 4 else 48)                                    # home, and let it ring
    for m in voice(secs[plan[-1][1]][0][0], 60): S.note('strings' if s['bpm'] >= 100 else 'slow_strings', end, m, n * 1.5, .5); S.note(plan[-1][2], end, m + 12 * (1 + low.get(plan[-1][2], 0)), n, .5)
    S.note('bass' if s['bpm'] >= 100 else 'cello', end, R, n, .7)
    return S.render(name, end + n * 2)


if __name__ == '__main__':
    for nm in sys.argv[1:] or SONGS: print(nm, round(play(nm), 1), 's')
