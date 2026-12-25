// 封面用的小型路徑追蹤器：方塊世界＋一些小盒子，真的讓光反彈。用法：trace scene.bin out.bin W H spp
#include <cstdio>
#include <cmath>
#include <vector>
#include <cstdint>
#include <algorithm>
using namespace std;
struct V{float x,y,z;};
static V operator+(V a,V b){return{a.x+b.x,a.y+b.y,a.z+b.z};} static V operator-(V a,V b){return{a.x-b.x,a.y-b.y,a.z-b.z};}
static V operator*(V a,float s){return{a.x*s,a.y*s,a.z*s};} static V operator*(V a,V b){return{a.x*b.x,a.y*b.y,a.z*b.z};}
static float dot(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;} static V norm(V a){return a*(1/sqrtf(dot(a,a)));}
static V cross(V a,V b){return{a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x};}
struct Mat{int tex[3];float em[3];float mirror;};          // tex：側、上、下
struct Box{float lo[3],hi[3];int mat;};
int X,Y,Z,NM,NT,NB;vector<uint8_t> A;vector<Mat> M;vector<float> T;vector<Box> B;float cam[8],fogc[3],fogd;int TS=1;bool LOGO=false;   // 字標模式：天光＋發光面直接打中才算，並輸出透明度
struct Rng{uint64_t s;float f(){s^=s<<13;s^=s>>7;s^=s<<17;return (s>>40)*(1.f/16777216.f);}};
struct Hit{float t;V n;int mat;float u,v;};
static int at(int x,int y,int z){return x<0||y<0||z<0||x>=X||y>=Y||z>=Z?0:A[(y*Z+z)*X+x];}
static bool trace(V o,V d,float tmax,Hit&h){
  h.t=tmax;bool ok=false;float O[3]={o.x,o.y,o.z},D[3]={d.x,d.y,d.z};
  for(auto&b:B){float a=1e-4f,c=h.t;int ax=-1;bool in=false;for(int i=0;i<3;i++){float iv=1/D[i],t0=(b.lo[i]-O[i])*iv,t1=(b.hi[i]-O[i])*iv;if(t0>t1)swap(t0,t1);if(t0>a){a=t0;ax=i;}if(t1<c)c=t1;if(a>c){in=true;break;}}
    if(!in&&ax>=0){h.t=a;V n{0,0,0};(&n.x)[ax]=D[ax]>0?-1:1;h.n=n;h.mat=b.mat;float p[3];for(int i=0;i<3;i++)p[i]=(O[i]+D[i]*a-b.lo[i])/(b.hi[i]-b.lo[i]);h.u=ax==0?p[2]:p[0];h.v=ax==1?p[2]:1-p[1];ok=true;}}
  int c[3],s[3];float tm[3],td[3];for(int i=0;i<3;i++){c[i]=(int)floorf(O[i]);s[i]=D[i]>0?1:-1;td[i]=fabsf(1/D[i]);tm[i]=(D[i]>0?c[i]+1-O[i]:O[i]-c[i])*td[i];}
  float t=0;int ax=0;for(int k=0;k<400;k++){ax=tm[0]<tm[1]?(tm[0]<tm[2]?0:2):(tm[1]<tm[2]?1:2);t=tm[ax];if(t>=h.t)return ok;c[ax]+=s[ax];tm[ax]+=td[ax];int m=at(c[0],c[1],c[2]);
    if(m){h.t=t;V n{0,0,0};(&n.x)[ax]=-s[ax];h.n=n;h.mat=m;float p[3];for(int i=0;i<3;i++){p[i]=(O[i]+D[i]*t)/TS;p[i]-=floorf(p[i]);}h.u=ax==0?p[2]:p[0];h.v=ax==1?p[2]:1-p[1];return true;}
    if((c[0]<0&&s[0]<0)||(c[1]<0&&s[1]<0)||(c[2]<0&&s[2]<0)||(c[0]>=X&&s[0]>0)||(c[1]>=Y&&s[1]>0)||(c[2]>=Z&&s[2]>0))return ok;}
  return ok;}
