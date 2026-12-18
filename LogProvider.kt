package app.ufe3revived

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File

class LogProvider:ContentProvider(){override fun onCreate()=true;override fun getType(uri:Uri)="text/plain";override fun query(uri:Uri,projection:Array<out String>?,selection:String?,selectionArgs:Array<out String>?,sortOrder:String?):Cursor?=null;override fun insert(uri:Uri,values:ContentValues?):Uri?=null;override fun delete(uri:Uri,selection:String?,selectionArgs:Array<out String>?)=0;override fun update(uri:Uri,values:ContentValues?,selection:String?,selectionArgs:Array<out String>?)=0
 override fun openFile(uri:Uri,mode:String):ParcelFileDescriptor{require(mode=="r");val name=uri.lastPathSegment?:error("Nama file kosong");require(name=="ufe3-log-bundle.txt"&& !name.contains("..") && !name.contains('/')){"Path tidak diizinkan"};val f=File(context!!.cacheDir,name).canonicalFile;require(f.parentFile==context!!.cacheDir.canonicalFile&&f.exists());return ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY)}}
