import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pix import draw, strip
OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../dev/quality/bees_materials/'); os.makedirs(OUT,exist_ok=True)
P={"0":"#1c1e28","1":"#2b2e3b","2":"#3c4152","3":"#565c70","4":"#7e8498","5":"#aeb4c4","7":"#d9dde6","6":"#5fe3f5","8":"#2a9fb8","r":"#e8ecf2"}
# Stormforged Plate: a riveted steel sheet at an angle with a cyan bolt etched in it; the bolt pulses
plate=[
"................",
"................",
"................",
"................",
"......0000000000",
".....0r555555530",
"....07544464430.",
"...07444664430..",
"..07446444330...",
"..0r4444433r0...",
"..02222222220...",
"..00000000000...",
"................",
"................",
"................",
"................"]
fr=[draw(plate,P), draw(plate,dict(P,**{'6':'#9af2ff'})), draw(plate,dict(P,**{'6':'#e6feff'})), draw(plate,dict(P,**{'6':'#9af2ff'}))]
strip(fr).save(OUT+'stormforged_plate.png')
