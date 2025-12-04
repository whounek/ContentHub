package com.example.super_project_hype

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class AvatarHelper(private val context: Context) {

    companion object {
        private const val AVATAR_DIR = "avatars"
        private const val AVATAR_EXTENSION = ".png"
        private const val TAG = "AvatarHelper"
    }

    // Сохраняем аватарку в файл
    fun saveAvatar(userId: Long, bitmap: Bitmap): Boolean {
        return try {
            // Создаем директорию, если ее нет
            val avatarDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), AVATAR_DIR)
            if (!avatarDir.exists()) {
                avatarDir.mkdirs()
            }

            // Создаем файл для аватарки
            val avatarFile = File(avatarDir, "avatar_$userId$AVATAR_EXTENSION")

            Log.d(TAG, "Сохраняем аватар для пользователя $userId по пути: ${avatarFile.absolutePath}")

            // Сохраняем Bitmap в файл
            val outputStream = FileOutputStream(avatarFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, outputStream)
            outputStream.flush()
            outputStream.close()

            Log.d(TAG, "Аватар успешно сохранен, размер файла: ${avatarFile.length()} байт")
            true
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка сохранения аватара", e)
            false
        }
    }

    // Загружаем аватарку из файла
    fun loadAvatar(userId: Long): Bitmap? {
        return try {
            val avatarDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), AVATAR_DIR)
            val avatarFile = File(avatarDir, "avatar_$userId$AVATAR_EXTENSION")

            Log.d(TAG, "Загружаем аватар для пользователя $userId, файл существует: ${avatarFile.exists()}")

            if (avatarFile.exists()) {
                // Загружаем изображение
                val bitmap = BitmapFactory.decodeFile(avatarFile.absolutePath)
                if (bitmap != null) {
                    Log.d(TAG, "Аватар успешно загружен, размер: ${bitmap.width}x${bitmap.height}")
                } else {
                    Log.e(TAG, "Не удалось декодировать bitmap из файла")
                }
                bitmap
            } else {
                Log.d(TAG, "Файл аватара не существует")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка загрузки аватара", e)
            null
        }
    }

    // Проверяем, есть ли аватарка у пользователя
    fun hasAvatar(userId: Long): Boolean {
        val avatarDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), AVATAR_DIR)
        val avatarFile = File(avatarDir, "avatar_$userId$AVATAR_EXTENSION")
        return avatarFile.exists()
    }

    // Удаляем аватарку
    fun deleteAvatar(userId: Long): Boolean {
        val avatarDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), AVATAR_DIR)
        val avatarFile = File(avatarDir, "avatar_$userId$AVATAR_EXTENSION")

        return if (avatarFile.exists()) {
            avatarFile.delete()
        } else {
            false
        }
    }

    // Получаем путь к файлу аватарки
    fun getAvatarPath(userId: Long): String? {
        val avatarDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), AVATAR_DIR)
        val avatarFile = File(avatarDir, "avatar_$userId$AVATAR_EXTENSION")

        return if (avatarFile.exists()) {
            avatarFile.absolutePath
        } else {
            null
        }
    }
}