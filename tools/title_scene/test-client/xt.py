import sys,time
from Xlib import X,XK,display
from Xlib.ext import xtest
d=display.Display(':99')
def click(x,y):
    xtest.fake_input(d,X.MotionNotify,x=x,y=y);d.sync();time.sleep(.5)
    xtest.fake_input(d,X.ButtonPress,1);d.sync();time.sleep(.12);xtest.fake_input(d,X.ButtonRelease,1);d.sync()
def key(k):
    c=d.keysym_to_keycode(XK.string_to_keysym(k));xtest.fake_input(d,X.KeyPress,c);d.sync();time.sleep(.1);xtest.fake_input(d,X.KeyRelease,c);d.sync()
a=sys.argv[1:]
click(int(a[1]),int(a[2])) if a[0]=='click' else key(a[1])
