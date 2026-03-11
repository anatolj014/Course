package com.example.applicationcourse

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplicationcourse.MenuActivityCompose
import com.example.aplicationcourse.data.local.AppDatabase
import com.example.aplicationcourse.ui.theme.AplicationCourseTheme
import com.example.aplicationcourse.ui.theme.repository.UserRepository
import kotlinx.coroutines.launch

// Основной Activity класс для экрана входа
class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Включаем edge-to-edge отображение (на весь экран)
        enableEdgeToEdge()
        // Устанавливаем Compose контент
        setContent {
            // Применяем тему приложения
            AplicationCourseTheme {
                // Scaffold - базовый макет Material Design с AppBar, FAB и т.д.
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Вызываем наш экран входа и передаем padding от Scaffold
                    LoginScreenWithDatabase(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

/**
 * Основная Composable функция для экрана входа с интеграцией Room Database
 * Включает сохранение пользовательских данных и автоматический вход
 */
@Composable
fun LoginScreenWithDatabase(modifier: Modifier = Modifier) {
    // Контекст для доступа к базе данных и навигации
    val context = LocalContext.current
    // Scope для запуска корутин (асинхронных операций)
    val scope = rememberCoroutineScope()
    // Snackbar для показа уведомлений
    val snackbarHostState = remember { SnackbarHostState() }

    // Инициализация базы данных и репозитория
    val database = remember { AppDatabase.getInstance(context) }
    val userRepository = remember { UserRepository(
        database.userDao(),
        context = context
    ) } // No value passed for parameter 'context'

    // Состояния для хранения введенных данных
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isLoginMode by remember { mutableStateOf(true) } // Режим входа/регистрации

    // Проверка автоматического входа при запуске приложения
    LaunchedEffect(Unit) {
        val currentUser = userRepository.getCurrentUser()
        if (currentUser != null) {
            // TODO: Автоматический переход на главный экран
            // context.startActivity(Intent(context, MainActivity::class.java))
        }
    }

    // Функция для обработки входа пользователя
    fun handleLogin() {
        if (email.isEmpty() || password.isEmpty()) {
            scope.launch {
                snackbarHostState.showSnackbar("Заполните все поля")
            }
            return
        }

        isLoading = true
        scope.launch {
            try {
                val success = userRepository.loginUser(email, password)
                if (success) {
                    snackbarHostState.showSnackbar("Вход выполнен успешно!")
                    val intent = Intent(context, MenuActivityCompose::class.java)
                    context.startActivity(intent)
                } else {
                    snackbarHostState.showSnackbar("Неверный email или пароль")
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Ошибка: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    // Функция для обработки регистрации пользователя
    fun handleRegistration() {
        if (email.isEmpty() || password.isEmpty()) {
            scope.launch {
                snackbarHostState.showSnackbar("Заполните все поля")
            }
            return
        }

        // Простая валидация email
        if (!email.contains("@") || !email.contains(".")) {
            scope.launch {
                snackbarHostState.showSnackbar("Введите корректный email")
            }
            return
        }

        // Простая валидация пароля
        if (password.length < 6) {
            scope.launch {
                snackbarHostState.showSnackbar("Пароль должен содержать минимум 6 символов")
            }
            return
        }

        isLoading = true
        scope.launch {
            try {
                val success = userRepository.registerUser(email, password)
                if (success) {
                    snackbarHostState.showSnackbar("Регистрация выполнена успешно!")
                    // Автоматический вход после регистрации
                    handleLogin()
                } else {
                    snackbarHostState.showSnackbar("Пользователь с таким email уже существует")
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Ошибка регистрации: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    // Основной контейнер экрана с Snackbar
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF667EEA), // Верхний цвет градиента (синий)
                            Color(0xFF764BA2)  // Нижний цвет градиента (фиолетовый)
                        )
                    )
                )
        ) {
            // Вертикальная колонка для размещения элементов
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Иконка приложения
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Логотип приложения",
                    modifier = Modifier
                        .size(80.dp)
                        .padding(bottom = 32.dp),
                    tint = Color.White
                )

                // Заголовок экрана (меняется в зависимости от режима)
                Text(
                    text = if (isLoginMode) "Вход в аккаунт" else "Регистрация",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 40.dp)
                )

                // Поле для ввода email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = {
                        Text(
                            text = "Email",
                            color = Color.White
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = "Email",
                            tint = Color.White
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                // Поле для ввода пароля
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(
                            text = "Пароль",
                            color = Color.White
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Введите пароль",
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Пароль",
                            tint = Color.White
                        )
                    },
                    trailingIcon = {
                        // Кнопка для показа/скрытия пароля
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = if (passwordVisible) "Скрыть пароль" else "Показать пароль",
                                tint = Color.White
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                // Информация о требованиях к паролю (только при регистрации)
                if (!isLoginMode) {
                    Text(
                        text = "Пароль должен содержать минимум 6 символов",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )
                }

                // Кнопка входа/регистрации
                Button(
                    onClick = {
                        if (isLoginMode) {
                            handleLogin()
                        } else {
                            handleRegistration()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF667EEA)
                    ),
                    enabled = !isLoading // Блокировка кнопки во время загрузки
                ) {
                    if (isLoading) {
                        // Индикатор загрузки
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color(0xFF667EEA)
                        )
                    } else {
                        Text(
                            text = if (isLoginMode) "Вход" else "Зарегистрироваться",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Дополнительные ссылки внизу
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Переключение между режимами входа и регистрации
                    Text(
                        text = if (isLoginMode) "Нет аккаунта? Регистрация" else "Уже есть аккаунт? Войти",
                        color = Color.White,
                        modifier = Modifier
                            .clickable {
                                isLoginMode = !isLoginMode
                                // Очистка полей при переключении режима
                                password = ""
                            }
                            .padding(8.dp),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Ссылка на восстановление пароля (только в режиме входа)
                    if (isLoginMode) {
                        Text(
                            text = "Забыли пароль?",
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier
                                .clickable {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Функция восстановления пароля в разработке")
                                    }
                                }
                                .padding(8.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/**
 * Упрощенная версия экрана входа с Room (без градиента и анимаций)
 */
@Composable
fun SimpleLoginScreenWithDatabase(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getInstance(context) }
    val userRepository = remember { UserRepository(
        database.userDao(),
        context = context
    ) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "регистрация в систему",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = "Email")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            leadingIcon = {
                Icon(Icons.Default.Lock, contentDescription = "Пароль")
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Видимость пароля"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Button(
            onClick = {
                isLoading = true
                scope.launch {
                    val success = userRepository.loginUser(email, password)
                    if (success) {
                        // TODO: Навигация на главный экран
                    }
                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )
            } else {
                Text("регистрация", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Зарегистрироваться",
            modifier = Modifier
                .clickable {
                    scope.launch {
                        if (email.isNotEmpty() && password.isNotEmpty()) {
                            userRepository.registerUser(email, password)
                        }
                    }
                }
                .padding(8.dp),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
    }
}

// Preview функция для основного экрана входа с Room
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenWithDatabasePreview() {
    AplicationCourseTheme {
        LoginScreenWithDatabase()
    }
}

// Preview функция для упрощенной версии
@Preview(showBackground = true)
@Composable
fun SimpleLoginScreenWithDatabasePreview() {
    AplicationCourseTheme {
        SimpleLoginScreenWithDatabase()
    }
}