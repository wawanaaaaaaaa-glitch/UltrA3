package app.ufe3revived

import android.content.Context
import java.io.File

class SettingsStore(private val context: Context) {
    private val file=File(context.filesDir,"ufe3.ini")
    private val defaults=linkedMapOf("UFE3_SCALE" to "1","UFE3_ASPECT" to "16:9","UFE3_RENDER" to "native","UFE3_TOUCH_PRESET" to "fighting","UFE3_TOUCH_OPACITY" to "75","UFE3_TOUCH_SCALE" to "100","UFE3_TOUCH_BUZZ" to "1","UFE3_PERF_HINT" to "1","UFE3_TILT" to "0","UFE3_SND_OFF" to "0","UFE3_ALLOW_NO_ISO_TEST" to "0","UFE3_TEXTURE_CACHE_MB" to "128")
    @Synchronized fun all():Map<String,String>{val m=defaults.toMutableMap();if(file.exists())file.readLines().forEach{val p=it.split('=',limit=2);if(p.size==2&&m.containsKey(p[0]))m[p[0]]=p[1]};return m}
    @Synchronized fun save(values:Map<String,String>){val m=all().toMutableMap();values.forEach{(k,v)->if(m.containsKey(k))m[k]=v};file.writeText(m.entries.joinToString("\n"){ "${it.key}=${it.value}" }+"\n")}
    fun saveTouchLayout(json:String){File(context.filesDir,"touch-layout.json").writeText(json)}
    fun touchLayout():String=File(context.filesDir,"touch-layout.json").takeIf{it.exists()}?.readText()?:"{}"
}
