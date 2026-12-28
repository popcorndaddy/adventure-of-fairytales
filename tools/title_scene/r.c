#include <math.h>
#include <stdlib.h>
#include <string.h>
typedef struct{float x,y,z;}V;
static V sub(V a,V b){V r={a.x-b.x,a.y-b.y,a.z-b.z};return r;}
static V cr(V a,V b){V r={a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x};return r;}
static float dt(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;}
static V nrm(V a){float l=sqrtf(dt(a,a))+1e-9f;V r={a.x/l,a.y/l,a.z/l};return r;}
static V bil(const V*q,float s,float t){V r;float a=(1-s)*(1-t),b=s*(1-t),c=s*t,d=(1-s)*t;
 r.x=q[0].x*a+q[1].x*b+q[2].x*c+q[3].x*d;r.y=q[0].y*a+q[1].y*b+q[2].y*c+q[3].y*d;r.z=q[0].z*a+q[1].z*b+q[2].z*c+q[3].z*d;return r;}
static int hit(V o,V d,float mx,V a,V b,V c){V e1=sub(b,a),e2=sub(c,a),p=cr(d,e2);float det=dt(e1,p);if(fabsf(det)<1e-7f)return 0;float iv=1/det;V t=sub(o,a);float u=dt(t,p)*iv;if(u<0||u>1)return 0;V q=cr(t,e1);float v=dt(d,q)*iv;if(v<0||u+v>1)return 0;float k=dt(e2,q)*iv;return k>.05f&&k<mx;}
/* P: nq*4*3 world corners (tl,tr,br,bl in texture space), uv: nq*4 (u,v,w,h texels; w<0 mirrored), layer: nq (1=outer skin: casts no shadow)
   lights: nl*8 (x,y,z, r,g,b, falloff, shadow) falloff 0 = directional (xyz = direction to light); amb: up rgb, down rgb */
