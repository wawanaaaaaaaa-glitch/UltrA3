package app.ufe3revived

import android.view.Surface

object NativeBridge {
    init { System.loadLibrary("ufe3_host") }
    external fun nativeCreate():Long
    external fun nativeAttach(handle:Long,surface:Surface?)
    external fun nativeSetPad(handle:Long,mask:Int,x:Float,y:Float)
    external fun nativeSetInfo(handle:Long,iso:String,adpf:Boolean,allowNoIso:Boolean)
    external fun nativeStats(handle:Long):String
    external fun nativeDestroy(handle:Long)
    external fun nativeQuarantineCount():Int
}
