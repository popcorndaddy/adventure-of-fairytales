import sys; sys.path.insert(0,'/home/user/adventure-of-fairytales/tools/industry_art/zview')
from zview import *
IND='/home/user/audit/industry-mod/res/assets/aof_industry'
ROOT={'aof_industry':IND+'/textures','minecraft':'/home/user/refs/mca/assets/minecraft/textures','b1':'/home/user/b1/tex'}
MR=IND+'/models'
def scene(**k): return Scene(ROOT,**k)
