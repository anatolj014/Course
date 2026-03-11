package com.example.applicationcourse

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel // ✅ Импортируем для использования ViewModel в Compose  // Unresolved reference: compose
import com.example.aplicationcourse.CourseManagementScreen
import com.example.aplicationcourse.CourseViewModel // ✅ Импортируем наш ViewModel
import com.example.aplicationcourse.LoginComposeActivity
import com.example.aplicationcourse.ui.theme.AplicationCourseTheme
import kotlin.random.Random

/**
 * Главная активность приложения.
 * Отвечает за инициализацию пользовательского интерфейса с использованием Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Включаем полноэкранный режим (Edge-to-Edge) — контент будет под навигационной панелью

        setContent {
            AplicationCourseTheme { // Применяем тему приложения ко всему UI
                val context = LocalContext.current // ✅ Получаем контекст для запуска Activity

                // Получаем экземпляр ViewModel — он будет сохранять состояние даже при пересоздании Activity
                val courseViewModel: CourseViewModel = viewModel()

                // Основной каркас экрана с поддержкой системных отступов (например, под notch или navigation bar)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Центрируем весь контент по центру экрана, с учетом внутренних отступов
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        // Вертикальная колонка: кнопки курсов → кнопка "Продолжить" → список выбранных курсов
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally, // Выравнивание по центру по горизонтали
                            verticalArrangement = Arrangement.Center // Центрируем по вертикали
                        ) {
                            // Горизонтальный ряд кнопок курсов
                            CourseButtonsRow(
                                courses = listOf("Java", "PHP", "Python", "Kotlin", "C++"),
                                modifier = Modifier.padding(16.dp), // Отступы вокруг ряда
                                viewModel = courseViewModel // Передаем ViewModel для управления состоянием выбора
                            )

                            Spacer(modifier = Modifier.size(24.dp)) // Вертикальный отступ между кнопками и кнопкой "Продолжить"

                            // Кнопка "Продолжить"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp)) // Скругляем углы
                                    .background(Color(0xFF2196F3)) // Фон — синий цвет (Material Blue 500)
                                    .clickable {
                                        // При клике можно выполнить действие — например, перейти на следующий экран
                                        // Пока просто выводим в лог выбранные курсы
                                        println("Выбранные курсы: ${courseViewModel.selectedCourses.value}")
                                        // Получаем список выбранных курсов
                                        val selectedList = courseViewModel.selectedCourses.value.toList()

                                        //  Создаем Intent для запуска ResultActivity
                                        val intent = Intent(context, LoginComposeActivity::class.java).apply {
                                            putStringArrayListExtra("selectedCourses", ArrayList(selectedList))
                                        }

                                        //  Запускаем новую Activity
                                        context.startActivity(intent)

                                    }
                                    .padding(horizontal = 24.dp, vertical = 12.dp) // Внутренние отступы для текста
                            ) {
                                Text(
                                    text = "Продолжить",
                                    color = Color.White, // Белый текст
                                    fontWeight = FontWeight.Bold, // Жирный шрифт
                                    fontSize = 16.sp // Размер шрифта
                                )
                            }

                            Spacer(modifier = Modifier.size(16.dp)) // Отступ перед списком выбранных курсов

                            // Получаем текущий список выбранных курсов из ViewModel
                            val selectedCourses by courseViewModel.selectedCourses

                            // Если есть выбранные курсы — отображаем их
                            if (selectedCourses.isNotEmpty()) {
                                Column {
                                    // Заголовок списка
                                    Text(
                                        text = "Выбранные курсы:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(bottom = 4.dp) // Отступ снизу
                                    )
                                    // Перебираем каждый выбранный курс и выводим его название на отдельной строке
                                    selectedCourses.forEach { courseName ->
                                        Text(
                                            text = courseName,
                                            fontSize = 16.sp,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Неизменяемый класс состояния кнопки.
 * Хранит:
 * - isSelected: выбрана ли кнопка (true/false)
 * - rotationAngle: угол поворота (в градусах)
 * - rotationDirection: направление вращения (1 — по часовой, -1 — против)
 * - version: версия состояния — используется для гарантированного обновления UI в Compose.
 */
data class ButtonState(
    val isSelected: Boolean = false,
    val rotationAngle: Float = 0f,
    val rotationDirection: Int = 1, // 1 — вправо (по часовой), -1 — влево (против часовой)
    val version: Int = 0 // ✅ Ключевое поле: гарантирует recomposition при каждом клике
)
/**
 * Компонент, отображающий горизонтальный ряд кнопок курсов.
 *
 * @param courses — список названий курсов
 * @param modifier — модификатор внешнего вида (отступы, размеры и т.д.)
 * @param buttonWidth — ширина каждой кнопки
 * @param buttonHeight — высота каждой кнопки
 * @param viewModel — ViewModel для управления состоянием выбранных курсов
 */
