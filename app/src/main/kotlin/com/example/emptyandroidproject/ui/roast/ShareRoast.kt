package com.example.emptyandroidproject.ui.roast

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Saves [bitmap] to the cache folder and opens the share sheet through [FileProvider]. */
suspend fun shareRoastImage(context: Context, bitmap: Bitmap) {
  val uri = withContext(Dispatchers.IO) {
    val dir = File(context.cacheDir, "roast").apply { mkdirs() }
    val file = File(dir, "roast.png")
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
  }
  val send = Intent(Intent.ACTION_SEND).apply {
    type = "image/png"
    putExtra(Intent.EXTRA_STREAM, uri)
    clipData = ClipData.newRawUri("Roast", uri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  context.startActivity(Intent.createChooser(send, "Share your roast").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