static V texel(const Hit&h){int k=M[h.mat].tex[h.n.y>.5f?1:h.n.y<-.5f?2:0];int i=min(15,max(0,(int)(h.u*16))),j=min(15,max(0,(int)(h.v*16)));float*p=&T[(k*256+j*16+i)*3];return{p[0],p[1],p[2]};}
struct Lt{V c;V e;};vector<vector<Lt>> LY;int SH;
static V radiance(V o,V d,Rng&r,float&depth){V L{0,0,0},w{1,1,1};bool spec=true;
  for(int b=0;b<7;b++){Hit h;if(!trace(o,d,1e4f,h)){if(LOGO&&b){float k=max(0.f,dot(d,norm({-.45f,.75f,.5f})));L=L+w*(V{.075f,.08f,.10f}+V{1,.9f,.7f}*(3.4f*powf(k,14)))*(d.z>-.2f?1.f:.25f);}break;}if(!b)depth=h.t;V p=o+d*h.t;const Mat&m=M[h.mat];V tx=texel(h);
    if(m.em[0]+m.em[1]+m.em[2]>0){if(spec||LOGO)L=L+w*tx*V{m.em[0],m.em[1],m.em[2]}*(b?1.f:LOGO?.16f:.28f);break;}
    p=p+h.n*1e-3f;if(m.mirror>0){float c=fabsf(dot(h.n,d)),F=m.mirror+(1-m.mirror)*powf(1-c,5);if(r.f()<F){d=d-h.n*(2*dot(h.n,d));V j{r.f()-.5f,r.f()-.5f,r.f()-.5f};d=norm(d+j*.03f);o=p;spec=true;continue;}}
    w=w*tx;int s=(int)(p.y/SH);                                     // 直接光：這一層和上下層的燈
    for(int k=-1;k<=1&&!LOGO;k++){int q=s+k;if(q<0||q>=(int)LY.size()||LY[q].empty())continue;auto&l=LY[q][min((int)LY[q].size()-1,(int)(r.f()*LY[q].size()))];V a=l.c+V{r.f(),-.002f,r.f()}-p;float D2=dot(a,a),D=sqrtf(D2);a=a*(1/D);float c1=dot(h.n,a),c2=a.y;if(c1<=0||c2<=0)continue;Hit g;if(trace(p,a,D-.01f,g))continue;L=L+w*l.e*(c1*c2/(3.14159f*max(D2,.15f))*LY[q].size());}
    spec=false;float u1=r.f(),u2=6.28318f*r.f(),q=sqrtf(u1);V t=fabsf(h.n.x)>.5f?V{0,1,0}:V{1,0,0};V bt=cross(h.n,t);d=norm(t*(q*cosf(u2))+bt*(q*sinf(u2))+h.n*sqrtf(1-u1));o=p;
    if(b>2){float P=min(.95f,max(w.x,max(w.y,w.z)));if(r.f()>P)break;w=w*(1/P);}}
  return L;}
int main(int c,char**v){FILE*f=fopen(v[1],"rb");int H[8];auto rd=[&](void*p,size_t n){if(fread(p,1,n,f)!=n)exit(2);};rd(H,32);X=H[0];Y=H[1];Z=H[2];NM=H[3];NT=H[4];NB=H[5];SH=H[6];if(H[7]){TS=H[7];LOGO=true;}A.resize(X*Y*Z);M.resize(NM);T.resize(NT*768);B.resize(NB);
  rd(A.data(),A.size());rd(M.data(),NM*sizeof(Mat));rd(T.data(),T.size()*4);if(NB)rd(B.data(),NB*sizeof(Box));rd(cam,32);rd(fogc,12);rd(&fogd,4);fclose(f);LY.resize(Y/SH+1);
  for(int y=0;y<Y;y++)for(int z=0;z<Z;z++)for(int x=0;x<X;x++){int m=at(x,y,z);if(m&&M[m].em[0]+M[m].em[1]+M[m].em[2]>0&&!at(x,y-1,z))LY[(y)/SH].push_back({{(float)x,(float)y,(float)z},{M[m].em[0],M[m].em[1],M[m].em[2]}});}
  int W=atoi(v[3]),HH=atoi(v[4]),spp=atoi(v[5]);vector<float> out(W*HH*4);V e{cam[0],cam[1],cam[2]},l{cam[3],cam[4],cam[5]},fw=norm(l-e),rt=norm(cross(fw,{0,1,0})),up=cross(rt,fw);float th=tanf(cam[6]*.00872665f);
  #pragma omp parallel for schedule(dynamic,4)
  for(int j=0;j<HH;j++)for(int i=0;i<W;i++){Rng r{(uint64_t)(j*W+i+1)*0x9E3779B97F4A7C15ull|1};for(int k=0;k<8;k++)r.f();V s{0,0,0};float ds=0;
    for(int k=0;k<spp;k++){float x=((2*(i+r.f())/W-1)*W/HH-cam[7])*th,y=(1-2*(j+r.f())/HH)*th;float dp=LOGO?0:300;V q=radiance(e,norm(fw+rt*x+up*y),r,dp);float g=dot(q,{.3f,.6f,.1f});if(g>5)q=q*(5/g);float a=(LOGO?1.f:expf(-dp*fogd));s=s+q*a+V{fogc[0],fogc[1],fogc[2]}*(1-a);ds+=LOGO?(dp>0):dp;}
    float*o=&out[(j*W+i)*4];o[0]=s.x/spp;o[1]=s.y/spp;o[2]=s.z/spp;o[3]=ds/spp;}
  f=fopen(v[2],"wb");fwrite(out.data(),4,out.size(),f);fclose(f);}
