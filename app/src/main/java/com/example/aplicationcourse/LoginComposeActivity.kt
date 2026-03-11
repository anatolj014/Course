package com.example.aplicationcourse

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import com.example.aplicationcourse.data.local.AppDatabase
import com.example.aplicationcourse.ui.theme.AplicationCourseTheme
import com.example.aplicationcourse.ui.theme.repository.UserRepository
import com.example.applicationcourse.LoginActivity
import kotlinx.coroutines.launch
import java.util.regex.Pattern

/**
 * Activity для экрана регистрации пользователя
 * Заменяет функциональность входа на регистрацию новых пользователей
 * Сохраняет данные пользователей в локальную базу данных Room
 */
class LoginComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AplicationCourseTheme {
                // Используем Scaffold для Material Design интерфейса
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RegistrationScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

/**
 * Функция для проверки валидности email
 * Email должен содержать "@" и ".", а также быть не менее 6 символов
 */
fun isValidEmail(email: String): Boolean {
    // Минимальная длина email
    if (email.length < 6) {
        return false
    }

    // Проверка на наличие "@" и "."
    if (!email.contains("@") || !email.contains(".")) {
        return false
    }

    // Регулярное выражение для проверки формата email
    val emailRegex = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$"
    )
    return emailRegex.matcher(email).matches()
}

/**
 * Функция для проверки валидности пароля
 * Пароль должен содержать:
 * - Не менее 6 символов
 * - Как минимум одну заглавную букву
 * - Как минимум один специальный символ
 */
fun isValidPassword(password: String): Boolean {
    // Проверка минимальной длины
    if (password.length < 6) {
        return false
    }

    // Проверка на наличие хотя бы одной заглавной буквы
    val hasUppercase = password.any { it.isUpperCase() }
    if (!hasUppercase) {
        return false
    }

    // Проверка на наличие хотя бы одного специального символа
    val hasSpecialChar = password.any { !it.isLetterOrDigit() }
    if (!hasSpecialChar) {
        return false
    }

    return true
}

/**
 * Функция для получения сообщения об ошибке для email
 */
fun getEmailErrorMessage(email: String): String {
    return when {
        email.isEmpty() -> "Поле email не может быть пустым"
        email.length < 6 -> "Email должен содержать не менее 6 символов"
        !email.contains("@") -> "Email должен содержать символ @"
        !email.contains(".") -> "Email должен содержать точку"
        else -> "Неверный формат email"
    }
}

/**
 * Функция для получения сообщения об ошибке для пароля
 */
fun getPasswordErrorMessage(password: String): String {
    return when {
        password.isEmpty() -> "Поле пароль не может быть пустым"
        password.length < 6 -> "Пароль должен содержать не менее 6 символов"
        !password.any { it.isUpperCase() } -> "Пароль должен содержать хотя бы одну заглавную букву"
        !password.any { !it.isLetterOrDigit() } -> "Пароль должен содержать хотя бы один специальный символ"
        else -> "Неверный формат пароля"
    }
}

/**
 * Основная Composable функция для экрана регистрации с интеграцией Room Database
 * Позволяет пользователям зарегистрировать новый аккаунт с валидацией данных
 */
