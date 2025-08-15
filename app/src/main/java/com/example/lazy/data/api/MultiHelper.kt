package com.example.lazy.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

private fun prepareFilePart(partName: String, uri: Uri, context: Context): MultipartBody.Part {
    val contentResolver = context.contentResolver
    val fileName = getFileName(context, uri) ?: "image_${System.currentTimeMillis()}"
    val requestFile = contentResolver.openInputStream(uri)?.use { inputStream ->
        inputStream.readBytes().toRequestBody(contentResolver.getType(uri)?.toMediaTypeOrNull())
    } ?: throw IOException("No se pudo leer el archivo")

    return MultipartBody.Part.createFormData(partName, fileName, requestFile)
}

private fun getFileName(context: Context, uri: Uri): String? {
    return when (uri.scheme) {
        "content" -> context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
            } else null
        }
        "file" -> File(uri.path).name
        else -> null
    }
}
