package app.ufe3revived

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.MotionEvent
import android.view.View
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class VirtualControllerView(context:Context,private val model:TouchLayoutModel,private val onPad:(Int,Float,Float)->Unit):View(context){private val paint=Paint(3);private val active=mutableMapOf<Int,String>();var editing=false;var opacity=75;var scale=100;var buzz=true;private val vibrator=context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
 override fun onDraw(c:Canvas){super.onDraw(c);val dm=resources.displayMetrics;val sx=dm.xdpi/25.4f;val sy=dm.ydpi/25.4f;model.points.forEach{p->val x=p.xMm*sx;val y=height-p.yMm*sy;paint.color=Color.argb(opacity*255/100,56,189,248);paint.style=Paint.Style.FILL;val r=22f*scale/100;c.drawCircle(x,y,r,paint);paint.color=Color.WHITE;paint.textAlign=Paint.Align.CENTER;paint.textSize=13f;c.drawText(p.name,x,y+5,paint)}}
 override fun onTouchEvent(e:MotionEvent):Boolean{when(e.actionMasked){MotionEvent.ACTION_DOWN,MotionEvent.ACTION_POINTER_DOWN->{val i=e.actionIndex;val id=e.getPointerId(i);val p=nearest(e.getX(i),e.getY(i));if(p!=null){active[id]=p.name;if(buzz)try{if(Build.VERSION.SDK_INT>=26)vibrator.vibrate(VibrationEffect.createOneShot(12,35))else @Suppress("DEPRECATION") vibrator.vibrate(12)}catch(_:Exception){};if(editing){p.xMm=e.getX(i)*25.4f/resources.displayMetrics.xdpi;p.yMm=(height-e.getY(i))*25.4f/resources.displayMetrics.ydpi}else emit()}};MotionEvent.ACTION_MOVE->{if(editing)active.forEach{(id,name)->val i=(0 until e.pointerCount).firstOrNull{e.getPointerId(it)==id}?:return@forEach;model.points.firstOrNull{it.name==name}?.apply{xMm=e.getX(i)*25.4f/resources.displayMetrics.xdpi;yMm=(height-e.getY(i))*25.4f/resources.displayMetrics.ydpi}};invalidate()};MotionEvent.ACTION_UP,MotionEvent.ACTION_POINTER_UP->{active.remove(e.getPointerId(e.actionIndex));emit()};MotionEvent.ACTION_CANCEL->{active.clear();emit()}};return true}
 private fun nearest(x:Float,y:Float)=model.points.minByOrNull{p->val dx=p.xMm*resources.displayMetrics.xdpi/25.4f-x;val dy=height-p.yMm*resources.displayMetrics.ydpi/25.4f-y;dx*dx+dy*dy}?.takeIf{p->val dx=p.xMm*resources.displayMetrics.xdpi/25.4f-x;val dy=height-p.yMm*resources.displayMetrics.ydpi/25.4f-y;dx*dx+dy*dy<3600}
 fun cancelTouches(){active.clear();emit()}
 private fun emit(){var mask=0;active.values.forEach{mask=mask or when(it){"UP"->1;"DOWN"->2;"LEFT"->4;"RIGHT"->8;"△"->16;"○"->32;"×"->64;"□"->128;"L1"->256;"L2"->512;"R1"->1024;"R2"->2048;"START"->4096;"SELECT"->8192;else->0}};onPad(mask,0f,0f);invalidate()}}