@Composable
fun RegistrationScreen(
    modifier: Modifier = Modifier
) {
    // Контекст для доступа к базе данных и навигации
    val context = LocalContext.current
    // Scope для запуска корутин (асинхронных операций)
    val scope = rememberCoroutineScope()
    // Snackbar для показа уведомлений пользователю
    val snackbarHostState = remember { SnackbarHostState() }

    // Состояние прокрутки
    val scrollState = rememberScrollState()

    // Инициализация базы данных и репозитория Room
    val database = remember { AppDatabase.getInstance(context) }
    val userRepository = remember { UserRepository(
        database.userDao(),
        context = context
    ) }

    // Состояния для хранения введенных данных
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // Состояния для ошибок валидации
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }

    // Состояние для отслеживания попытки регистрации
    var registrationAttempted by remember { mutableStateOf(false) }

    // Функция для проверки всех полей формы регистрации
    fun validateAllFields(): Boolean {
        val isEmailValid = isValidEmail(email)
        val isPasswordValid = isValidPassword(password)
        val isConfirmPasswordValid = password == confirmPassword && confirmPassword.isNotEmpty()

        // Устанавливаем сообщения об ошибках
        emailError = if (!isEmailValid) getEmailErrorMessage(email) else ""
        passwordError = if (!isPasswordValid) getPasswordErrorMessage(password) else ""
        confirmPasswordError = if (!isConfirmPasswordValid) "Пароли не совпадают" else ""

        return isEmailValid && isPasswordValid && isConfirmPasswordValid
    }

    // Функция для обработки регистрации пользователя
    fun handleRegistration() {
        registrationAttempted = true

        // Проверяем валидность всех полей перед регистрацией
        if (!validateAllFields()) {
            scope.launch {
                snackbarHostState.showSnackbar("Исправьте ошибки в форме")
            }
            return
        }

        isLoading = true
        scope.launch {
            try {
                // Пытаемся зарегистрировать нового пользователя
                val success = userRepository.registerUser(email, password)
                if (success) {
                    snackbarHostState.showSnackbar("Регистрация выполнена успешно!")

                    // Автоматически логиним пользователя после успешной регистрации
                    val loginSuccess = userRepository.loginUser(email, password)
                    if (loginSuccess) {
                        // Переход на главный экран после успешной регистрации и входа
                        val intent = Intent(context, MenuActivityCompose::class.java)
                        context.startActivity(intent)
                    }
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

    // Основной контейнер экрана с Snackbar для уведомлений
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        // Градиентный фон для красивого дизайна
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF667EEA), // Синий цвет
                            Color(0xFF764BA2)  // Фиолетовый цвет
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState) // Добавляем вертикальную прокрутку
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Логотип приложения
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Логотип приложения",
                    modifier = Modifier
                        .size(80.dp)
                        .padding(bottom = 32.dp)
                )

                // Заголовок формы регистрации
                Text(
                    text = "Создать аккаунт",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 40.dp)
                )

                // Поле для ввода email с валидацией
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        // Очищаем ошибку при начале ввода
                        if (registrationAttempted) {
                            emailError = ""
                        }
                    },
                    label = {
                        Text(
                            text = "Email",
                            color = Color.White
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = "Иконка email",
                            tint = Color.White
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailError.isNotEmpty(),
                    supportingText = {
                        if (emailError.isNotEmpty()) {
                            Text(
                                text = emailError,
                                color = Color(0xFFFF6B6B)
                            )
                        }
                    }
                )

                // Поле для ввода пароля с валидацией
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        // Очищаем ошибки при начале ввода
                        if (registrationAttempted) {
                            passwordError = ""
                            confirmPasswordError = ""
                        }
                    },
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
                            contentDescription = "Иконка пароля",
                            tint = Color.White
                        )
                    },
                    trailingIcon = {
                        // Иконка для показа/скрытия пароля
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Скрыть пароль" else "Показать пароль",
                                tint = Color.White
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = passwordError.isNotEmpty(),
                    supportingText = {
                        if (passwordError.isNotEmpty()) {
                            Text(
                                text = passwordError,
                                color = Color(0xFFFF6B6B)
                            )
                        }
                    }
                )

                // Поле для подтверждения пароля
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        // Очищаем ошибку при начале ввода
                        if (registrationAttempted) {
                            confirmPasswordError = ""
                        }
                    },
                    label = {
                        Text(
                            text = "Подтвердите пароль",
                            color = Color.White
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Повторите пароль",
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Иконка подтверждения пароля",
                            tint = Color.White
                        )
                    },
                    trailingIcon = {
                        // Иконка для показа/скрытия пароля
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (confirmPasswordVisible) "Скрыть пароль" else "Показать пароль",
                                tint = Color.White
                            )
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = confirmPasswordError.isNotEmpty(),
                    supportingText = {
                        if (confirmPasswordError.isNotEmpty()) {
                            Text(
                                text = confirmPasswordError,
                                color = Color(0xFFFF6B6B)
                            )
                        }
                    }
                )

                // Информационное сообщение о требованиях к паролю
                Text(
                    text = "Пароль должен содержать:\n• Не менее 6 символов\n• Минимум 1 заглавную букву\n• Минимум 1 специальный символ",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                // Кнопка регистрации
                Button(
                    onClick = {
                        handleRegistration()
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
                        // Индикатор загрузки при выполнении операции
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color(0xFF667EEA)
                        )
                    } else {
                        Text(
                            text = "Зарегистрироваться",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Ссылка для перехода к экрану входа
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Уже есть аккаунт? Войти",
                        color = Color.White,
                        modifier = Modifier
                            .clickable {

                                scope.launch {
                                    snackbarHostState.showSnackbar("Переход к экрану входа")

                                    val intent = Intent(context, LoginActivity::class.java)
                                    context.startActivity(intent)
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

/**
 * Упрощенная версия экрана регистрации
 * Без расширенной валидации и с минимальным функционалом
 */
@Composable
fun SimpleRegistrationScreen(
    onRegistrationSuccess: () -> Unit = {}  // Callback для успешной регистрации
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getInstance(context) }
    val userRepository = remember { UserRepository(
        database.userDao(),
        context = context
    ) }

    // Состояния для хранения данных формы
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Заголовок формы
        Text(
            text = "Регистрация",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Поле ввода email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            leadingIcon = {
                Icon(
                    Icons.Default.Email,
                    contentDescription = "Иконка email"
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        // Поле ввода пароля
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            leadingIcon = {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Иконка пароля"
                )
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Видимость пароля"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        // Поле подтверждения пароля
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Подтвердите пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        // Кнопка регистрации
        Button(
            onClick = {
                isLoading = true
                scope.launch {
                    try {
                        if (password == confirmPassword && email.isNotEmpty()) {
                            val success = userRepository.registerUser(email, password)
                            if (success) {
                                onRegistrationSuccess()
                            }
                        }
                    } finally {
                        isLoading = false
                    }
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
                Text("Зарегистрироваться", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ссылка для перехода к входу
        Text(
            text = "Уже есть аккаунт? Войти",
            modifier = Modifier
                .clickable {  }  /// Навигация к входу
                .padding(8.dp),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
    }
}

// Preview функция для основного экрана регистрации
@Preview(showBackground = true)
@Composable
fun RegistrationScreenPreview() {
    AplicationCourseTheme {
        RegistrationScreen()
    }
}

// Preview функция для упрощенной версии
@Preview(showBackground = true)
@Composable
fun SimpleRegistrationScreenPreview() {
    AplicationCourseTheme {
        SimpleRegistrationScreen()
    }
}