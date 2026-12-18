package app.ufe3revived

import android.content.Context
import android.util.DisplayMetrics
import org.json.JSONObject

data class TouchPoint(val name:String,var xMm:Float,var yMm:Float)
class TouchLayoutModel(context:Context){val points=mutableListOf<TouchPoint>();private val store=SettingsStore(context);fun load(preset:String,dm:DisplayMetrics){points.clear();val w=dm.widthPixels*25.4f/dm.xdpi;val h=dm.heightPixels*25.4f/dm.ydpi;val right=w-22f;val bottom=h-24f;points.addAll(listOf(TouchPoint("UP",22f,bottom-32),TouchPoint("DOWN",22f,bottom+2),TouchPoint("LEFT",5f,bottom-15),TouchPoint("RIGHT",39f,bottom-15),TouchPoint("△",right-18,bottom-32),TouchPoint("○",right,bottom-15),TouchPoint("×",right-18,bottom+2),TouchPoint("□",right-36,bottom-15),TouchPoint("L1",12f,18f),TouchPoint("L2",32f,18f),TouchPoint("R1",w-32,18f),TouchPoint("R2",w-12,18f),TouchPoint("SELECT",w/2-18,bottom),TouchPoint("START",w/2+18,bottom)));val json=JSONObject(store.touchLayout());points.forEach{p->json.optJSONObject(p.name)?.let{o->p.xMm=o.optDouble("x",p.xMm.toDouble()).toFloat();p.yMm=o.optDouble("y",p.yMm.toDouble()).toFloat()}}};fun save(){val o=JSONObject();points.forEach{o.put(it.name,JSONObject().put("x",it.xMm.toDouble()).put("y",it.yMm.toDouble()))};store.saveTouchLayout(o.toString())}}
