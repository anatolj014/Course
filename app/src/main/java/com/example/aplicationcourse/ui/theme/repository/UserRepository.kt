package com.example.aplicationcourse.ui.theme.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.aplicationcourse.ui.theme.models.User
import com.example.aplicationcourse.ui.theme.room.dao.UserDao
import com.example.aplicationcourse.utils.ImageFileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Репозиторий для работы с данными пользователей
 * Отвечает за взаимодействие с локальной базой данных (Room)
 * и управление фотографиями профиля через ImageFileManager
 */
class UserRepository(
    private val userDao: UserDao,      // DAO для работы с базой данных Room
    private val context: Context       // Контекст приложения для работы с файловой системой
) {

    // Менеджер для работы с файлами изображений профиля
    private val imageFileManager = ImageFileManager(context)

    companion object {
        private const val TAG = "UserRepository"
    }

    // ==================== РАБОТА С ПРОФИЛЕМ ПОЛЬЗОВАТЕЛЯ ====================

    /**
     * Получает текущего авторизованного пользователя
     * @return объект User если пользователь авторизован, иначе null
     */
    suspend fun getCurrentUser(): User? {
        return withContext(Dispatchers.IO) {
            try {
                userDao.getLoggedInUser()
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка получения текущего пользователя", e)
                null
            }
        }
    }

    /**
     * Получить текущего пользователя с профиля
     * Включает счетчик купленных курсов
     */
    suspend fun getCurrentUserProfile(): User? {
        return userDao.getLoggedInUser()
    }

    /**
     * Обрабатывает покупку курса для текущего пользователя
     * Увеличивает счетчик купленных курсов в базе данных
     *
     * @return true если покупка успешно обработана, false если ошибка
     */
    suspend fun handleCoursePurchase(): Boolean {
        return try {
            // Получаем текущего залогиненного пользователя
            val currentUser = userDao.getLoggedInUser()

            if (currentUser != null) {
                // Увеличиваем счетчик купленных курсов в базе
                userDao.incrementPurchasedCourses(currentUser.id)
                Log.d("UserRepository", "✅ Счетчик купленных курсов успешно обновлен для пользователя ${currentUser.id}")
                true
            } else {
                Log.w("UserRepository", "❌ Не найден текущий пользователь для обновления счетчика")
                false
            }
        } catch (e: Exception) {
            Log.e("UserRepository", "❌ Ошибка обновления счетчика купленных курсов: ${e.message}", e)
            false
        }
    }

    // ==================== ОБНОВЛЕНИЕ ДАННЫХ ПОЛЬЗОВАТЕЛЯ ====================

    /**
     * Обновление имени пользователя
     * @param user объект пользователя для обновления
     * @param username новое имя пользователя
     * @return true если обновление успешно, false при ошибке
     */
    suspend fun updateUsername(user: User, username: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val updatedUser = user.copy(fullname = username)
                userDao.updateUser(updatedUser)
                true
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка обновления имени пользователя", e)
                false
            }
        }
    }

    /**
     * Обновление номера телефона пользователя
     * @param user объект пользователя для обновления
     * @param phone новый номер телефона
     * @return true если обновление успешно, false при ошибке
     */
    suspend fun updatePhone(user: User, phone: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val updatedUser = user.copy(phone = phone)
                userDao.updateUser(updatedUser)
                true
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка обновления телефона пользователя", e)
                false
            }
        }
    }

    /**
     * Обновление информации о себе пользователя
     * @param user объект пользователя для обновления
     * @param aboutMe новая информация о себе
     * @return true если обновление успешно, false при ошибке
     */
    suspend fun updateAboutMe(user: User, aboutMe: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val updatedUser = user.copy(aboutMe = aboutMe)
                userDao.updateUser(updatedUser)
                true
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка обновления информации о себе", e)
                false
            }
        }
    }

    // ==================== РАБОТА С ФОТОГРАФИЕЙ ПРОФИЛЯ ====================

    /**
     * Обновляет фотографию профиля пользователя
     * Сохраняет изображение в файловую систему и обновляет URI в БД
     * @param user объект пользователя
     * @param imageUri URI выбранного изображения (например, из галереи)
     * @return true если успешно, false при ошибке
     */
    suspend fun updateProfileImage(user: User, imageUri: Uri): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "🔄 Начало обновления фотографии профиля")

                // 1. Удаляем старое изображение если оно есть
                user.profileImageUri?.let { oldUri ->
                    imageFileManager.deleteOldProfileImage(oldUri)
                }

                // 2. Сохраняем новое изображение в файловую систему
                val savedUri = imageFileManager.saveProfileImage(imageUri)
                if (savedUri == null) {
                    Log.e(TAG, "❌ Не удалось сохранить изображение")
                    return@withContext false
                }

                // 3. Обновляем пользователя в базе данных с новым URI
                val updatedUser = user.copy(profileImageUri = savedUri.toString())
                userDao.updateUser(updatedUser)

                Log.d(TAG, "✅ Фотография профиля успешно обновлена: ${savedUri}")
                true
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка обновления фотографии профиля", e)
                false
            }
        }
    }

    /**
     * Удаляет фотографию профиля пользователя
     * Удаляет файл изображения и очищает URI в БД
     * @param user объект пользователя
     * @return true если успешно, false при ошибке
     */
    suspend fun removeProfileImage(user: User): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "🔄 Начало удаления фотографии профиля")

                // 1. Удаляем файл изображения
                user.profileImageUri?.let { uriString ->
                    imageFileManager.deleteOldProfileImage(uriString)
                }

                // 2. Обновляем пользователя в базе данных (очищаем URI)
                val updatedUser = user.copy(profileImageUri = null)
                userDao.updateUser(updatedUser)

                Log.d(TAG, "✅ Фотография профиля удалена")
                true
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка удаления фотографии профиля", e)
                false
            }
        }
    }

    /**
     * Получает Bitmap фотографии профиля пользователя
     * Загружает изображение из файловой системы по сохраненному URI
     * @param user объект пользователя
     * @return Bitmap или null если нет фото или ошибка загрузки
     */
    suspend fun getProfileImageBitmap(user: User): android.graphics.Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                user.profileImageUri?.let { uriString ->
                    val uri = Uri.parse(uriString)
                    imageFileManager.getBitmapFromUri(uri)
                }
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка получения Bitmap профиля", e)
                null
            }
        }
    }

    /**
     * Проверяет существование файла фотографии профиля
     * Полезно для проверки, не был ли файл случайно удален
     * @param user объект пользователя
     * @return true если файл существует, false в противном случае
     */
    fun isProfileImageExists(user: User): Boolean {
        return imageFileManager.isImageFileExists(user.profileImageUri)
    }

    // ==================== АУТЕНТИФИКАЦИЯ И РЕГИСТРАЦИЯ ====================

    /**
     * Вход пользователя в систему
     * @param email email пользователя
     * @param password пароль пользователя
     * @return true если вход успешен, false если неверные данные
     */
    suspend fun loginUser(email: String, password: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Сначала разлогиниваем всех пользователей
                userDao.logoutAllUsers()

                // Ищем пользователя с указанными credentials
                val user = userDao.login(email, password)
                if (user != null) {
                    // Обновляем статус входа
                    val updatedUser = user.copy(isLoggedIn = true)
                    userDao.updateUser(updatedUser)
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка входа пользователя", e)
                false
            }
        }
    }

    /**
     * Регистрация нового пользователя
     * @param email email нового пользователя
     * @param password пароль нового пользователя
     * @return true если регистрация успешна, false если пользователь уже существует
     */
    suspend fun registerUser(email: String, password: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Проверяем, существует ли пользователь с таким email
                val existingUser = userDao.getUserByEmail(email)
                if (existingUser != null) {
                    false // Пользователь уже существует
                } else {
                    // Создаем нового пользователя
                    val newUser = User(
                        email = email,
                        password = password,
                        isLoggedIn = true,
                        fullname = "",
                        phone = "",
                        aboutMe = "",
                        profileImageUri = null
                    )
                    userDao.insertUser(newUser)
                    true
                }
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка регистрации пользователя", e)
                false
            }
        }
    }

    /**
     * Выход пользователя из системы
     * Разлогинивает текущего пользователя
     */
    suspend fun logoutUser() {
        withContext(Dispatchers.IO) {
            try {
                userDao.logoutAllUsers()
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка выхода пользователя", e)
            }
        }
    }

    /**
     * Удаление всех пользователей (для тестирования)
     * Осторожно: удаляет всех пользователей из базы данных
     */
    suspend fun clearAllUsers() {
        withContext(Dispatchers.IO) {
            try {
                userDao.deleteAllUsers()
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка очистки пользователей", e)
            }
        }
    }
}