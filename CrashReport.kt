package app.ufe3revived

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import java.io.File

object CrashReport {
    fun install(context: Context) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            AppLog.error("Uncaught exception on ${thread.name}", error)
            try { File(context.filesDir,"ufe3-crash.txt").writeText(error.stackTraceToString()) } catch (_: Exception) {}
            previous?.uncaughtException(thread,error)
        }
        collectExitReasons(context)
    }
    fun collectExitReasons(context: Context) {
        val out=File(context.filesDir,"ufe3-exit.txt")
        if(Build.VERSION.SDK_INT<30){out.writeText("Historical exit reasons membutuhkan Android 11+.\n");return}
        try {
            val am=context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val text=am.getHistoricalProcessExitReasons(null,0,10).joinToString("\n\n") { r ->
                val trace=try { r.traceInputStream?.bufferedReader()?.use { it.readText() } ?: "" } catch (_:Exception){""}
                val gpu=Regex("(?i)libvulkan|mali|adreno|powervr|xclipse|libgsl").findAll(trace).map{it.value}.distinct().joinToString()
                "reason=${r.reason} description=${r.description} timestamp=${r.timestamp} status=${r.status} gpu=$gpu"
            }
            out.writeText(text.ifBlank { "Tidak ada historical process exit reason." })
        } catch(e:Exception){out.writeText("Gagal membaca exit reason: ${e.message}")}
    }
    fun last(context:Context):String = listOf("ufe3-crash.txt","ufe3-exit.txt").map{File(context.filesDir,it)}.filter{it.exists()}.joinToString("\n") { it.name+"\n"+it.readText() }
}
