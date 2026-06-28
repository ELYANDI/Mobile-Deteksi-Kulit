package com.example.dejeku.utils

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/**
 * Menyalin file dari folder assets ke internal storage
 */
fun assetFilePath(context: Context, assetName: String): String {

    val file = File(context.filesDir, assetName)

    if (file.exists() && file.length() > 0) {
        return file.absolutePath
    }

    context.assets.open(assetName).use { inputStream ->
        FileOutputStream(file).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
    }

    return file.absolutePath
}

/**
 * Mengubah Uri menjadi Bitmap
 */
fun uriToBitmap(
    context: Context,
    uri: Uri
): Bitmap {

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

        val source = ImageDecoder.createSource(
            context.contentResolver,
            uri
        )

        ImageDecoder.decodeBitmap(source)

    } else {

        @Suppress("DEPRECATION")
        MediaStore.Images.Media.getBitmap(
            context.contentResolver,
            uri
        )
    }
}