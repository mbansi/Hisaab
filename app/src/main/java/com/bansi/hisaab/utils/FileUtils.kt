package com.bansi.hisaab.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import java.io.File
import java.text.NumberFormat
import java.util.Locale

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

fun formatAmountInput(input: String): String {
    val clean = input.replace(",", "").filter { it.isDigit() }
    if (clean.isEmpty()) return ""
    val parsed = clean.toLongOrNull() ?: return clean
    return NumberFormat.getNumberInstance(Locale.US).format(parsed)
}

fun formatAmountTextFieldValue(input: TextFieldValue): TextFieldValue {
    val oldText = input.text
    val oldSelection = input.selection
    
    val digitsToLeft = oldText.take(oldSelection.end.coerceIn(0, oldText.length)).count { it.isDigit() }
    val digits = oldText.replace(",", "").filter { it.isDigit() }
    if (digits.isEmpty()) {
        return TextFieldValue(text = "", selection = TextRange(0))
    }
    
    val parsed = digits.toLongOrNull() ?: 0L
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(parsed)
    
    var newCursorIndex = formatted.length
    if (digitsToLeft < digits.length) {
        var digitCount = 0
        for (i in formatted.indices) {
            if (formatted[i].isDigit()) {
                digitCount++
                if (digitCount > digitsToLeft) {
                    newCursorIndex = i
                    break
                }
            }
        }
    } else {
        newCursorIndex = formatted.length
    }
    
    return TextFieldValue(
        text = formatted,
        selection = androidx.compose.ui.text.TextRange(newCursorIndex.coerceIn(0, formatted.length))
    )
}