#pragma once
#include <android/native_window.h>
#include <cstdint>
#include <string>
namespace ufe3 {struct PadState{uint32_t buttons=0;float lx=0,ly=0;};struct HostMetrics{int width=0,height=0,safeLeft=0,safeRight=0;};struct HostStats{float fps=0,frameMs=0;int pipelineCount=0;bool adpf=false;std::string iso="TANPA ISO";};class GameCoreBackend{public:virtual ~GameCoreBackend()=default;virtual bool boot()=0;virtual void attachWindow(ANativeWindow*)=0;virtual void detachWindow()=0;virtual void setMetrics(const HostMetrics&)=0;virtual void stepFrame(const PadState&)=0;virtual void shutdown()=0;virtual HostStats getStats()const=0;};
// Integration seam for a legally obtained static EE MIPS-to-C recompilation: translate EE syscalls,
// map VU1 work to Vulkan/wgpu, and implement IOP/audio devices. An external emulator core can
// implement this interface instead. This diagnostic backend intentionally does not execute PS2 code.
}
