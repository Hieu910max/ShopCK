package com.example.ck_fashionshopadmin.client.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

object CloudinaryUtils {

    private val cloudinary = Cloudinary()

    init {
        cloudinary.config.apply {
            cloudName = "dvit20i8s"
            secure = true
        }
    }

    private const val UPLOAD_PRESET = "android_upload"

    suspend fun uploadImages(
        context: Context,
        uris: List<Uri>
    ): List<String> = withContext(Dispatchers.IO) {

        val result = mutableListOf<String>()

        for (uri in uris) {

            val file = File.createTempFile(
                "img_${UUID.randomUUID()}",
                ".jpg",
                context.cacheDir
            )

            try {
                context.contentResolver.openInputStream(uri)?.use {
                    file.outputStream().use { out ->
                        it.copyTo(out)
                    }
                } ?: throw Exception("Cannot read image")

                // 🔥 QUAN TRỌNG: Thêm "unsigned" to true để thực hiện Unsigned Upload với Preset
                val upload = cloudinary.uploader().upload(
                    file,
                    ObjectUtils.asMap(
                        "upload_preset", UPLOAD_PRESET,
                        "unsigned", true 
                    )
                )

                val url = upload["secure_url"]?.toString()

                if (!url.isNullOrEmpty()) {
                    result.add(url)
                    Log.d("Cloudinary", "OK: $url")
                } else {
                    throw Exception("No URL returned")
                }

            } catch (e: Exception) {
                Log.e("Cloudinary", "ERROR: ${e.message}")
                throw e
            } finally {
                file.delete()
            }
        }

        result
    }
}
