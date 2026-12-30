package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.Charset
import java.util.UUID
import kotlin.math.max

object DocumentImportHelper {

    fun createCameraCaptureFile(context: Context): Pair<File, Uri> {
        val dir = File(context.cacheDir, "covers").apply { mkdirs() }
        val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return file to uri
    }

    suspend fun copyCoverUriToInternal(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "covers").apply { mkdirs() }
            val dest = File(dir, "cover_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(dest).toString()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val longest = max(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (longest > maxDim) (longest / maxDim).coerceAtLeast(1) else 1
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun readAttachedDocument(context: Context, uri: Uri): Pair<String, String> = withContext(Dispatchers.IO) {
        val fileName = queryDisplayName(context, uri) ?: "document.txt"
        val extracted = try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
            val lower = fileName.lowercase()
            if (lower.endsWith(".fb2")) {
                parseFb2Preview(bytes)
            } else if (lower.endsWith(".txt")) {
                bytes.toString(Charsets.UTF_8)
                    .take(11500)
                    .trim()
            } else {
                "Файл «$fileName» прикреплён к книге на вашей полке."
            }
        } catch (_: Exception) {
            "Файл «$fileName» прикреплён."
        }
        fileName to extracted
    }

    private fun parseFb2Preview(bytes: ByteArray): String {
        val head = bytes.take(256).toByteArray().toString(Charsets.ISO_8859_1)
        val charset = if (head.contains("windows-1251", ignoreCase = true)) {
            Charset.forName("windows-1251")
        } else {
            Charsets.UTF_8
        }
        val xml = bytes.toString(charset)
        val bodyStart = xml.indexOf("<body").takeIf { it >= 0 } ?: 0
        val slice = xml.substring(bodyStart).take(40000)
        return slice
            .replace(Regex("</p\\s*>"), "\n\n")
            .replace(Regex("</title\\s*>"), "\n\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&nbsp;", " ")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
            .take(11500)
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        } catch (_: Exception) {
            null
        }
    }
}
