package com.bansi.hisaab.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import java.io.File

fun saveImageToInternalStorage(
    context: Context,
    uri: Uri,
    fileName: String = "image_${System.currentTimeMillis()}.jpg"
): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.filesDir, fileName)
        file.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String? {
    return try {
        val file = File(context.filesDir, "order_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
        }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}