void draw(int nq,const float*Pf,const float*uv,const int*layer,const float*tex,const float*glow,int tw,int th,int nl,const float*L,const float*amb,
 int W,int H,float F,float cx,float cy,float D,float*out,float*zb,const float*rim,int SUB){
 const V*P=(const V*)Pf;
 #pragma omp parallel for schedule(dynamic,4)
 for(int q=0;q<nq;q++){const V*c=P+q*4;const float*r=uv+q*4;int tnu=(int)(fabsf(r[2])+.5f),tnv=(int)(r[3]+.5f);if(!tnu||!tnv)continue;int nu=tnu*SUB,nv=tnv*SUB;
  V n=nrm(cr(sub(c[1],c[0]),sub(c[3],c[0])));V n2=nrm(cr(sub(c[2],c[1]),sub(c[3],c[2])));n.x+=n2.x;n.y+=n2.y;n.z+=n2.z;n=nrm(n);
  for(int j=0;j<nv;j++)for(int i=0;i<nu;i++){int tu=(int)r[0]+(r[2]<0?tnu-1-i/SUB:i/SUB),tv=(int)r[1]+j/SUB;if(tu<0||tv<0||tu>=tw||tv>=th)continue;const float*t=tex+(tv*tw+tu)*4;if(t[3]<.1f)continue;
   V p=bil(c,(i+.5f)/nu,(j+.5f)/nv);V e={-p.x,-p.y,D-p.z};e=nrm(e);V N=n;if(dt(N,e)<0){N.x=-N.x;N.y=-N.y;N.z=-N.z;}
   float gr=1;V ed={0,0,0};float eg=0;
   if(SUB>1){unsigned h=(unsigned)(tu*73856093)^(unsigned)(tv*19349663)^(unsigned)((i%SUB)*83492791)^(unsigned)((j%SUB)*2654435);h^=h>>13;h*=1274126177u;h^=h>>16;gr=.80f+.40f*((h&1023)/1023.f);
     if(tnu>1&&(i==0||i==nu-1)){V a=bil(c,i?1.f:0.f,.5f),m=bil(c,.5f,.5f);a=nrm(sub(a,m));ed.x+=a.x;ed.y+=a.y;ed.z+=a.z;eg=1;}
     if(tnv>1&&((j==0&&!(layer[q]&2))||(j==nv-1&&!(layer[q]&4)))){V a=bil(c,.5f,j?1.f:0.f),m=bil(c,.5f,.5f);a=nrm(sub(a,m));ed.x+=a.x;ed.y+=a.y;ed.z+=a.z;eg=1;}
     if(eg>0)ed=nrm(ed);}
   float k=.5f+.5f*N.y,R=amb[0]*k+amb[3]*(1-k),G=amb[1]*k+amb[4]*(1-k),B=amb[2]*k+amb[5]*(1-k);
   for(int l=0;l<nl;l++){const float*a=L+l*8;V d;float at=1,mx=1e9f;if(a[6]==0){d.x=a[0];d.y=a[1];d.z=a[2];d=nrm(d);}else{d.x=a[0]-p.x;d.y=a[1]-p.y;d.z=a[2]-p.z;mx=sqrtf(dt(d,d));d=nrm(d);at=1/(1+mx*mx/(a[6]*a[6]));}
    if(eg>0){float q2=dt(ed,d);if(q2>.25f){q2=(q2-.25f)*(a[6]==0?.30f:.42f)*at;R+=a[3]*q2;G+=a[4]*q2;B+=a[5]*q2;}}
    float w=dt(N,d);float ww=(w+.25f)/1.25f;if(ww<=0)continue;ww*=ww; /* soft wrap */
    if(a[7]>0){V o={p.x+N.x*.08f,p.y+N.y*.08f,p.z+N.z*.08f};int s=0;for(int m=0;m<nq&&!s;m++){if(m==q||(layer[m]&1))continue;const V*g=P+m*4;s=hit(o,d,mx,g[0],g[1],g[2])||hit(o,d,mx,g[0],g[2],g[3]);}if(s)ww*=1-a[7];}
    R+=a[3]*ww*at;G+=a[4]*ww*at;B+=a[5]*ww*at;}
   float fr=1-fabsf(dt(N,e));fr=fr*fr*fr;float col[3]={t[0]*R*gr+rim[0]*fr,t[1]*G*gr+rim[1]*fr,t[2]*B*gr+rim[2]*fr};
   if(glow){const float*g=glow+(tv*tw+tu)*4;for(int k2=0;k2<3;k2++)col[k2]+=g[k2]*g[3];}
   V k4[4]={bil(c,(float)i/nu,(float)j/nv),bil(c,(i+1.f)/nu,(float)j/nv),bil(c,(i+1.f)/nu,(j+1.f)/nv),bil(c,(float)i/nu,(j+1.f)/nv)};
   float X[4],Y[4],Z[4];for(int m=0;m<4;m++){float s=F/(D-k4[m].z);X[m]=cx+k4[m].x*s;Y[m]=cy-k4[m].y*s;Z[m]=D-k4[m].z;}
   for(int T=0;T<2;T++){int a=0,b=T+1,d=T+2;float x0=fminf(X[a],fminf(X[b],X[d])),x1=fmaxf(X[a],fmaxf(X[b],X[d])),y0=fminf(Y[a],fminf(Y[b],Y[d])),y1=fmaxf(Y[a],fmaxf(Y[b],Y[d]));
    int ix0=x0<0?0:(int)x0,ix1=x1>W-1?W-1:(int)x1,iy0=y0<0?0:(int)y0,iy1=y1>H-1?H-1:(int)y1;float den=(Y[b]-Y[d])*(X[a]-X[d])+(X[d]-X[b])*(Y[a]-Y[d]);if(fabsf(den)<1e-7f)continue;
    for(int y=iy0;y<=iy1;y++)for(int x=ix0;x<=ix1;x++){float px=x+.5f,py=y+.5f;float l1=((Y[b]-Y[d])*(px-X[d])+(X[d]-X[b])*(py-Y[d]))/den,l2=((Y[d]-Y[a])*(px-X[d])+(X[a]-X[d])*(py-Y[d]))/den,l3=1-l1-l2;if(l1<-1e-3f||l2<-1e-3f||l3<-1e-3f)continue;
     float z=l1*Z[a]+l2*Z[b]+l3*Z[d];int o=y*W+x;
     
     if(z<zb[o]){zb[o]=z;out[o*4]=col[0];out[o*4+1]=col[1];out[o*4+2]=col[2];out[o*4+3]=1;}
    }}}}}
