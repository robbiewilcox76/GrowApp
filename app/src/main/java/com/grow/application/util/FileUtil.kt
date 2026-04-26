package com.grow.application.util

import android.content.Context
import android.util.Base64
import java.io.File

object FileUtil {
    fun getPhotoCacheDir(context: Context): File {
        val cacheDir = File(context.cacheDir, "photos")
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        return cacheDir
    }

    fun fileToBase64(file: File): String {
        val bytes = file.readBytes()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }
}
