package com.example.aplicationcourse.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.net.toUri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Менеджер для работы с файлами изображений профиля
 * Сохраняет изображения во внутреннее хранилище приложения
 */
class ImageFileManager @Inject constructor(private val context: Context) {

    companion object {
        private const val TAG = "ImageFileManager"
        private const val PROFILE_IMAGES_DIR = "profile_images"
        private const val MAX_IMAGE_SIZE = 1024 // Максимальный размер стороны изображения в пикселях
        private const val COMPRESSION_QUALITY = 80 // Качество сжатия JPEG (0-100)
    }

    /**
     * Сохраняет изображение из URI во внутреннее хранилище
     * @param sourceUri URI исходного изображения
     * @return URI сохраненного файла или null при ошибке
     */
    suspend fun saveProfileImage(sourceUri: Uri): Uri? {
        return try {
            // 1. Получаем и декодируем изображение с оптимизацией
            val optimizedBitmap = decodeAndOptimizeImage(sourceUri)

            // 2. Создаем уникальное имя файла
            val fileName = generateUniqueFileName()

            // 3. Сохраняем во внутреннее хранилище
            val savedFile = saveBitmapToInternalStorage(optimizedBitmap, fileName)

            // 4. Возвращаем URI сохраненного файла
            savedFile?.toUri()
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка сохранения изображения", e)
            null
        }
    }

    /**
     * Удаляет старую фотографию профиля
     * @param oldUriStr URI старого изображения
     */
    suspend fun deleteOldProfileImage(oldUriStr: String?) {
        if (oldUriStr.isNullOrEmpty()) return

        try {
            val oldUri = oldUriStr.toUri()
            val file = File(oldUri.path ?: return)

            if (file.exists()) {
                file.delete()
                Log.d(TAG, "Старое изображение удалено: ${file.absolutePath}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка удаления старого изображения", e)
        }
    }

    /**
     * Получает Bitmap из URI
     * @param uri URI изображения
     * @return Bitmap или null при ошибке
     */
    fun getBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка получения Bitmap из URI", e)
            null
        }
    }

    /**
     * Проверяет, существует ли файл по URI
     */
    fun isImageFileExists(uriString: String?): Boolean {
        if (uriString.isNullOrEmpty()) return false

        return try {
            val uri = uriString.toUri()
            val file = File(uri.path ?: return false)
            file.exists()
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Очищает все изображения профиля
     */
    fun clearAllProfileImages() {
        try {
            val dir = File(context.filesDir, PROFILE_IMAGES_DIR)
            if (dir.exists()) {
                dir.deleteRecursively()
                Log.d(TAG, "Все изображения профиля удалены")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка очистки изображений профиля", e)
        }
    }

    /**
     * Декодирует и оптимизирует изображение
     */
    private suspend fun decodeAndOptimizeImage(uri: Uri): Bitmap {
        return withContext(Dispatchers.IO) {
            // 1. Получаем размеры изображения без загрузки в память
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }

            // 2. Рассчитываем коэффициент масштабирования
            val scale = calculateInSampleSize(options, MAX_IMAGE_SIZE, MAX_IMAGE_SIZE)

            // 3. Загружаем изображение с учетом масштабирования
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = scale
                inPreferredConfig = Bitmap.Config.RGB_565 // Используем меньше памяти
            }

            // 4. Загружаем и поворачиваем изображение
            var bitmap = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, decodeOptions)
            } ?: throw IllegalStateException("Не удалось декодировать изображение")

            // 5. Поворачиваем изображение согласно EXIF данным
            bitmap = rotateImageIfRequired(bitmap, uri)

            // 6. Дополнительно масштабируем если нужно
            bitmap = scaleBitmapToMaxSize(bitmap, MAX_IMAGE_SIZE)

            bitmap
        }
    }

    /**
     * Рассчитывает коэффициент выборки для декодирования
     */
    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            while (halfHeight / inSampleSize >= reqHeight &&
                halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }

    /**
     * Поворачивает изображение согласно EXIF данным
     */
    private fun rotateImageIfRequired(bitmap: Bitmap, uri: Uri): Bitmap {
        return try {
            val exifInterface = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    ExifInterface(inputStream)
                }
            } else {
                ExifInterface(uri.path ?: return bitmap)
            } ?: return bitmap

            val orientation = exifInterface.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val rotation = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }

            if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            } else {
                bitmap
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка поворота изображения", e)
            bitmap
        }
    }

    /**
     * Масштабирует Bitmap до максимального размера
     */
    private fun scaleBitmapToMaxSize(bitmap: Bitmap, maxSize: Int): Bitmap {
        var width = bitmap.width
        var height = bitmap.height

        if (width <= maxSize && height <= maxSize) {
            return bitmap
        }

        val ratio = if (width > height) {
            maxSize.toFloat() / width
        } else {
            maxSize.toFloat() / height
        }

        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Генерирует уникальное имя файла
     */
    private fun generateUniqueFileName(): String {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val random = (1000..9999).random()
        return "profile_${timeStamp}_$random.jpg"
    }

    /**
     * Сохраняет Bitmap во внутреннее хранилище
     */
    private fun saveBitmapToInternalStorage(bitmap: Bitmap, fileName: String): File? {
        return try {
            // 1. Создаем директорию если не существует
            val dir = File(context.filesDir, PROFILE_IMAGES_DIR)
            if (!dir.exists()) {
                dir.mkdirs()
            }

            // 2. Создаем файл
            val file = File(dir, fileName)

            // 3. Сохраняем сжатое изображение
            FileOutputStream(file).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, outputStream)
            }

            // 4. Освобождаем память
            bitmap.recycle()

            Log.d(TAG, "Изображение сохранено: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка сохранения Bitmap", e)
            null
        }
    }
}