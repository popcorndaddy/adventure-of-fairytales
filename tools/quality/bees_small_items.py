import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pix import draw, strip
OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../dev/quality/bees_materials/'); os.makedirs(OUT,exist_ok=True)
def chk(g):
    for i,r in enumerate(g): assert len(r)==16,(i,r,len(r))
    assert len(g)==16
    return g
# ---- Storm Charge: brass-capped glass ampoule with a bolt inside
PC={'0':'#1b2330','1':'#22314a','2':'#2f4a6c','3':'#5f8fb8','w':'#e6f6ff','b':'#6b4a1c','B':'#b8873a','Y':'#ecc96e','6':'#5fe3f5','c':'#e6feff','8':'#2a8fa8'}
charge=[
"................",
"......0000......",
".....0YBBb0.....",
".....0bbbb0.....",
"......0320......",
"......0210......",
".....003100.....",
"....03222110....",
"...0322286110...",
"...0w2286c110...",
"...0w28c68110...",
"...03286c2110...",
"...0328c22110...",
"....01882110....",
".....000000.....",
"................"]
c2=[r.replace('c','6') for r in charge]
c3=[r.replace('6','8').replace('c','6') for r in charge]
strip([draw(chk(charge),PC),draw(chk(c2),PC),draw(chk(c3),PC),draw(chk(c2),PC)]).save(OUT+'storm_charge.png')
# ---- Storm Core: a charged orb held up by a steel cradle with two side prongs
PK={'0':'#1c1e28','1':'#3c4152','2':'#565c70','4':'#7e8498','5':'#aeb4c4','a':'#0f3560','b':'#1c62a6','d':'#2f9fd8','6':'#5fe3f5','c':'#c8fbff','w':'#ffffff'}
core=[
"................",
"................",
".....000000.....",
"..0.0d6666b0.0..",
".050d66cc66b050.",
".04d66cw666db20.",
".04d66c6666db20.",
".04d66666666b20.",
".04dd6666666b20.",
".024bd66666bb20.",
"..024bbd6dbb20..",
"..0225bbbbb420..",
"...0554444420...",
"....02222220....",
".....000000.....",
"................"]
dim=[r.replace('w','c').replace('cc','66') for r in core]
strip([draw(chk(core),PK),draw(chk(dim),PK)]).save(OUT+'storm_core.png')
# ---- Royal Seal: a purple wax seal with a gold crown pressed in, on a red ribbon
PR={'0':'#2e1240','1':'#4f2370','2':'#6e3596','3':'#8f52b8','4':'#b78ad6','g':'#7a4a10','G':'#d5a238','Y':'#f6dc7c','r':'#7a1a2a','R':'#c23a44'}
seal=[
"................",
"......0000......",
"...000444300....",
"..03443333320...",
"..0434Y3Y3Y210..",
".0333GYGYGYG210.",
".04333GGGGG3210.",
".03333GGGGG3210.",
".03233ggggg2210.",
".0223333332210..",
"..0222222221110.",
".001222222110...",
"...0011111100...",
".....000000.....",
"................",
"................"]
draw(chk(seal),PR).save(OUT+'royal_seal.png')
# ---- Crown Sigil: a small gold crown set with one purple gem
PS={'0':'#4a2a03','1':'#8a5a12','2':'#c58f2a','3':'#ecc96e','4':'#fff0a8','p':'#3a1a5e','q':'#7a45bd','v':'#b98ae6','x':'#f0e2ff'}
sig=['................', '................', '................', '.....0.....0....', '..0.040.0.040.0.', '.040030040030040', '..00303030303000', '..033233q2332210', '..03322qvq222210', '..03322vxp222210', '..033222p2222210', '..04444444443310', '..01211211211110', '...0000000000000', '................', '................']
draw(chk(sig),PS).save(OUT+'crown_sigil.png')
# ---- Thunder Bell: vanilla bell shape in storm steel with a cyan band and bolt
PB={'0':'#1c1e28','1':'#2b2e3b','2':'#3c4152','3':'#565c70','4':'#7e8498','5':'#aeb4c4','7':'#d9dde6','6':'#5fe3f5','8':'#2a8fa8','c':'#c8fbff'}
bell=[
"................",
".......00.......",
"......0540......",
"......0000......",
".....057430.....",
"....05743320....",
"....05743620....",
"....05746320....",
"....05766620....",
"....05743620....",
"...0574436320...",
"...0574433322...",
"..066666688880..",
"..0444333332210.",
"...0002222000...",
"................"]
bell=[r for r in bell]
b2=[r.replace('6','c') for r in bell]
strip([draw(chk(bell),PB),draw(chk(b2),PB)]).save(OUT+'thunder_bell.png')
