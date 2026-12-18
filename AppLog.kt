package app.ufe3revived

import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppLog {
    private lateinit var file: File
    @Synchronized fun init(context: Context) {
        file = File(context.filesDir, "ufe3.log")
        val old = File(context.filesDir, "ufe3-previous.log")
        if (file.exists()) { if (old.exists()) old.delete(); file.renameTo(old) }
        write("INFO", "START model=${Build.MODEL} manufacturer=${Build.MANUFACTURER} sdk=${Build.VERSION.SDK_INT} abi=${Build.SUPPORTED_ABIS.joinToString()} memory=${Runtime.getRuntime().maxMemory()}")
    }
    @Synchronized fun write(level: String, message: String) {
        if (!::file.isInitialized) return
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
        file.appendText("$stamp $level $message\n")
        Log.println(if(level=="ERROR") Log.ERROR else Log.INFO, "UFE3", message)
    }
    fun error(message: String, t: Throwable? = null) { write("ERROR", message + (t?.stackTraceToString() ?: "")) }
    fun logFile(): File = file
}
