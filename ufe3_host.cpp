#include <jni.h>
#include <android/native_window_jni.h>
#include <android/native_window.h>
#include <android/log.h>
#include <android/bitmap.h>
#include <algorithm>
#include <atomic>
#include <chrono>
#include <cmath>
#include <cstring>
#include <mutex>
#include <thread>
#include <string>
#include <vector>
#include <cstdio>
#include <cstdlib>
#include "core_backend.h"
#include "adpf_helper.h"
#include "pipeline_guard.h"
#include "ufe3_ini.h"
#define TAG "UFE3Native"
namespace {
struct Host {std::mutex mutex;ANativeWindow* window=nullptr;std::atomic<bool> running{true};std::thread thread;ufe3::PadState pad;ufe3::HostStats stats;ufe3::HostMetrics metrics;ufe3::AdpfHelper adpf;ufe3::PipelineGuard* guard=nullptr;std::string iso="TANPA ISO";bool allow=false;Host(){stats.iso=iso;}~Host(){running=false;if(thread.joinable())thread.join();std::lock_guard<std::mutex> l(mutex);if(window)ANativeWindow_release(window);adpf.shutdown();delete guard;}
void attach(ANativeWindow*w){std::lock_guard<std::mutex> l(mutex);if(window)ANativeWindow_release(window);window=w;if(window)ANativeWindow_acquire(window);}
static const unsigned char font[36][5];static int glyph(char c){if(c>='A'&&c<='Z')return c-'A';if(c>='0'&&c<='9')return 26+c-'0';return 36;}
void pixel(uint32_t* p,int w,int h,int x,int y,uint32_t color){if(x>=0&&x<w&&y>=0&&y<h)p[y*w+x]=color;}
void rect(uint32_t*p,int w,int h,int x,int y,int rw,int rh,uint32_t c){for(int yy=std::max(0,y);yy<std::min(h,y+rh);yy++)for(int xx=std::max(0,x);xx<std::min(w,x+rw);xx++)p[yy*w+xx]=c;}
void text(uint32_t*p,int w,int h,int x,int y,const std::string&s,uint32_t c,int scale=2){int ox=x;for(char ch:s){if(ch=='\n'){y+=9*scale;x=ox;continue;}int g=glyph(ch);if(g<36)for(int col=0;col<5;col++)for(int row=0;row<7;row++)if(font[g][col]&(1<<row))rect(p,w,h,x+col*scale,y+row*scale,scale,scale,c);x+=6*scale;if(x>w-8)break;}}
void draw(){ANativeWindow*w=nullptr;{std::lock_guard<std::mutex> l(mutex);w=window;if(w)ANativeWindow_acquire(w);}if(!w)return;ANativeWindow_setBuffersGeometry(w,0,0,WINDOW_FORMAT_RGBA_8888);ANativeWindow_Buffer b{};if(ANativeWindow_lock(w,&b,nullptr)==0){auto*p=static_cast<uint32_t*>(b.bits);for(int y=0;y<b.height;y++)for(int x=0;x<b.width;x++)p[y*b.stride+x]=0xff070d1f;int width=b.width,height=b.height;rect(p,b.stride,height,18,18,width-36,height-36,0xff0e1934);text(p,b.stride,height,38,36,"UFE3 REVIVED HOST",0xff38bdf8,3);text(p,b.stride,height,38,92,(iso+" / DIAGNOSTIC MODE"),0xffeef4ff,2);char line[180];snprintf(line,sizeof(line),"SURFACE %dx%d  SAFE %d/%d",metrics.width,metrics.height,metrics.safeLeft,metrics.safeRight);text(p,b.stride,height,38,132,line,0xff93a6cc,2);snprintf(line,sizeof(line),"FPS %.1f  FRAME %.2f MS",stats.fps,stats.frameMs);text(p,b.stride,height,38,164,line,0xffeef4ff,2);snprintf(line,sizeof(line),"ADPF %s  PIPELINE DENYLIST %d",stats.adpf?"ACTIVE":"INACTIVE",stats.pipelineCount);text(p,b.stride,height,38,196,line,0xff93a6cc,2);text(p,b.stride,height,38,244,"INPUT VISUALIZER",0xff38bdf8,2);const char* labels[]={"UP","DOWN","LEFT","RIGHT","TRIANGLE","CIRCLE","CROSS","SQUARE","L1 L2","R1 R2","START SELECT"};int bits[]={1,2,4,8,16,32,64,128,256|512,1024|2048,4096|8192};for(int i=0;i<11;i++){bool on=(pad.buttons&bits[i])!=0;rect(p,b.stride,height,40+(i%4)*170,280+(i/4)*58,145,42,on?0xff075985:0xff17294d);text(p,b.stride,height,50+(i%4)*170,292+(i/4)*58,labels[i],0xffeef4ff,1);}snprintf(line,sizeof(line),"ANALOG X %.2f  Y %.2f",pad.lx,pad.ly);text(p,b.stride,height,40,height-54,line,0xff38bdf8,2);ANativeWindow_unlockAndPost(w);}ANativeWindow_release(w);}
void loop(){using clock=std::chrono::steady_clock;auto last=clock::now();int frames=0;while(running){auto start=clock::now();draw();auto end=clock::now();double ms=std::chrono::duration<double,std::milli>(end-start).count();adpf.frame(static_cast<long long>(ms*1e6));stats.frameMs=static_cast<float>(ms);if(++frames>=30){stats.fps=1000.0f/static_cast<float>(std::max(0.1,ms));frames=0;}std::this_thread::sleep_for(std::chrono::milliseconds(16));}}
};
const unsigned char Host::font[36][5]={
{0x7e,0x11,0x11,0x11,0x7e},{0x7f,0x49,0x49,0x49,0x36},{0x3e,0x41,0x41,0x41,0x22},{0x7f,0x41,0x41,0x22,0x1c},{0x7f,0x49,0x49,0x49,0x41},{0x7f,0x09,0x09,0x09,0x01},{0x3e,0x41,0x49,0x49,0x7a},{0x7f,0x08,0x08,0x08,0x7f},{0x41,0x41,0x7f,0x41,0x41},{0x20,0x40,0x41,0x3f,0x01},{0x7f,0x08,0x14,0x22,0x41},{0x7f,0x40,0x40,0x40,0x40},{0x7f,0x02,0x0c,0x02,0x7f},{0x7f,0x04,0x08,0x10,0x7f},{0x3e,0x41,0x41,0x41,0x3e},{0x7f,0x09,0x09,0x09,0x06},{0x3e,0x41,0x51,0x21,0x5e},{0x7f,0x09,0x19,0x29,0x46},{0x46,0x49,0x49,0x49,0x31},{0x01,0x01,0x7f,0x01,0x01},{0x3f,0x40,0x40,0x40,0x3f},{0x1f,0x20,0x40,0x20,0x1f},{0x7f,0x20,0x18,0x20,0x7f},{0x63,0x14,0x08,0x14,0x63},{0x07,0x08,0x70,0x08,0x07},{0x61,0x51,0x49,0x45,0x43},
{0x3e,0x51,0x49,0x45,0x3e},{0x00,0x42,0x7f,0x40,0x00},{0x62,0x51,0x49,0x49,0x46},{0x22,0x41,0x49,0x49,0x36},{0x18,0x14,0x12,0x7f,0x10},{0x2f,0x49,0x49,0x49,0x31},{0x3e,0x49,0x49,0x49,0x32},{0x01,0x71,0x09,0x05,0x03},{0x36,0x49,0x49,0x49,0x36},{0x26,0x49,0x49,0x49,0x3e}};
}
extern "C" JNIEXPORT jlong JNICALL Java_app_ufe3revived_NativeBridge_nativeCreate(JNIEnv*,jobject){auto*h=new Host();h->guard=new ufe3::PipelineGuard("/data/local/tmp");h->guard->init();h->stats.pipelineCount=h->guard->count();h->thread=std::thread([h]{h->loop();});return reinterpret_cast<jlong>(h);}
extern "C" JNIEXPORT void JNICALL Java_app_ufe3revived_NativeBridge_nativeAttach(JNIEnv*e,jobject,jlong v,jobject surface){auto*h=reinterpret_cast<Host*>(v);if(!h)return;ANativeWindow*w=surface?ANativeWindow_fromSurface(e,surface):nullptr;h->attach(w);if(w)ANativeWindow_release(w);}
extern "C" JNIEXPORT void JNICALL Java_app_ufe3revived_NativeBridge_nativeSetPad(JNIEnv*,jobject,jlong v,jint mask,jfloat x,jfloat y){auto*h=reinterpret_cast<Host*>(v);if(h){std::lock_guard<std::mutex>l(h->mutex);h->pad.buttons=static_cast<uint32_t>(mask);h->pad.lx=x;h->pad.ly=y;}}
extern "C" JNIEXPORT void JNICALL Java_app_ufe3revived_NativeBridge_nativeSetInfo(JNIEnv*e,jobject,jlong v,jstring iso,jboolean adpf,jboolean allow){auto*h=reinterpret_cast<Host*>(v);if(!h)return;const char*s=e->GetStringUTFChars(iso,nullptr);h->iso=s?s:"TANPA ISO";if(s)e->ReleaseStringUTFChars(iso,s);h->allow=allow;h->stats.iso=h->iso;h->stats.adpf=h->adpf.init(adpf);}
extern "C" JNIEXPORT jstring JNICALL Java_app_ufe3revived_NativeBridge_nativeStats(JNIEnv*e,jobject,jlong v){auto*h=reinterpret_cast<Host*>(v);char b[128];if(!h)return e->NewStringUTF("stopped");snprintf(b,sizeof(b),"fps=%.1f frame=%.2fms pipelines=%d",h->stats.fps,h->stats.frameMs,h->stats.pipelineCount);return e->NewStringUTF(b);}
extern "C" JNIEXPORT void JNICALL Java_app_ufe3revived_NativeBridge_nativeDestroy(JNIEnv*,jobject,jlong v){delete reinterpret_cast<Host*>(v);}
extern "C" JNIEXPORT jint JNICALL Java_app_ufe3revived_NativeBridge_nativeQuarantineCount(JNIEnv*,jobject){return 0;}