@Composable
fun CourseButtonsRow(
    courses: List<String>,
    modifier: Modifier = Modifier,
    buttonWidth: Dp = 100.dp,
    buttonHeight: Dp = 60.dp,
    viewModel: CourseViewModel // ✅ ViewModel для управления выбором
) {
    // Создаём список состояний для каждой кнопки. Используем remember,
    // чтобы состояние сохранялось между перерисовками.
    val buttonStates = remember {
        mutableStateListOf(
            *courses.map {
                ButtonState(
                    isSelected = false, // Изначально не выбрана
                    rotationAngle = 0f, // Начальный угол — 0
                    rotationDirection = if (Random.nextBoolean()) 1 else -1, // Случайное направление вращения
                    version = 0 // Начальная версия состояния
                )
            }.toTypedArray()
        )
    }
    // Горизонтальный ряд кнопок с равными отступами между ними
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp), // Отступ 16.dp между кнопками
        contentPadding = PaddingValues(horizontal = 16.dp) // ✅ отступы по краям (вместо padding у Modifier)
    ) {
        // Для каждой кнопки создаём уникальный ключ (index), чтобы Compose
        // корректно отслеживал изменения состояния каждой кнопки отдельно.
        //  courses.forEachIndexed { index, course ->
        items(courses.size, key = { it }) { index -> // ✅ Это Composable контекст — можно использовать key(), Box(), Text() и т.д.
            key(index) {
                // Получаем текущее состояние кнопки
                val currentState = buttonStates[index]
                val course = courses[index]
                // Рендерим кнопку
                RotatingCourseButton(
                    title = course,
                    state = currentState,
                    onButtonClick = {
                        // Переключаем состояние: выбрана/не выбрана
                        val newIsSelected = !currentState.isSelected

                        // Обновляем состояние кнопки (создаем новый объект с обновленными полями)
                        buttonStates[index] = currentState.copy(
                            isSelected = newIsSelected,
                            rotationAngle = if (newIsSelected) {
                                // Если кнопка выбирается — поворачиваем на случайный угол (30–60°)
                                Random.nextFloat() * 30f + 30f
                            } else {
                                // Если снимается выбор — возвращаем в исходное положение (0°)
                                0f
                            },
                            // ✅ КРИТИЧНО: увеличиваем версию, чтобы Compose гарантированно перерисовал UI
                            version = currentState.version + 1
                        )

                        // ✅ Синхронизируем выбор с ViewModel — он обновит список выбранных курсов
                        viewModel.toggleCourseSelection(course)
                    },
                    buttonWidth = buttonWidth,
                    buttonHeight = buttonHeight
                )
            }
        }
    }
}

/**
 * Компонент одной кнопки курса с анимацией вращения и изменением цвета фона.
 *
 * @param title — текст, отображаемый на кнопке
 * @param state — текущее состояние кнопки (выбрана/угол/направление/версия)
 * @param onButtonClick — действие, выполняемое при клике
 * @param buttonWidth — ширина кнопки
 * @param buttonHeight — высота кнопки
 */


@Composable
fun RotatingCourseButton(
    title: String,
    state: ButtonState,
    onButtonClick: () -> Unit,
    buttonWidth: Dp,
    buttonHeight: Dp
) {
    // Анимация угла вращения — умножаем на направление
    val animatedRotation by animateFloatAsState(
        targetValue = state.rotationAngle * state.rotationDirection,
        animationSpec = tween(durationMillis = 500),
        label = "rotationAnimation"
    )

    // Определяем цвета в зависимости от состояния
    val backgroundColor = if (state.isSelected) {
        Color(0xFF4CAF50) // Зелёный
    } else {
        Color.White // Белый
    }

    val textColor = if (state.isSelected) {
        Color.White
    } else {
        Color.Black
    }

    // ✅ Ключевой момент: применяем rotate ДО clip и background
    key(state.version) {
        Box(
            modifier = Modifier
                .size(buttonWidth, buttonHeight)
                .rotate(animatedRotation) // ✅ Сначала вращаем ВЕСЬ блок
                .clip(RoundedCornerShape(12.dp)) // ✅ Потом скругляем — форма тоже вращается!
                .background(backgroundColor) // ✅ Фон тоже вращается вместе
                .clickable(onClick = onButtonClick), // Кликабельность остаётся на месте
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}
/**
 * Превью (предпросмотр) компонента в Android Studio.
 * Позволяет видеть, как будет выглядеть интерфейс без запуска приложения.
 */
@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    AplicationCourseTheme {
        // Для превью создаем локальный экземпляр ViewModel (в реальном приложении используется viewModel())
        val courseViewModel = remember { CourseViewModel() }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Ряд кнопок курсов
                CourseButtonsRow(
                    courses = listOf("Java", "PHP", "Python", "Kotlin"),
                    modifier = Modifier.padding(2.dp),
                    viewModel = courseViewModel
                )

                Spacer(modifier = Modifier.size(24.dp))

                // Кнопка "Продолжить"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2196F3))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Продолжить",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.size(16.dp))

                // Отображаем выбранные курсы
                val selectedCourses by courseViewModel.selectedCourses
                if (selectedCourses.isNotEmpty()) {
                    Column {
                        Text(
                            text = "Выбранные курсы:",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        selectedCourses.forEach { courseName ->
                            Text(text = courseName)
                        }
                    }
                }
            }
        }
    }
}