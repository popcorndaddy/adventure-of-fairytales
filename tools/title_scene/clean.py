import cv2,numpy as np,torch
torch.set_num_threads(2)
M=torch.jit.load('big-lama.pt',map_location='cpu').eval()
def lama(im,mask):
    h,w=mask.shape; H,W=(h+7)//8*8,(w+7)//8*8
    a=cv2.copyMakeBorder(im,0,H-h,0,W-w,cv2.BORDER_REFLECT); m=cv2.copyMakeBorder(mask,0,H-h,0,W-w,cv2.BORDER_REFLECT)
    t=torch.from_numpy(a[...,::-1].copy()).permute(2,0,1)[None].float()/255; k=torch.from_numpy((m>0).astype(np.float32))[None,None]
    with torch.no_grad(): o=M(t,k)[0].permute(1,2,0).numpy()
    return np.clip(o*255,0,255).astype(np.uint8)[:h,:w,::-1]
def fill(im,mask,box,scale=1.0):
    x0,y0,x1,y1=box; c=im[y0:y1,x0:x1]; m=mask[y0:y1,x0:x1]
    cs=cv2.resize(c,None,fx=scale,fy=scale,interpolation=cv2.INTER_AREA) if scale!=1 else c
    ms=cv2.resize(m,(cs.shape[1],cs.shape[0]),interpolation=cv2.INTER_NEAREST)
    o=lama(cs,ms); o=cv2.resize(o,(c.shape[1],c.shape[0]),interpolation=cv2.INTER_CUBIC)
    f=cv2.GaussianBlur((m>0).astype(np.float32),(0,0),2.0); f=np.maximum(f,(m>0)*1.0)[...,None]
    out=im.copy(); out[y0:y1,x0:x1]=np.clip(o*f+c*(1-f),0,255); return out
def poly(pts): 
    m=np.zeros((1080,1920),np.uint8); cv2.fillPoly(m,[np.array(pts,np.int32)],255); return m
if __name__=='__main__':
    s=cv2.imread('s.png')
    # logo
    m=poly([(590,170),(640,80),(790,75),(900,15),(1040,15),(1050,80),(1200,100),(1210,190),(1255,205),(1320,340),(1310,390),(1260,415),(1000,455),(925,455),(640,425),(600,300)])
    o=fill(s,m,(330,0,1590,700),.5)
    # dragon
    d=poly([(1255,115),(1330,98),(1480,112),(1555,150),(1572,150),(1625,160),(1648,112),(1720,95),(1835,95),(1838,112),(1775,128),(1768,165),(1690,205),(1640,205),(1700,250),(1690,285),(1650,285),(1640,255),(1550,255),(1540,215),(1500,222),(1440,215),(1360,190),(1290,140)])
    o=fill(o,d,(1100,0,1920,560),1.0)
    # figure and stick
    c=poly([(330,828),(345,790),(430,610),(425,570),(480,545),(485,455),(530,455),(650,470),(720,530),(720,560),(670,650),(700,670),(780,725),(905,810),(905,835),(885,838),(760,765),(735,775),(745,830),(765,895),(770,928),(672,934),(660,876),(600,862),(395,858),(388,820)])
    o=fill(o,c,(150,330,1110,1010),.75)
    # flames + smoke (the logs and stones stay)
    f=poly([(845,880),(835,835),(845,780),(880,740),(850,640),(855,590),(900,560),(1000,560),(1010,690),(995,760),(1025,820),(1035,868),(1000,868),(925,828),(905,835),(870,865)])
    o=fill(o,f,(600,330,1360,1010),.8)
    cv2.imwrite('plate.png',o)
