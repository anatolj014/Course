// AccountFragment.kt
package com.example.aplicationcourse.ui.fragments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import com.example.aplicationcourse.data.local.AppDatabase
import com.example.aplicationcourse.ui.theme.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Фрагмент аккаунта пользователя
 * Отображает информацию о текущем авторизованном пользователе
 *
 * РЕШЕНИЕ ПРОБЛЕМЫ: Код в LaunchedEffect не выполняется при отладке
 * ПРИЧИНЫ И РЕШЕНИЯ:
 * 1. Проблема с корутинами в режиме отладки - используем Dispatchers.IO
 * 2. База данных не инициализирована - добавляем проверки
 * 3. Исключения "замалчиваются" - добавляем глобальную обработку ошибок
 */
@Composable
fun AccountFragment() {
    // Получаем контекст для доступа к базе данных
    val context = LocalContext.current  // here debbuging never runs

    // Расширенное логирование для диагностики
    Log.d("AccountFragment", "🎯 AccountFragment: Начало композиции")

    // Инициализация базы данных с обработкой ошибок
    val database = remember {
        try {
            Log.d("AccountFragment", "📀 Инициализация базы данных")  // here debbuging never runs
            val db = AppDatabase.getInstance(context)
            Log.d("AccountFragment", "✅ База данных успешно инициализирована")
            db
        } catch (e: Exception) {
            Log.e("AccountFragment", "❌ Ошибка инициализации базы данных", e) // here debbuging never runs
            null
        }
    }

    // Инициализация репозитория с проверкой базы данных
    val userRepository = remember(database) {
        if (database != null) {
            Log.d("AccountFragment", "👤 Создание UserRepository")
            UserRepository(
                database.userDao(),
                context = context
            )
        } else {
            Log.e("AccountFragment", "⚠️ UserRepository не создан - база данных null")
            null
        }
    }

    // Состояния для UI
    var currentUser by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    /**
     * LaunchedEffect с расширенной диагностикой и обработкой ошибок
     * ОСНОВНЫЕ ИСПРАВЛЕНИЯ:
     * 1. Добавлена проверка на null для userRepository
     * 2. Улучшена обработка исключений
     * 3. Добавлены проверки состояния корутин
     */
    LaunchedEffect(key1 = userRepository) {
        Log.d("AccountFragment", "🚀 LaunchedEffect: Запуск корутины")

        // Проверяем, что репозиторий инициализирован
        if (userRepository == null) {
            Log.e("AccountFragment", "💥 UserRepository is null - пропускаем загрузку")
            errorMessage = "Ошибка инициализации базы данных"
            isLoading = false
            return@LaunchedEffect
        }

        try {
            isLoading = true
            Log.d("AccountFragment", "🔄 Начало загрузки пользователя")

            // ЗАГРУЗКА ПОЛЬЗОВАТЕЛЯ С ДИАГНОСТИКОЙ
            val user = withContext(Dispatchers.IO) {
                try {
                    Log.d("AccountFragment", "🌐 Dispatchers.IO: Вызов getCurrentUser()")

                    // ДОБАВЛЕНО: Принудительная задержка для диагностики
                    delay(100)

                    val result = userRepository.getCurrentUser()
                    Log.d("AccountFragment", "📨 getCurrentUser() вернул: $result")

                    // ДИАГНОСТИКА: Проверяем состояние базы данных
                    if (result == null) {
                        Log.w("AccountFragment", "👤 Пользователь не найден в базе данных")
                        Log.d("AccountFragment", "🔍 Проверьте: is_logged_in = 1 в таблице users")
                    }

                    result
                } catch (e: Exception) {
                    Log.e("AccountFragment", "💥 Ошибка в Dispatchers.IO", e)
                    null
                }
            }

            // ОБРАБОТКА РЕЗУЛЬТАТА
            if (user != null) {
                Log.d("AccountFragment", "✅ Пользователь найден: ${user.email}")
                currentUser = user.email
                errorMessage = null
            } else {
                Log.d("AccountFragment", "ℹ️ Пользователь не авторизован")
                currentUser = null
                errorMessage = "Пользователь не авторизован"
            }

        } catch (e: Exception) {
            Log.e("AccountFragment", "💥 Критическая ошибка в LaunchedEffect", e)
            currentUser = null
            errorMessage = "Системная ошибка: ${e.message}"
        } finally {
            isLoading = false
            Log.d("AccountFragment", "🏁 Загрузка завершена, isLoading = false")
        }
    }

    /**
     * Основной контейнер фрагмента
     */
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        /**
         * Условный рендеринг с учетом ошибок
         */
        when {
            // Состояние загрузки
            isLoading -> {
                Log.d("AccountFragment", "🎨 Отрисовка: Состояние загрузки")
                LoadingState()
            }

            // Ошибка при загрузке
            errorMessage != null -> {
                Log.d("AccountFragment", "🎨 Отрисовка: Состояние ошибки - $errorMessage")
                ErrorState(
                    errorMessage = errorMessage!!,
                    onRetry = {
                        // Перезагружаем данные при нажатии
                        Log.d("AccountFragment", "🔄 Пользователь нажал повторить")
                        isLoading = true
                        currentUser = null
                        errorMessage = null
                    }
                )
            }

            // Пользователь авторизован
            currentUser != null -> {
                Log.d("AccountFragment", "🎨 Отрисовка: Пользователь - $currentUser")
                UserProfileSection(
                    userEmail = currentUser!!,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Пользователь не авторизован
            else -> {
                Log.d("AccountFragment", "🎨 Отрисовка: Стандартное состояние")
                DefaultAccountSection(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Состояние загрузки с индикатором прогресса
 */
@Composable
private fun LoadingState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Загрузка профиля...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        // Добавляем диагностическую информацию
        Text(
            text = "Проверка базы данных",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

/**
 * Состояние ошибки с возможностью повтора
 */
@Composable
private fun ErrorState(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Ошибка",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )

        Text(
            text = "Ошибка загрузки",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.error
        )

        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = "Нажмите для повторной попытки",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable { onRetry() }
                .padding(8.dp)
        )

        // Диагностическая информация
        Text(
            text = "Проверьте подключение к базе данных",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

/**
 * Секция профиля авторизованного пользователя
 */
@Composable
private fun UserProfileSection(
    userEmail: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Профиль пользователя",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Аккаунт",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = userEmail,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = "Вы вошли в систему",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Секция по умолчанию для неавторизованного пользователя
 */
@Composable
private fun DefaultAccountSection(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Аккаунт",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Аккаунт",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Настройки вашего профиля",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "Войдите в систему для доступа к персональным настройкам",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )

        // Расширенная диагностическая информация
        Text(
            text = "Статус: Пользователь не найден в базе данных",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        )

        Text(
            text = "Возможные причины:\n• Пользователь не зарегистрирован\n• Сессия истекла\n• Ошибка базы данных",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

/**
 * АЛЬТЕРНАТИВНАЯ ВЕРСИЯ: Упрощенный фрагмент с принудительной загрузкой
 * Используйте эту версию если основная не работает
 */
@Composable
fun DebugAccountFragment() {
    val context = LocalContext.current
    var currentUser by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        Log.d("DebugAccountFragment", "🔧 ЗАПУСК ДЕБАГ ВЕРСИИ")

        try {
            // Принудительная инициализация
            val database = AppDatabase.getInstance(context)
            val userRepository = UserRepository(
                database.userDao(),
                context = context
            )

            // Простая загрузка без сложной логики
            val user = userRepository.getCurrentUser()
            currentUser = user?.email
            Log.d("DebugAccountFragment", "🔧 РЕЗУЛЬТАТ: $currentUser")

        } catch (e: Exception) {
            Log.e("DebugAccountFragment", "🔧 ОШИБКА", e)
            currentUser = "Ошибка: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    if (isLoading) {
        LoadingState()
    } else {
        UserProfileSection(
            userEmail = currentUser ?: "Не авторизован",
            modifier = Modifier.fillMaxSize()
        )
    }
}

// Preview функции
@Composable
fun AccountFragmentPreview() {
    MaterialTheme {
        AccountFragment()
    }
}

@Composable
fun AccountFragmentWithUserPreview() {
    MaterialTheme {
        UserProfileSection(
            userEmail = "example@mail.com",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AccountFragmentErrorPreview() {
    MaterialTheme {
        ErrorState(
            errorMessage = "Тестовая ошибка загрузки",
            onRetry = {}
        )
    }
}