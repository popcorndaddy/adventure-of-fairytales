"""Fixes after the owner's notes: smaller pins (the compass pin moves to its top edge), item icons that match the
physical items (Pin Board, Sticker Base, Sticky Note). Preview only."""
import sys; sys.path.insert(0,'/home/user/b1')
src=open('/home/user/b1/pin.py').read()
src=src.replace("((12,11.2),(19.5,10.3),(25.75,8.75))","((12,11.2),(19.5,10.3),(25.75,10.2))").replace("box([x-0.4,y-0.4,14.2],[x+0.4,y+0.4,14.9]","box([x-0.25,y-0.25,14.35],[x+0.25,y+0.25,14.9]")
exec(src)
STK=['6f6b63','9e9a90','b8b4aa','cfcbc1','e2ded4','efece4','f8f6f0','ffffff']
S=Sheet('sticker_base'); S.put(0,0,[
 "................",
 "................",
 "..111111111111..",
 ".15677777777761.",
 ".16777777767751.",
 ".16777777677751.",
 ".16777777777751.",
 ".16777777777751.",
 ".16777777777751.",
 ".16777777777751.",
 ".16777777777651.",
 ".1677777775431..",
 ".167777775321...",
 ".15666665221....",
 "..1111111.......",
 "................"],STK); S.save()
S=Sheet('sticky_note_item'); S.put(0,0,[
 "................",
 "................",
 "..000000000000..",
 "..022222222220..",
 "..033333333330..",
 "..067777777760..",
 "..072117217760..",
 "..077777777760..",
 "..071271127760..",
 "..077777777760..",
 "..072172777760..",
 "..07777777540...",
 "..0777777630....",
 "..067776520.....",
 "..00000000......",
 "................"],NOTE); S.save()
# Pin Board icon: the framed board itself, with a few stickers
r=wood_ramp('spruce'); pb=Image.open(f'{TX}/particle_board.png')
S=Sheet('pinboard_item'); S.put(0,0,[
 "................",
 "................",
 "1555555555555531",
 "5444444444444442",
 "54............32",
 "54............32",
 "54............32",
 "54............32",
 "54............32",
 "54............32",
 "54............32",
 "54............32",
 "5333333333333332",
 "1222222222222221",
 "................",
 "................"],r)
for y in range(4,12):
    for x in range(2,14): S.im.putpixel((x,y),pb.getpixel((x,y)))
S.put(3,5,[".6.","656"],STAR); S.put(3,7,[".4."],STAR)                     # star sticker
S.put(7,5,["666","676","565"],NOTE); S.put(8,5,["3"],NOTE)               # sticky note with its pin
S.put(11,8,["55","43"],HEART)                                             # heart sticker
S.put(4,9,["7766"],['','','','','','5e6a70','a6b8bf','e6f2f5'])          # pinned paper slip
S.save()
print('pin2 ok')
