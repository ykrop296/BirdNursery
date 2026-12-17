package com.example.birdnursery.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Хранилище фотографий птиц: сохранение выбранного Uri в файлы приложения
 * и загрузка обратно в ImageBitmap с Lru-кэшем.
 */
object BirdPhotoStore {

    private const val DIR = "bird_photos"
    private const val CACHE_SIZE = 24

    private val cache: LruCache<String, ImageBitmap> =
        object : LruCache<String, ImageBitmap>(CACHE_SIZE) {}

    private val cacheLock = Any()

    private fun photosDir(context: Context): File {
        val dir = File(context.filesDir, DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun saveFromUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val appContext = context.applicationContext
            val target = File(photosDir(appContext), "photo_${System.currentTimeMillis()}.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            synchronized(cacheLock) { cache.evictAll() }
            target.absolutePath
        }.getOrNull()
    }

    suspend fun load(context: Context, photoUri: String): ImageBitmap? = withContext(Dispatchers.IO) {
        if (photoUri.isBlank()) return@withContext null
        synchronized(cacheLock) { cache[photoUri] }?.let { return@withContext it }
        val bitmap = runCatching {
            val appContext = context.applicationContext
            when {
                photoUri.startsWith("content://") ->
                    appContext.contentResolver.openInputStream(Uri.parse(photoUri))
                        ?.use { BitmapFactory.decodeStream(it) }

                photoUri.startsWith("file://") -> {
                    val path = Uri.parse(photoUri).path ?: photoUri.removePrefix("file://")
                    BitmapFactory.decodeFile(path)
                }

                else -> BitmapFactory.decodeFile(photoUri)
            }
        }.getOrNull() ?: return@withContext null
        val image = bitmap.asImageBitmap()
        synchronized(cacheLock) { cache.put(photoUri, image) }
        image
    }
}

@Composable
fun BirdPhotoImage(
    photoUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, photoUri) {
        value = photoUri?.let {
            withContext(Dispatchers.IO) { BirdPhotoStore.load(context.applicationContext, it) }
        }
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("🐦", fontSize = 32.sp)
        }
    }
}
