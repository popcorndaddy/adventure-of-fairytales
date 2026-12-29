from tex import grid
from PIL import Image
CU={'0':'5a2c1e','1':'7c3d29','2':'9a5038','3':'b26247','4':'c87456','5':'d67b5b','6':'e3826c','7':'f0a48c'}
# copper tube: lit top rows, banded seams every 4 px, darker underside
tube=["7666667666666676","6555556555555565","5444445444444454","4333334333333343",
      "4333334333333343","3222223222222232","2111112111111121","1000001000000010"]*2
grid(tube,CU).save('tex/fluid_pipe.png')
W={'f':'c87456','g':'e3826c','h':'7c3d29','w':'2d4fb0','x':'3d63c9','y':'5a82dd','z':'8fb2ee','s':'d9e6f7'}
win=["gggggggggggggggg","ffffffffffffffff","hhhhhhhhhhhhhhhh",
     "zzszzzzzzszzzzzz","yyzyyyyyyyzyyyyy","yyyyyyyyyyyyyyyy","xyyyxyyyyxyyyyxy","xxxxxxxxxxxxxxxx",
     "xxwxxxxxxwxxxxxx","wwwwwwwwwwwwwwww","wwwwwwwwwwwwwwww","wwwwwwwwwwwwwwww","hhhhhhhhhhhhhhhh",
     "ffffffffffffffff","hhhhhhhhhhhhhhhh","hhhhhhhhhhhhhhhh"]
grid(win,W).save('tex/fluid_pipe_window.png')
print('ftex ok')
