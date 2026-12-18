package app.ufe3revived

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class PadMotion(context:Context):SensorEventListener{private val manager=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager;private val accel=manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);private val gyro=manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);@Volatile var x=0f;private set;@Volatile var y=0f;private set;fun start(enabled:Boolean){if(enabled){accel?.let{manager.registerListener(this,it,SensorManager.SENSOR_DELAY_GAME)};gyro?.let{manager.registerListener(this,it,SensorManager.SENSOR_DELAY_GAME)}}};fun stop(){manager.unregisterListener(this)};override fun onSensorChanged(e:SensorEvent){if(e.sensor.type==Sensor.TYPE_ACCELEROMETER){x=(-e.values[0]/9.81f).coerceIn(-1f,1f);y=(e.values[1]/9.81f).coerceIn(-1f,1f)}};override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int){}}
