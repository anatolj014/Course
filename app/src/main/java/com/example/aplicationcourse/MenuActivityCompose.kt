package com.example.aplicationcourse
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aplicationcourse.data.local.AppDatabase
import com.example.aplicationcourse.ui.theme.AplicationCourseTheme
import com.example.aplicationcourse.ui.theme.fragments.CourseDetails
import com.example.aplicationcourse.ui.theme.models.Course
import com.example.aplicationcourse.ui.theme.models.User
import com.example.aplicationcourse.ui.theme.repository.UserRepository
import com.example.aplicationcourse.ui.theme.room.dao.UserDao
import com.example.aplicationcourse.ui.viewmodel.CourseViewModel
import com.example.aplicationcourse.ui.viewmodel.FavoritesViewModel
import com.example.aplicationcourse.ui.viewmodel.SortCriteria
import com.example.aplicationcourse.ui.viewmodel.SortOrder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

// MARK: - Состояния навигации
/**
 * Sealed class для управления состояниями навигации в приложении
 * Определяет все возможные экраны, между которыми можно перемещаться
 */
sealed class NavigationState {
    object Main : NavigationState() // Главный экран с нижней навигацией
    data class CourseDetails(val courseId: Int) : NavigationState() // Экран деталей курса с передачей ID
}

// MARK: - Главная Activity
/**
 * Главная Activity приложения, использующая Jetpack Compose для UI
 * Отвечает за отображение основного экрана с навигацией между разделами
 * @AndroidEntryPoint - аннотация Hilt для внедрения зависимостей
 */
@AndroidEntryPoint
class MenuActivityCompose : ComponentActivity() {
    /**
     * Точка входа в Activity - создание UI при запуске приложения
     * @param savedInstanceState - сохраненное состояние Activity (может быть null)
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Установка Compose как корневого view для Activity
        setContent {
            // Применение кастомной темы приложения ко всему контенту
            AplicationCourseTheme {
                // Основной контейнер с фоном соответствующим выбранной теме
                Surface(
                    modifier = Modifier.fillMaxSize(), // Занимает весь доступный экран
                    color = MaterialTheme.colorScheme.background // Цвет фона из темы
                ) {
                    // Корневой компонент навигации приложения
                    AppNavigation()
                }
            }
        }
    }
}

// MARK: - Навигация приложения
/**
 * Главный компонент навигации, управляющий переходами между экранами
 * Использует состояние для определения текущего экрана
 */
@Composable
fun AppNavigation() {
    // Состояние навигации, которое определяет текущий отображаемый экран
    // Начальное состояние - главный экран (Main)
    var navigationState by remember { mutableStateOf<NavigationState>(NavigationState.Main) }

    // Состояния для управления обновлением данных аккаунта
    var shouldRefreshAccount by remember { mutableStateOf(false) } // Флаг обновления данных
    var accountRefreshCount by remember { mutableStateOf(0) } // Счетчик обновлений для уникальных ключей

    // Выбор компонента для отображения на основе текущего состояния навигации
    when (val currentState = navigationState) {
        // Если текущее состояние - главный экран
        is NavigationState.Main -> {
            // Отображение главного экрана с нижней навигацией
            MainScreen(
                // Обработчик клика по карточке курса - переход к деталям курса
                onCourseClick = { course ->
                    // Безопасное получение ID курса (если не null)
                    course.id?.let { courseId ->
                        // Изменение состояния навигации для перехода к экрану деталей курса
                        navigationState = NavigationState.CourseDetails(courseId)
                    }
                },
                // Callback для обновления данных аккаунта после покупки
                onRefreshAccount = {
                    shouldRefreshAccount = true
                    accountRefreshCount++ // Увеличиваем счетчик для уникального ключа
                    Log.d("AppNavigation", "🔄 Запрошено обновление данных аккаунта")
                },
                // Передаем текущее состояние флага обновления
                shouldRefreshAccount = shouldRefreshAccount,
                // Callback для сброса флага после обновления
                onAccountRefreshed = {
                    shouldRefreshAccount = false
                    Log.d("AppNavigation", "✅ Флаг обновления аккаунта сброшен")
                }

            )
        }
        // Если текущее состояние - экран деталей курса
        is NavigationState.CourseDetails -> {
            // Отображение экрана с деталями выбранного курса
            CourseDetails(
                // ID курса, переданный из предыдущего экрана
                courseId = currentState.courseId,
                // Обработчик нажатия кнопки "Назад" - возврат к главному экрану
                onBackClick = {
                    navigationState = NavigationState.Main
                }
            )
        }
    }
}

// MARK: - Модель экранов навигации
/**
 * Sealed class для представления экранов нижней навигации
 * Каждый экран содержит route, заголовок и иконку для отображения
 */
sealed class Screen(
    val route: String, // Уникальный идентификатор маршрута
    val title: String, // Заголовок для отображения в UI
    val icon: ImageVector // Иконка для отображения в нижней панели
) {
    object Home : Screen("home", "Главная", Icons.Default.Home) // Экран со списком курсов
    object Favorites : Screen("favorites", "Избранное", Icons.Default.Favorite) // Экран избранных курсов
    object Account : Screen("account", "Аккаунт", Icons.Default.AccountCircle) // Экран профиля пользователя
}

// MARK: - Главный экран с нижней навигацией
/**
 * Главный экран приложения с нижней навигационной панелью
 * Содержит три основных раздела: Главная, Избранное, Аккаунт
 * @param onCourseClick - callback функция, вызываемая при клике на карточку курса
 */
/**
 * Главный экран приложения с нижней навигационной панелью
 * Содержит три основных раздела: Главная, Избранное, Аккаунт
 *
 * ИСПРАВЛЕНО: добавлен механизм обновления данных аккаунта после покупки
 *
 * @param onCourseClick - callback функция, вызываемая при клике на карточку курса
 * @param onRefreshAccount - callback для обновления данных аккаунта после покупки
 * @param shouldRefreshAccount - флаг, указывающий на необходимость обновления данных аккаунта
 * @param onAccountRefreshed - callback для сброса флага обновления
 * добавлен механизм обновления данных аккаунта после покупки
 *  * и корректная передача callback для обработки покупки
 *  *
 *  * @param onCourseClick - callback функция, вызываемая при клике на карточку курса
 *  * @param onRefreshAccount - callback для обновления данных аккаунта после покупки
 *  * @param shouldRefreshAccount - флаг, указывающий на необходимость обновления данных аккаунта
 *  * @param onAccountRefreshed - callback для сброса флага обновления
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onCourseClick: (Course) -> Unit,
    onRefreshAccount: () -> Unit,
    shouldRefreshAccount: Boolean,
    onAccountRefreshed: () -> Unit
) {
    // Текущий выбранный экран в нижней навигации
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    // Функция для перехода в избранное
    val navigateToFavorites: () -> Unit = {
        currentScreen = Screen.Favorites
    }

    // Использование Scaffold для создания базовой структуры экрана с нижней панелью
    Scaffold(
        bottomBar = {
            BottomAppBar {
                listOf(Screen.Home, Screen.Favorites, Screen.Account).forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = { Text(screen.title) },
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                is Screen.Home -> HomeFragment(
                    onCourseClick = onCourseClick,
                    onNavigateToFavorites = navigateToFavorites,
                    //  передаем callback для обновления данных аккаунта
                    onCoursePurchaseSuccess = onRefreshAccount
                )
                is Screen.Favorites -> FavoritesFragment(
                    onCourseClick = onCourseClick,
                )
                is Screen.Account -> AccountFragment(
                    shouldRefreshAccount = shouldRefreshAccount,
                    onAccountRefreshed = onAccountRefreshed,
                    //  Используем внешний callback вместо попытки изменить параметр
                    onRefreshRequest = onRefreshAccount
                )
            }
        }
    }
}


//// MARK: - Фрагмент главной страницы
///**
// * Фрагмент главной страницы со списком курсов, поиском и расширенной системой сортировки
// * @param viewModel - ViewModel для управления состоянием курсов (внедряется через Hilt)
// * @param onCourseClick - callback для навигации к деталям курса
// * @param onNavigateToFavorites - callback для перехода в раздел избранного
// */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun HomeFragment(
//    viewModel: CourseViewModel = hiltViewModel(), // Автоматическое внедрение ViewModel через Hilt
//    onCourseClick: (Course) -> Unit = {}, // Callback с значением по умолчанию (пустая функция)
//    onNavigateToFavorites: () -> Unit = {}, // Callback для перехода в избранное
//    onCoursePurchase: (suspend () -> Unit)? = null // Новый callback для обработки покупки курса
//) {
//    // Локальное состояние для текста поиска (синхронизируется с ViewModel)
//    var searchText by remember { mutableStateOf("") }
//    // Получение состояния из ViewModel с преобразованием StateFlow в Compose State
//    val courses by viewModel.filteredCourses.collectAsStateWithLifecycle() // Отфильтрованный список курсов
//    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle() // Состояние загрузки
//    val searchState by viewModel.searchText.collectAsStateWithLifecycle() // Текст поиска из ViewModel
//    // Получение текущих настроек сортировки из ViewModel
//    val currentSortCriteria by viewModel.sortCriteria.collectAsStateWithLifecycle() // Текущий критерий сортировки из ViewModel
//    val currentSortOrder by viewModel.sortOrder.collectAsStateWithLifecycle() // Текущий порядок сортировки из ViewModel
//    // Эффект для загрузки курсов при первом запуске фрагмента
//    LaunchedEffect(Unit) {
//        viewModel.loadCourses() // Загрузка курсов из репозитория
//    }
//    // Эффект для синхронизации локального состояния поиска с состоянием ViewModel
//    LaunchedEffect(searchState) {
//        searchText = searchState // Обновление локального текста при изменении в ViewModel
//    }
//    // Основной контейнер фрагмента
//    Column(
//        modifier = Modifier
//            .fillMaxSize() // Занимает весь доступный размер
//            .padding(16.dp), // Внутренние отступы
//        verticalArrangement = Arrangement.spacedBy(16.dp) // Вертикальное расстояние между элементами
//    ) {
//        // Строка поиска
//        Row(
//            modifier = Modifier.fillMaxWidth(), // Занимает всю ширину
//            verticalAlignment = Alignment.CenterVertically // Выравнивание по центру по вертикали
//        ) {
//            // Кастомное поле ввода для поиска
//            BasicTextField(
//                value = searchText, // Текущее значение текста
//                onValueChange = {
//                    searchText = it // Обновление локального состояния
//                    viewModel.onSearchTextChange(it) // Синхронизация с ViewModel
//                },
//                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface), // Стиль текста из темы
//                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary), // Цвет курсора из темы
//                modifier = Modifier
//                    .weight(1f) // Занимает все доступное пространство
//                    .clip(RoundedCornerShape(12.dp)) // Скругленные углы
//                    .background(MaterialTheme.colorScheme.surfaceVariant) // Фон из темы
//                    .padding(12.dp), // Внутренние отступы
//                decorationBox = { innerTextField ->
//                    // Кастомное оформление поля ввода
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically, // Выравнивание по центру
//                        modifier = Modifier.fillMaxWidth() // Занимает всю ширину
//                    ) {
//                        // Иконка поиска
//                        Icon(
//                            imageVector = Icons.Default.Search,
//                            contentDescription = "Поиск", // Описание для accessibility
//                            tint = MaterialTheme.colorScheme.onSurfaceVariant, // Цвет из темы
//                            modifier = Modifier.padding(end = 8.dp) // Отступ справа
//                        )
//                        Box {
//                            // Плейсхолдер когда поле пустое
//                            if (searchText.isEmpty()) {
//                                Text(
//                                    text = "поиск курсов...", // Текст плейсхолдера
//                                    color = MaterialTheme.colorScheme.onSurfaceVariant, // Цвет из темы
//                                    style = MaterialTheme.typography.bodyMedium // Стиль текста из темы
//                                )
//                            }
//                            innerTextField()
//                        }
//                    }
//                }
//            )
//        }
//        // Расширенная система сортировки
//        SortingSection(
//            selectedCriteria = currentSortCriteria, // Используем критерий из ViewModel
//            sortOrder = currentSortOrder, // Используем порядок из ViewModel
//            onCriteriaChanged = { criteria ->
//                // Обновление критерия сортировки напрямую в ViewModel
//                viewModel.setSortCriteria(criteria)
//            },
//            onOrderChanged = { order ->
//                // Обновление порядка сортировки напрямую в ViewModel
//                viewModel.setSortOrder(order)
//            }
//        )
//        // Основной контент - список курсов или состояния
//        Box(
//            modifier = Modifier.fillMaxSize() // Занимает все оставшееся пространство
//        ) {
//            // Выбор отображаемого контента на основе состояния
//            when {
//                // Если данные загружаются - показываем индикатор
//                isLoading -> {
//                    CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center) // Выравнивание по центру
//                    )
//                }
//                // Если курсы не найдены - показываем сообщение
//                courses.isEmpty() -> {
//                    Text(
//                        text = if (searchText.isNotEmpty())
//                            "Курсы по запросу не найдены" // Сообщение при поиске
//                        else
//                            "Курсы не найдены", // Сообщение если список пустой
//                        modifier = Modifier.align(Alignment.Center), // Выравнивание по центру
//                        style = MaterialTheme.typography.bodyMedium, // Стиль текста из темы
//                        color = MaterialTheme.colorScheme.onSurfaceVariant // Цвет из темы
//                    )
//                }
//                // Если есть курсы - показываем список
//                else -> {
//                    CoursesList(
//                        courses = courses, // Передача списка курсов
//                        onFavoriteClick = { course ->
//                            viewModel.toggleFavorite(course) // Обработчик клика на избранное
//                        },
//                        onCourseClick = onCourseClick, // Обработчик клика на карточку курса
//                        onNavigateToFavorites = onNavigateToFavorites, // Передача функции перехода в избранное
//                        onCoursePurchase = onCoursePurchase, // Передача callback для обработки покупки
//                        modifier = Modifier.fillMaxSize() // Занимает все доступное пространство
//                    )
//                }
//            }
//        }
//    }
//}
/// MARK: - Фрагмент главной страницы
/**
 * Фрагмент главной страницы со списком курсов, поиском и расширенной системой сортировки
 *
 * Проблема: после покупки курса не появляется уведомление snackbar и не обновляется количество курсов в профиле
 *
 * Решение: Добавляем SnackbarHost и передаем правильный callback для покупки курса
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFragment(
    viewModel: CourseViewModel = hiltViewModel(), // Автоматическое внедрение ViewModel через Hilt
    onCourseClick: (Course) -> Unit = {},
    onNavigateToFavorites: () -> Unit = {},
    onCoursePurchaseSuccess: () -> Unit = {}
) {
    // Все остальные состояния остаются без изменений
    // Локальное состояние для текста поиска (синхронизируется с ViewModel)
    var searchText by remember { mutableStateOf("") }

    val courses by viewModel.filteredCourses.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val searchState by viewModel.searchText.collectAsStateWithLifecycle()
    val currentSortCriteria by viewModel.sortCriteria.collectAsStateWithLifecycle()
    val currentSortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var selectedCourseForPurchase by remember { mutableStateOf<Course?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    //  Создаем userRepository как в AccountFragment
    val database by remember {
        mutableStateOf(AppDatabase.getInstance(context))
    }
    val userRepository by remember {
        mutableStateOf(UserRepository(database.userDao(), context))
    }

    /**
     * ИСПРАВЛЕНО: Добавлена логика увеличения счетчика купленных курсов
     */
    val handleCoursePurchase: suspend (Course) -> Unit = { course ->
        try {
            snackbarHostState.showSnackbar(
                message = "Обработка покупки курса '${course.title}'...",
                duration = SnackbarDuration.Short
            )

            delay(800)

            // ИСПРАВЛЕНО: Проверяем текущего пользователя и увеличиваем счетчик
            val currentUser = userRepository.getCurrentUser()
            if (currentUser != null) {
                // Увеличиваем счетчик купленных курсов в БД
                val purchaseSuccess = userRepository.handleCoursePurchase()

                if (purchaseSuccess) {
                    snackbarHostState.showSnackbar(
                        message = "Курс '${course.title}' успешно куплен!",
                        duration = SnackbarDuration.Short
                    )
                    // Запрашиваем обновление данных аккаунта
                    onCoursePurchaseSuccess()
                    Log.d("HomeFragment", "✅ Курс куплен: ${course.title}, счетчик обновлен")
                } else {
                    snackbarHostState.showSnackbar(
                        message = "Ошибка при обновлении счетчика курсов",
                        duration = SnackbarDuration.Short
                    )
                    Log.e("HomeFragment", "❌ Счетчик курсов не обновлен")
                }
            } else {
                snackbarHostState.showSnackbar(
                    message = "Ошибка: пользователь не авторизован",
                    duration = SnackbarDuration.Short
                )
                Log.e("HomeFragment", "❌ Покупка невозможна: пользователь не авторизован")
            }
        } catch (e: Exception) {
            snackbarHostState.showSnackbar(
                message = "Ошибка при покупке курса: ${e.message}",
                duration = SnackbarDuration.Short
            )
            Log.e("HomeFragment", "💥 Ошибка покупки курса", e)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadCourses()
    }

    LaunchedEffect(searchState) {
        searchText = searchState
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Строка поиска (без изменений)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                        viewModel.onSearchTextChange(it)
                    },
                    textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    decorationBox = { innerTextField ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Поиск",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Box {
                                if (searchText.isEmpty()) {
                                    Text(
                                        text = "поиск курсов...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                innerTextField()
                            }
                        }
                    }
                )
            }

            // Расширенная система сортировки (без изменений)
            SortingSection(
                selectedCriteria = currentSortCriteria,
                sortOrder = currentSortOrder,
                onCriteriaChanged = { criteria ->
                    viewModel.setSortCriteria(criteria)
                },
                onOrderChanged = { order ->
                    viewModel.setSortOrder(order)
                }
            )

            // Основной контент (без изменений)
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    courses.isEmpty() -> {
                        Text(
                            text = if (searchText.isNotEmpty())
                                "Курсы по запросу не найдены"
                            else
                                "Курсы не найдены",
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        CoursesList(
                            courses = courses,
                            onFavoriteClick = { course -> viewModel.toggleFavorite(course) },
                            onCourseClick = onCourseClick,
                            onNavigateToFavorites = onNavigateToFavorites,
                            onCoursePurchase = { course ->
                                selectedCourseForPurchase = course
                                showPaymentDialog = true
                            },
                            // ✅ ДОБАВЬТЕ ЭТУ СТРОКУ:
                            onCoursePurchaseSuccess = onCoursePurchaseSuccess,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }

    // Диалог оплаты (без изменений)
    if (showPaymentDialog && selectedCourseForPurchase != null) {
        PaymentDialog(
            course = selectedCourseForPurchase,
            onDismiss = {
                showPaymentDialog = false
                selectedCourseForPurchase = null
            },
            onPaymentComplete = {
                showPaymentDialog = false
                selectedCourseForPurchase?.let { course ->
                    scope.launch {
                        handleCoursePurchase(course)
                    }
                }
                selectedCourseForPurchase = null
            }
        )
    }
}

// MARK: - Компонент системы сортировки
/**
 * Компонент для расширенной системы сортировки курсов
 * Содержит две группы элементов управления:
 * 1. Критерии сортировки (радио-кнопки) - по дате, цене, названию, рейтингу
 * 2. Порядок сортировки - по возрастанию или убыванию
 * @param selectedCriteria - текущий выбранный критерий сортировки
 * @param sortOrder - текущий порядок сортировки
 * @param onCriteriaChanged - callback при изменении критерия сортировки
 * @param onOrderChanged - callback при изменении порядка сортировки
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortingSection(
    selectedCriteria: SortCriteria, // Явно указываем тип из ViewModel
    sortOrder: SortOrder, // Явно указываем тип из ViewModel
    onCriteriaChanged: (SortCriteria) -> Unit,
    onOrderChanged: (SortOrder) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(), // Занимает всю ширину
        verticalArrangement = Arrangement.spacedBy(2.dp) // Вертикальное расстояние между группами
    ) {
        // Заголовок секции сортировки
        Text(
            text = "Сортировка", // Текст заголовка
            style = MaterialTheme.typography.titleSmall, // Стиль текста из темы
            color = MaterialTheme.colorScheme.onSurfaceVariant // Цвет текста из темы
        )
        // Группа критериев сортировки (радио-кнопки)
        Row(
            modifier = Modifier.fillMaxWidth() // Занимает всю ширину
                .horizontalScroll(rememberScrollState()), // Добавляем горизонтальный скролл
            horizontalArrangement = Arrangement.spacedBy(8.dp) // Горизонтальное расстояние между элементами
        ) {
            // Кнопка сортировки по дате
            FilterChip(
                selected = selectedCriteria == SortCriteria.DATE, // Используем полный путь
                onClick = { onCriteriaChanged(SortCriteria.DATE) }, // Используем полный путь
                label = {
                    Text(
                        text = "По дате публикации", // Текст кнопки
                        style = MaterialTheme.typography.labelMedium // Стиль текста из темы
                    )
                },
                leadingIcon = if (selectedCriteria == SortCriteria.DATE) {
                    {
                        // Иконка галочки для выбранного состояния
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Выбрано", // Описание для accessibility
                            modifier = Modifier.size(FilterChipDefaults.IconSize) // Стандартный размер иконки
                        )
                    }
                } else null, // Без иконки в невыбранном состоянии
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, // Цвет фона выбранной кнопки
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer // Цвет текста выбранной кнопки
                )
            )
            // Кнопка сортировки по цене
            FilterChip(
                selected = selectedCriteria == SortCriteria.PRICE, // Используем полный путь
                onClick = { onCriteriaChanged(SortCriteria.PRICE) }, // Используем полный путь
                label = {
                    Text(
                        text = "По цене", // Текст кнопки
                        style = MaterialTheme.typography.labelMedium // Стиль текста из темы
                    )
                },
                leadingIcon = if (selectedCriteria == SortCriteria.PRICE) {
                    {
                        // Иконка галочки для выбранного состояния
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Выбрано", // Описание для accessibility
                            modifier = Modifier.size(FilterChipDefaults.IconSize) // Стандартный размер иконки
                        )
                    }
                } else null, // Без иконки в невыбранном состоянии
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, // Цвет фона выбранной кнопки
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer // Цвет текста выбранной кнопки
                )
            )
            // Кнопка сортировки по дате начала
            FilterChip(
                selected = selectedCriteria == SortCriteria.STARTDATE, // Используем полный путь
                onClick = { onCriteriaChanged(SortCriteria.STARTDATE) }, // Используем полный путь
                label = {
                    Text(
                        text = "По дате начала", // Текст кнопки
                        style = MaterialTheme.typography.labelMedium // Стиль текста из темы
                    )
                },
                leadingIcon = if (selectedCriteria == SortCriteria.STARTDATE) {
                    {
                        // Иконка галочки для выбранного состояния
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Выбрано", // Описание для accessibility
                            modifier = Modifier.size(FilterChipDefaults.IconSize) // Стандартный размер иконки
                        )
                    }
                } else null, // Без иконки в невыбранном состоянии
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, // Цвет фона выбранной кнопки
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer // Цвет текста выбранной кнопки
                )
            )
            // Кнопка сортировки по названию
            FilterChip(
                selected = selectedCriteria == SortCriteria.NAME, // Используем полный путь
                onClick = { onCriteriaChanged(SortCriteria.NAME) }, // Используем полный путь
                label = {
                    Text(
                        text = "По названию", // Текст кнопки
                        style = MaterialTheme.typography.labelMedium // Стиль текста из темы
                    )
                },
                leadingIcon = if (selectedCriteria == SortCriteria.NAME) {
                    {
                        // Иконка галочки для выбранного состояния
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Выбрано", // Описание для accessibility
                            modifier = Modifier.size(FilterChipDefaults.IconSize) // Стандартный размер иконки
                        )
                    }
                } else null, // Без иконки в невыбранном состоянии
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, // Цвет фона выбранной кнопки
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer // Цвет текста выбранной кнопки
                )
            )
            // Кнопка сортировки по рейтингу
            FilterChip(
                selected = selectedCriteria == SortCriteria.RATING, // Используем полный путь
                onClick = { onCriteriaChanged(SortCriteria.RATING) }, // Используем полный путь
                label = {
                    Text(
                        text = "По рейтингу", // Текст кнопки
                        style = MaterialTheme.typography.labelMedium // Стиль текста из темы
                    )
                },
                leadingIcon = if (selectedCriteria == SortCriteria.RATING) {
                    {
                        // Иконка галочки для выбранного состояния
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Выбрано", // Описание для accessibility
                            modifier = Modifier.size(FilterChipDefaults.IconSize) // Стандартный размер иконки
                        )
                    }
                } else null, // Без иконки в невыбранном состоянии
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer, // Цвет фона выбранной кнопки
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer // Цвет текста выбранной кнопки
                )
            )
        }
        // Группа порядка сортировки
        Row(
            modifier = Modifier.fillMaxWidth(), // Занимает всю ширину
            horizontalArrangement = Arrangement.spacedBy(8.dp) // Горизонтальное расстояние между элементами
        ) {
            // Кнопка сортировки по возрастанию
            FilterChip(
                selected = sortOrder == SortOrder.ASCENDING, // Используем полный путь
                onClick = { onOrderChanged(SortOrder.ASCENDING) }, // Используем полный путь
                label = {
                    Text(
                        text = "Возрастание", // Текст кнопки
                        style = MaterialTheme.typography.labelMedium // Стиль текста из темы
                    )
                },
                leadingIcon = if (sortOrder == SortOrder.ASCENDING) {
                    {
                        // Иконка стрелки вверх для возрастающего порядка
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "По возрастанию", // Описание для accessibility
                            modifier = Modifier.size(FilterChipDefaults.IconSize) // Стандартный размер иконки
                        )
                    }
                } else null, // Без иконки в невыбранном состоянии
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer, // Цвет фона выбранной кнопки
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer // Цвет текста выбранной кнопки
                )
            )
            // Кнопка сортировки по убыванию
            FilterChip(
                selected = sortOrder == SortOrder.DESCENDING, // Используем полный путь
                onClick = { onOrderChanged(SortOrder.DESCENDING) }, // Используем полный путь
                label = {
                    Text(
                        text = "Убывание", // Текст кнопки
                        style = MaterialTheme.typography.labelMedium // Стиль текста из темы
                    )
                },
                leadingIcon = if (sortOrder == SortOrder.DESCENDING) {
                    {
                        // Иконка стрелки вниз для убывающего порядка
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "По убыванию", // Описание для accessibility
                            modifier = Modifier.size(FilterChipDefaults.IconSize) // Стандартный размер иконки
                        )
                    }
                } else null, // Без иконки в невыбранном состоянии
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer, // Цвет фона выбранной кнопки
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer // Цвет текста выбранной кнопки
                )
            )
        }
    }
}

// MARK: - Фрагмент избранных курсов
/**
 * Фрагмент для отображения курсов, добавленных в избранное
 * @param viewModel - ViewModel для управления избранными курсами
 * @param onCourseClick - callback для навигации к деталям курса
 */
@Composable
fun FavoritesFragment(
    viewModel: FavoritesViewModel = hiltViewModel(),
    onCourseClick: (Course) -> Unit = {},
    onCoursePurchase: (Course) -> Unit = {},  // FIXED: добавлен обработчик покупки
) {
    var selectedCourseForPurchase by remember { mutableStateOf<Course?>(null) }

    // Получение состояния из ViewModel
    val favoriteCourses by viewModel.favoriteCourses.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    // Эффект для загрузки избранных курсов при запуске фрагмента
    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }

    // Контейнер фрагмента
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Выбор отображаемого контента на основе состояния
        when {
            // Если данные загружаются - индикатор загрузки
            isLoading -> {
                CircularProgressIndicator()
            }
            // Если нет избранных курсов - экран пустого состояния
            favoriteCourses.isEmpty() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Избранное",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Избранное",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Здесь будут ваши избранные курсы",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // Если есть избранные курсы - отображаем список
            else -> {
                CoursesList(
                    courses = favoriteCourses,
                    onFavoriteClick = { course -> viewModel.removeFromFavorites(course) },
                    onCourseClick = onCourseClick,
                    onNavigateToFavorites = null,
                    onCoursePurchase = { course ->
                        selectedCourseForPurchase = course

                    },
                    // ✅ ДОБАВЬТЕ ЭТУ СТРОКУ:
                    onCoursePurchaseSuccess = { /* Можно оставить пустым или добавить логику обновления */ },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }

        // Показать диалог оплаты, если выбран курс для покупки
        selectedCourseForPurchase?.let { course ->
            PaymentDialog(
                course = course,
                onDismiss = {
                    selectedCourseForPurchase = null
                },
                onPaymentComplete = {
                    // Здесь можно вызвать метод ViewModel для покупки курса
                    // viewModel.purchaseCourse(course.id)
                    selectedCourseForPurchase = null
                    // Показать уведомление об успешной покупке
                }

            )
        }
    }
}
//// ViewModel для доступа к UserRepository (добавить в тот же файл)
//@HiltViewModel
//class UserViewModel @Inject constructor(
//    val userRepository: UserRepository
//) : ViewModel()


// MARK: - Фрагмент аккаунта
/**
 * Фрагмент экрана аккаунта/профиля пользователя
 * Отображает профиль пользователя с возможностью редактирования данных
 * и управления фотографией профиля
 *
 *  добавлен механизм обновления данных после покупки курса
 *
 * @param shouldRefreshAccount - флаг, указывающий на необходимость обновления данных
 * @param onAccountRefreshed - callback для сброса флага обновления
 * @param onRefreshRequest - callback для запроса обновления данных из внешних компонентов
 *  * @param shouldRefreshAccount - флаг, указывающий на необходимость обновления данных
 *  * @param onAccountRefreshed - callback для сброса флага обновления
 *  * @param onRefreshRequest - callback для запроса обновления данных из внешних компонентов
 *
 */

@Composable
fun AccountFragment(
    shouldRefreshAccount: Boolean = false,
    onAccountRefreshed: () -> Unit,
    onRefreshRequest: () -> Unit // Callback для запроса обновления
) {
    val context = LocalContext.current
    Log.d("AccountFragment", "🎯 AccountFragment: Начало композиции")

    // Инициализация базы данных
    val database = remember {
        try {
            Log.d("AccountFragment", "📀 Инициализация базы данных")
            val db = AppDatabase.getInstance(context)
            Log.d("AccountFragment", "✅ База данных успешно инициализирована")
            db
        } catch (e: Exception) {
            Log.e("AccountFragment", "❌ Ошибка инициализации базы данных", e)
            null
        }
    }

    // Инициализация UserRepository
    val userRepository = remember(database) {
        if (database != null) {
            Log.d("AccountFragment", "👤 Создание UserRepository")
            UserRepository(
                userDao = database.userDao(),
                context = context
            )
        } else {
            Log.e("AccountFragment", "⚠️ UserRepository не создан - база данных null")
            null
        }
    }

    // Состояния для управления UI
    var currentUser by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var purchasedCourseCount by remember { mutableStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showPaymentDialog by remember { mutableStateOf(false) }

    /**
     * LaunchedEffect для загрузки пользователя при запуске фрагмента
     * ИСПРАВЛЕНО: добавлена перезагрузка при shouldRefreshAccount
     */
    LaunchedEffect(key1 = userRepository, key2 = shouldRefreshAccount) {
        if (userRepository == null) {
            Log.e("AccountFragment", "💥 UserRepository is null - пропускаем загрузку")
            errorMessage = "Ошибка инициализации базы данных"
            isLoading = false
            return@LaunchedEffect
        }

        try {
            isLoading = true
            Log.d("AccountFragment", "🔄 Начало загрузки пользователя")
            val user = withContext(Dispatchers.IO) {
                try {
                    Log.d("AccountFragment", "🌐 Dispatchers.IO: Вызов getCurrentUser()")
                    delay(100)
                    val result = userRepository.getCurrentUser()
                    Log.d("AccountFragment", "📨 getCurrentUser() вернул: $result")
                    result
                } catch (e: Exception) {
                    Log.e("AccountFragment", "💥 Ошибка в Dispatchers.IO", e)
                    null
                }
            }

            if (user != null) {
                Log.d("AccountFragment", "✅ Пользователь найден: ${user.email}")
                currentUser = user
                // Получаем актуальное количество купленных курсов
                val userProfile = withContext(Dispatchers.IO) {
                    userRepository.getCurrentUserProfile()
                }
                purchasedCourseCount = userProfile?.purchasedCourseNumber ?: 0
                Log.d("AccountFragment", "📊 Загружено количество курсов: $purchasedCourseCount")
                errorMessage = null
                // Сбрасываем флаг после успешной загрузки
                if (shouldRefreshAccount) {
                    onAccountRefreshed()
                    Log.d("AccountFragment", "🔄 Данные обновлены после покупки, флаг сброшен")
                }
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

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    Log.d("AccountFragment", "🎨 Отрисовка: Состояние загрузки")
                    LoadingState()
                }
                errorMessage != null -> {
                    Log.d("AccountFragment", "🎨 Отрисовка: Состояние ошибки - $errorMessage")
                    ErrorState(
                        errorMessage = errorMessage!!,
                        onRetry = {
                            Log.d("AccountFragment", "🔄 Пользователь нажал повторить")
                            isLoading = true
                            currentUser = null
                            errorMessage = null
                        }
                    )
                }
                currentUser != null -> {
                    Log.d("AccountFragment", "🎨 Отрисовка: Пользователь - ${currentUser!!.email}")
                    EnhancedUserProfileSection(
                        user = currentUser!!,
                        purchasedCourseCount = purchasedCourseCount,
                        userRepository = userRepository!!,
                        onUserUpdated = { updatedUser ->
                            currentUser = updatedUser
                        },
                        onShowPaymentDialog = { showPaymentDialog = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Log.d("AccountFragment", "🎨 Отрисовка: Стандартное состояние")
                    DefaultAccountSection(
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Форма оплаты для покупки
            if (showPaymentDialog) {
                PaymentDialog(
                    course = null,
                    onDismiss = { showPaymentDialog = false },
                    onPaymentComplete = {
                        showPaymentDialog = false
                        MainScope().launch {
                            try {
                                val success = withContext(Dispatchers.IO) {
                                    userRepository?.handleCoursePurchase() ?: false
                                }

                                if (success) {
                                    // Запрашиваем обновление данных через callback
                                    onRefreshRequest()
                                    Log.d("AccountFragment", "✅ Покупка успешна, запрошено обновление")

                                    snackbarHostState.showSnackbar(
                                        "Курс успешно куплен!",
                                        duration = SnackbarDuration.Short
                                    )
                                } else {
                                    Log.w("AccountFragment", "⚠️ Покупка не удалась")
                                    snackbarHostState.showSnackbar(
                                        "Ошибка при покупке курса",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            } catch (e: Exception) {
                                Log.e("AccountFragment", "❌ Ошибка покупки", e)
                                snackbarHostState.showSnackbar(
                                    "Ошибка: ${e.message}",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}
/**
 * Функция для форматирования номера телефона (простая версия)
 */
private fun formatPhoneNumberSimple(phone: String?): String {
    if (phone.isNullOrEmpty()) return ""
    val digits = phone.filter { it.isDigit() }
    return when {
        digits.length == 11 && digits.startsWith("7") -> {
            val part1 = digits.substring(1, 4)
            val part2 = digits.substring(4, 7)
            val part3 = digits.substring(7, 9)
            val part4 = digits.substring(9, 11)
            "+7 ($part1) $part2-$part3-$part4"
        }
        digits.length == 10 -> {
            val part1 = digits.substring(0, 3)
            val part2 = digits.substring(3, 6)
            val part3 = digits.substring(6, 8)
            val part4 = digits.substring(8, 10)
            "+7 ($part1) $part2-$part3-$part4"
        }
        else -> phone
    }
}

/**
 * Простое преобразование телефона без сложной логики смещений
 */
private class SimplePhoneTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }
        val formatted = buildAnnotatedString {
            if (digits.isNotEmpty()) {
                // Всегда начинаем с +7
                append("+7")
                // Добавляем пробел и открывающую скобку после 1 цифры
                if (digits.length >= 1) {
                    append(" (")
                    append(digits.take(3))
                }
                // Закрываем скобку после 3 цифр
                if (digits.length >= 4) {
                    append(") ")
                    append(digits.substring(3, 6))
                }
                // Добавляем первый дефис после 6 цифр
                if (digits.length >= 7) {
                    append("-")
                    append(digits.substring(6, 8))
                }
                // Добавляем второй дефис после 8 цифр
                if (digits.length >= 9) {
                    append("-")
                    append(digits.substring(8, 10))
                }
            }
        }
        // Простая логика смещений - всегда возвращаем конец строки
        return TransformedText(formatted, object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                // Простая реализация - возвращаем конец строки
                return formatted.length
            }
            override fun transformedToOriginal(offset: Int): Int {
                // Простая реализация - возвращаем конец исходного текста
                return digits.length
            }
        })
    }
}

/**
 * Расширенная секция профиля пользователя
 * Включает:
 * 1. Фото профиля с возможностью выбора из галереи
 * 2. Редактирование имени
 * 3. Редактирование телефона
 * 4. Редактирование информации о себе
 * 5. Отображение количества купленных курсов
 *
 * @param user объект пользователя для отображения
 * @param purchasedCourseCount количество купленных курсов
 * @param userRepository репозиторий для сохранения изменений
 * @param onUserUpdated callback при обновлении данных пользователя
 * @param onShowPaymentDialog callback для показа диалога оплаты
 * @param modifier модификатор для настройки внешнего вида
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnhancedUserProfileSection(
    user: User,
    purchasedCourseCount: Int,
    userRepository: UserRepository,
    onUserUpdated: (User) -> Unit,
    onShowPaymentDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ==================== СОСТОЯНИЯ ДЛЯ УПРАВЛЕНИЯ UI ====================
    // Состояния для редактирования имени
    var username by remember { mutableStateOf(user.fullname ?: "") }
    var isEditingName by remember { mutableStateOf(false) }
    var isSavingName by remember { mutableStateOf(false) }
    var saveNameMessage by remember { mutableStateOf<String?>(null) }
    // Состояния для редактирования телефона
    var phone by remember { mutableStateOf(user.phone ?: "") }
    var isEditingPhone by remember { mutableStateOf(false) }
    var isSavingPhone by remember { mutableStateOf(false) }
    var savePhoneMessage by remember { mutableStateOf<String?>(null) }
    // Состояния для редактирования информации о себе
    var aboutMe by remember { mutableStateOf(user.aboutMe ?: "") }
    var isEditingAboutMe by remember { mutableStateOf(false) }
    var isSavingAboutMe by remember { mutableStateOf(false) }
    var saveAboutMeMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    // Состояния для работы с фотографией профиля
    var showDeleteImageDialog by remember { mutableStateOf(false) }
    var isSavingImage by remember { mutableStateOf(false) }
    var saveImageMessage by remember { mutableStateOf<String?>(null) }
    // Bitmap фотографии профиля для отображения
    var profileBitmap by remember { mutableStateOf<Bitmap?>(null) }
    // Менеджер фокуса для управления клавиатурой
    val focusManager = LocalFocusManager.current

    // ==================== ЗАГРУЗКА ФОТО ПРОФИЛЯ ====================
    /**
     * Эффект для загрузки фотографии профиля при изменении пользователя
     */
    LaunchedEffect(user) {
        profileBitmap = userRepository.getProfileImageBitmap(user)
    }

    // ==================== LAUNCHER ДЛЯ ВЫБОРА ИЗОБРАЖЕНИЯ ====================
    /**
     * Launcher для выбора изображения из галереи
     * Использует стандартный контракт GetContent для выбора изображений
     */
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let { selectedUri ->
                handleSelectedImage(
                    uri = selectedUri,
                    user = user,
                    userRepository = userRepository,
                    onUserUpdated = onUserUpdated,
                    onSavingStart = { isSavingImage = true },
                    onSavingComplete = { success, message, newBitmap ->
                        isSavingImage = false
                        saveImageMessage = message
                        if (success) {
                            profileBitmap = newBitmap
                        }
                    }
                )
            }
        }
    )

    // Вертикальный скролл для всей секции
    val verticalScrollState = rememberScrollState()

    // ==================== ОСНОВНОЙ КОНТЕЙНЕР ====================
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(verticalScrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Карточка профиля с тенью
        ElevatedCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // ==================== СЕКЦИЯ ФОТО ПРОФИЛЯ ====================
                /**
                 * Компонент для отображения и управления фотографией профиля
                 * Пользователь может:
                 * 1. Нажать на фото для выбора нового
                 * 2. Нажать на иконку удаления для удаления текущего фото
                 */
                ProfileImageSection(
                    profileBitmap = profileBitmap,
                    isLoading = isSavingImage,
                    onImageClick = {
                        // Открываем выбор изображения
                        imagePicker.launch("image/*")
                    },
                    onDeleteImage = {
                        // Показываем диалог подтверждения удаления
                        showDeleteImageDialog = true
                    }
                )
                // Основная информация пользователя
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Аккаунт",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Вы вошли в систему",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                // Разделитель
                Surface(
                    modifier = Modifier
                        .width(250.dp)
                        .height(1.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ) {}
                // ==================== СЕКЦИЯ РЕДАКТИРОВАНИЯ ИМЕНИ ====================
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ваше имя",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isEditingName) {
                        // Режим редактирования имени
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Имя пользователя") },
                            placeholder = { Text("Введите ваше имя") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Имя"
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done,
                                keyboardType = KeyboardType.Text
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                }
                            ),
                            modifier = Modifier.width(240.dp)
                        )
                        // Кнопки сохранения/отмены для имени
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    isEditingName = false
                                    username = user.fullname ?: "" // Сброс к исходному значению
                                    focusManager.clearFocus()
                                },
                                enabled = !isSavingName
                            ) {
                                Text("Отмена")
                            }
                            Button(
                                onClick = {
                                    isSavingName = true
                                    saveNameMessage = null
                                    focusManager.clearFocus()
                                    // Сохраняем имя пользователя
                                    MainScope().launch {
                                        try {
                                            val success = withContext(Dispatchers.IO) {
                                                userRepository.updateUsername(user, username)
                                            }
                                            if (success) {
                                                saveNameMessage = "Имя сохранено!"
                                                val updatedUser = user.copy(fullname = username)
                                                onUserUpdated(updatedUser)
                                                isEditingName = false
                                            } else {
                                                saveNameMessage = "Ошибка сохранения имени"
                                            }
                                        } catch (e: Exception) {
                                            saveNameMessage = "Ошибка: ${e.message}"
                                        } finally {
                                            isSavingName = false
                                        }
                                    }
                                },
                                enabled = !isSavingName && username.isNotBlank()
                            ) {
                                if (isSavingName) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Save,
                                        contentDescription = "Сохранить имя",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text("Сохранить", modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    } else {
                        // Режим просмотра имени
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isEditingName = true
                                    isEditingPhone = false
                                    isEditingAboutMe = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (user.fullname.isNullOrEmpty()) {
                                    Text(
                                        text = "Добавить имя",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Нажмите чтобы добавить",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                } else {
                                    Text(
                                        text = user.fullname!!,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Редактировать имя",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                    // Сообщение о сохранении имени
                    saveNameMessage?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (message.contains("Ошибка")) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                // ==================== СЕКЦИЯ ТЕЛЕФОНА ====================
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ваш телефон",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isEditingPhone) {
                        // Режим редактирования телефона
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { newPhone ->
                                // Фильтруем ввод, оставляя только цифры
                                phone = newPhone.filter { it.isDigit() }
                                phone = phone.take(10) // ТОЛЬКО 10 ЦИФР!
                            },
                            label = { Text("Номер телефона") },
                            placeholder = { Text("79991234567") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = "Телефон"
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                }
                            ),

                            // visualTransformation = SimplePhoneTransformation(),
                            modifier = Modifier.width(240.dp)
                        )
                        // Кнопки сохранения/отмены для телефона
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    isEditingPhone = false
                                    phone = user.phone ?: "" // Сброс к исходному значению
                                    focusManager.clearFocus()
                                },
                                enabled = !isSavingPhone
                            ) {
                                Text("Отмена")
                            }
                            Button(
                                onClick = {
                                    isSavingPhone = true
                                    savePhoneMessage = null
                                    focusManager.clearFocus()
                                    // Сохраняем телефон пользователя
                                    MainScope().launch {
                                        try {
                                            val success = withContext(Dispatchers.IO) {
                                                userRepository.updatePhone(user, phone)
                                            }
                                            if (success) {
                                                savePhoneMessage = "Телефон сохранен!"
                                                val updatedUser = user.copy(phone = phone)
                                                onUserUpdated(updatedUser)
                                                isEditingPhone = false
                                            } else {
                                                savePhoneMessage = "Ошибка сохранения телефона"
                                            }
                                        } catch (e: Exception) {
                                            savePhoneMessage = "Ошибка: ${e.message}"
                                        } finally {
                                            isSavingPhone = false
                                        }
                                    }
                                },
                                enabled = !isSavingPhone && phone.isNotBlank() && phone.length == 10
                            ) {
                                if (isSavingPhone) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Save,
                                        contentDescription = "Сохранить телефон",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text("Сохранить", modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    } else {
                        // Режим просмотра телефона
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isEditingPhone = true
                                    isEditingName = false
                                    isEditingAboutMe = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (user.phone.isNullOrEmpty()) {
                                    Text(
                                        text = "Добавить телефон",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Нажмите чтобы добавить",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                } else {
                                    Text(
                                        text = formatPhoneNumberSimple(user.phone),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Редактировать телефон",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                    // Сообщение о сохранении телефона
                    savePhoneMessage?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (message.contains("Ошибка")) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                    // Подсказка о формате телефона
                    if (isEditingPhone) {
                        Text(
                            text = "Введите 10 или 11 цифр (с кодом страны)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (phone.length == 10) MaterialTheme.colorScheme.primary
                            else if (phone.length > 10) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
                // Разделитель
                Surface(
                    modifier = Modifier
                        .width(250.dp)
                        .height(1.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ) {}
                // ==================== СЕКЦИЯ "ИНФОРМАЦИЯ О СЕБЕ" ====================
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Информация о себе",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isEditingAboutMe) {
                        // Режим редактирования информации о себе
                        Card(
                            modifier = Modifier
                                .width(280.dp)
                                .height(150.dp), // Минимум 3 строки (примерно 150dp)
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            // Кастомное многострочное поле ввода с прокруткой
                            BasicTextField(
                                value = aboutMe,
                                onValueChange = { aboutMe = it },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                                    .verticalScroll(rememberScrollState()),
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = MaterialTheme.typography.bodyMedium.fontSize
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Done,
                                    keyboardType = KeyboardType.Text
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                    }
                                ),
                                maxLines = Int.MAX_VALUE, // Многострочный ввод
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (aboutMe.isEmpty()) {
                                            Text(
                                                text = "Расскажите о себе, своих интересах, опыте...",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                        // Счетчик символов
                        Text(
                            text = "${aboutMe.length}/1000 символов",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (aboutMe.length > 1000) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        // Кнопки сохранения/отмены для информации о себе
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    isEditingAboutMe = false
                                    aboutMe = user.aboutMe ?: "" // Сброс к исходному значению
                                    focusManager.clearFocus()
                                },
                                enabled = !isSavingAboutMe
                            ) {
                                Text("Отмена")
                            }
                            Button(
                                onClick = {
                                    if (aboutMe.length > 1000) {
                                        saveAboutMeMessage = "Превышен лимит 1000 символов"
                                        return@Button
                                    }
                                    isSavingAboutMe = true
                                    saveAboutMeMessage = null
                                    focusManager.clearFocus()
                                    // Сохраняем информацию о себе
                                    MainScope().launch {
                                        try {
                                            val success = withContext(Dispatchers.IO) {
                                                userRepository.updateAboutMe(user, aboutMe)
                                            }
                                            if (success) {
                                                saveAboutMeMessage = "Информация сохранена!"
                                                val updatedUser = user.copy(aboutMe = aboutMe)
                                                onUserUpdated(updatedUser)
                                                isEditingAboutMe = false
                                            } else {
                                                saveAboutMeMessage = "Ошибка сохранения"
                                            }
                                        } catch (e: Exception) {
                                            saveAboutMeMessage = "Ошибка: ${e.message}"
                                        } finally {
                                            isSavingAboutMe = false
                                        }
                                    }
                                },
                                enabled = !isSavingAboutMe && aboutMe != (user.aboutMe ?: "")
                            ) {
                                if (isSavingAboutMe) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Save,
                                        contentDescription = "Сохранить информацию",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text("Сохранить", modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    } else {
                        // Режим просмотра информации о себе
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp) // Фиксированная высота для консистентности
                                .clickable {
                                    isEditingAboutMe = true
                                    isEditingName = false
                                    isEditingPhone = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    if (user.aboutMe.isNullOrEmpty()) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Добавить информацию",
                                                modifier = Modifier.size(32.dp),
                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "Добавить информацию о себе",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = "Нажмите чтобы добавить",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        val scrollState = rememberScrollState()
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(scrollState)
                                        ) {
                                            Text(
                                                text = user.aboutMe!!,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                // Индикатор редактирования
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Редактировать информацию",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                    // Сообщение о сохранении информации о себе
                    saveAboutMeMessage?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (message.contains("Ошибка")) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
                // Разделитель
                Surface(
                    modifier = Modifier
                        .width(250.dp)
                        .height(1.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ) {}
                // ==================== ДОПОЛНИТЕЛЬНАЯ ИНФОРМАЦИЯ ====================
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ID пользователя: ${user.id}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    // Показываем счетчик купленных курсов - ТЕПЕРЬ ОТОБРАЖАЕТСЯ КОРРЕКТНО
                    Text(
                        text = "Куплено курсов: $purchasedCourseCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Зарегистрирован: ${formatDate(user.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                // Кнопка для тестирования покупки
//                Button(
//                    onClick = onShowPaymentDialog,
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    Text("Тестировать покупку курса")
//                }
            }
        }
    }
    // ==================== ДИАЛОГ УДАЛЕНИЯ ФОТО ====================
    if (showDeleteImageDialog) {
        DeleteProfileImageDialog(
            onDismiss = { showDeleteImageDialog = false },
            onConfirm = {
                showDeleteImageDialog = false
                // Удаляем фотографию профиля
                MainScope().launch {
                    isSavingImage = true
                    try {
                        val success = userRepository.removeProfileImage(user)
                        if (success) {
                            saveImageMessage = "Фотография удалена"
                            profileBitmap = null
                            val updatedUser = user.copy(profileImageUri = null)
                            onUserUpdated(updatedUser)
                        } else {
                            saveImageMessage = "Ошибка удаления фотографии"
                        }
                    } catch (e: Exception) {
                        saveImageMessage = "Ошибка: ${e.message}"
                    } finally {
                        isSavingImage = false
                    }
                }
            }
        )
    }
    // ==================== СООБЩЕНИЯ О СОХРАНЕНИИ ФОТО ====================
    saveImageMessage?.let { message ->
        LaunchedEffect(message) {
            delay(3000)
            saveImageMessage = null
        }
    }
}

// MARK: - Компонент списка курсов
/**
 * Composable компонент для отображения списка курсов
 * Использует LazyColumn для эффективного отображения больших списков
 * @param courses - список курсов для отображения
 * @param onFavoriteClick - callback при клике на иконку избранного
 * @param onCourseClick - callback при клике на карточку курса
 * @param onNavigateToFavorites - callback для перехода в избранное
 * @param onCoursePurchase - callback для обработки покупки курса
 * @param modifier - модификатор для настройки внешнего вида
 */
//@Composable
//fun CoursesList(
//    courses: List<Course>, // Список курсов для отображения
//    onFavoriteClick: (Course) -> Unit, // Функция для обработки добавления/удаления из избранного
//    onCourseClick: (Course) -> Unit, // Функция для обработки перехода к деталям курса
//    onNavigateToFavorites: (() -> Unit)? = null, // Callback для перехода в избранное (может быть null)
//    onCoursePurchase: (suspend () -> Unit)? = null, // Callback для обработки покупки курса
//    modifier: Modifier = Modifier // Модификатор с значением по умолчанию
//)

//{
//    // LazyColumn для эффективного отображения списка (рендерит только видимые элементы)
//    LazyColumn(
//        modifier = modifier, // Применение переданного модификатора
//        verticalArrangement = Arrangement.spacedBy(8.dp) // Вертикальное расстояние между элементами
//    ) {
//        // Создание элементов списка из переданного массива курсов
//        items(courses) { course ->
//            // Отображение карточки курса для каждого элемента списка
//            CourseCard(
//                course = course, // Данные курса
//                onFavoriteClick = onFavoriteClick, // Обработчик избранного
//                onCourseClick = onCourseClick, // Обработчик клика на карточку
//                onNavigateToFavorites = onNavigateToFavorites, // Передача callback перехода в избранное
//                onCoursePurchase = onCoursePurchase // Передача callback для покупки
//            )
//        }
//    }
//}

@Composable
fun CoursesList(
    courses: List<Course>,
    onFavoriteClick: (Course) -> Unit,
    onCourseClick: (Course) -> Unit = {},
    onNavigateToFavorites: (() -> Unit)? = null,
    onCoursePurchase: (Course) -> Unit, // Для открытия диалога
    onCoursePurchaseSuccess: () -> Unit, // ← ДОБАВЬТЕ ЭТОТ ПАРАМЕТР
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(courses) { course ->
            CourseCard(
                course = course,
                onFavoriteClick = onFavoriteClick,
                onCourseClick = onCourseClick,
                onNavigateToFavorites = onNavigateToFavorites,
                // передаём колбэк успеха БЕЗ обёртки
                onCoursePurchaseSuccess = onCoursePurchaseSuccess,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Компонент для отображения формы оплаты банковской картой
 * @param onDismiss - callback для закрытия диалога
 * @param onPaymentComplete - callback при успешной оплате
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentDialog(
    course: Course?, //  информация о курсе
    onDismiss: () -> Unit,
    onPaymentComplete: () -> Unit
) {
    // Состояния для полей формы оплаты
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var csvCode by remember { mutableStateOf("") }
    // Состояние загрузки
    var isLoading by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = {
        if (!isLoading) onDismiss()
    }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Оплата курса",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                // Поле для номера карты (16 цифр)
                Text(
                    text = "Номер карты",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = cardNumber,
                    onValueChange = { newValue ->
                        // Ограничиваем ввод только цифрами и максимум 16 символов
                        if (newValue.all { it.isDigit() } && newValue.length <= 16) {
                            cardNumber = newValue
                        }
                    },
                    enabled = !isLoading, // Отключаем поле во время загрузки
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize
                    ),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (cardNumber.isEmpty()) {
                                Text(
                                    text = "0000 0000 0000 0000",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Строка с датой истечения и CSV кодом
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Поле для срока действия карты
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Срок действия",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BasicTextField(
                            value = expiryDate,
                            onValueChange = { newValue ->
                                // Формат MM/YY, максимум 5 символов
                                if (newValue.length <= 5) {
                                    // Автоматически добавляем слэш после 2 цифр
                                    val formatted = if (newValue.length == 2 && !newValue.contains('/')) {
                                        newValue + "/"
                                    } else {
                                        newValue
                                    }
                                    expiryDate = formatted.filter { it.isDigit() || it == '/' }.take(5)
                                }
                            },
                            enabled = !isLoading, // Отключаем поле во время загрузки
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(16.dp),
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = MaterialTheme.typography.bodyLarge.fontSize
                            ),
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Number
                            ),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (expiryDate.isEmpty()) {
                                        Text(
                                            text = "MM/YY",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                    // Поле для CSV кода
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "CSV",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BasicTextField(
                            value = csvCode,
                            onValueChange = { newValue ->
                                // Только 3 цифры
                                if (newValue.all { it.isDigit() } && newValue.length <= 3) {
                                    csvCode = newValue
                                }
                            },
                            enabled = !isLoading, // Отключаем поле во время загрузки
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(16.dp),
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = MaterialTheme.typography.bodyLarge.fontSize
                            ),
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Number
                            ),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (csvCode.isEmpty()) {
                                        Text(
                                            text = "000",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                // Кнопки действий
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (!isLoading) onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        enabled = !isLoading
                    ) {
                        Text(
                            text = "Отмена",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            if (cardNumber.length == 16 && expiryDate.length >= 4 && csvCode.length == 3) {
                                isLoading = true
                                // Имитация обработки платежа
                                MainScope().launch {
                                    delay(1500) // Имитация задержки сети
                                    withContext(Dispatchers.Main) {
                                        isLoading = false
                                        onPaymentComplete()
                                        onDismiss()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        enabled = cardNumber.length == 16 &&
                                expiryDate.length >= 4 &&
                                csvCode.length == 3 &&
                                !isLoading
                    ) {
                        if (isLoading) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Обработка...",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        } else {
                            Text(
                                text = "Оплатить",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// MARK: - Компонент карточки курса
/**
 * Composable компонент карточки курса
 * Отображает основную информацию о курсе в компактном формате
 * Содержит ДВЕ КНОПКИ ДЕЙСТВИЙ:
 * 1. "Перейти в избранное" - появляется только когда курс в избранном
 * 2. "Купить в 1 клик" - видна всегда для любого курса
 * @param course - данные курса для отображения
 * @param onFavoriteClick - callback при клике на иконку избранного
 * @param onCourseClick - callback при клике на карточку курса
 * @param onNavigateToFavorites - callback при клике на кнопку "Перейти в избранное"
 * @param onCoursePurchase - callback для обработки покупки курса
 * @param modifier - модификатор для настройки внешнего вида
 */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun CourseCard(
//    course: Course, // Данные курса
//    onFavoriteClick: (Course) -> Unit, // Обработчик клика на избранное (иконка сердца)
//    onCourseClick: (Course) -> Unit = {}, // Обработчик клика на карточку (значение по умолчанию - пустая функция)
//    onNavigateToFavorites: (() -> Unit)? = null, // Опциональный обработчик перехода в избранное (для кнопки)
//    onCoursePurchase: (suspend () -> Unit)? = null, // Callback для обработки покупки курса
//    modifier: Modifier = Modifier // Модификатор с значением по умолчанию
//) {

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseCard(
    course: Course,
    onFavoriteClick: (Course) -> Unit,
    onCourseClick: (Course) -> Unit = {},
    onNavigateToFavorites: (() -> Unit)? = null,
    onCoursePurchaseSuccess: () -> Unit = {}, // Callback для успешной покупки
    modifier: Modifier = Modifier
) {
    var showPaymentDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Создаем UserRepository для обновления счетчика купленных курсов
    val database by remember {
        mutableStateOf(AppDatabase.getInstance(context))
    }
    val userRepository by remember {
        mutableStateOf(UserRepository(database.userDao(), context))
    }

    // Диалог оплаты для карточки курса
    if (showPaymentDialog) {
        PaymentDialog(
            course = course,
            onDismiss = { showPaymentDialog = false },
            onPaymentComplete = {
                showPaymentDialog = false
                coroutineScope.launch {
                    try {
                        // Проверяем авторизацию пользователя
                        val currentUser = userRepository.getCurrentUserProfile()

                        if (currentUser != null) {
                            // Увеличиваем счетчик купленных курсов
                            val purchaseSuccess = userRepository.handleCoursePurchase()

                            if (purchaseSuccess) {
                                snackbarHostState.showSnackbar(
                                    message = "Курс '${course.title}' успешно куплен!",
                                    duration = SnackbarDuration.Short
                                )
                                // Запрашиваем обновление данных аккаунта
                                onCoursePurchaseSuccess()
                                Log.d("CourseCard", "✅ Курс куплен из карточки: ${course.title}")
                            } else {
                                snackbarHostState.showSnackbar(
                                    message = "Ошибка при обновлении счетчика курсов",
                                    duration = SnackbarDuration.Short
                                )
                                Log.e("CourseCard", "❌ Счетчик курсов не обновлен")
                            }
                        } else {
                            snackbarHostState.showSnackbar(
                                message = "Ошибка: пользователь не авторизован",
                                duration = SnackbarDuration.Short
                            )
                            Log.e("CourseCard", "❌ Покупка невозможна: пользователь не авторизован")
                        }
                    } catch (e: Exception) {
                        Log.e("CourseCard", "💥 Ошибка покупки курса", e)
                        snackbarHostState.showSnackbar(
                            message = "Ошибка при покупке курса: ${e.message}",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        )
    }

    // Определение состояния избранного
    val isFavorite = course.hasLike == true

    // Карточка Material3 с возможностью клика
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        onClick = { onCourseClick(course) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Верхняя строка: заголовок и рейтинг
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = course.title ?: "Название не указано",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Рейтинг",
                        tint = Color(0xFFFFA000),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = course.rate ?: "0.0",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Описание курса
            Text(
                text = course.text ?: "Описание отсутствует",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            // КНОПКА "КУПИТЬ В 1 КЛИК"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showPaymentDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Купить",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Купить в 1 клик",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            // Нижняя строка: цена, дата и кнопка избранного
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${course.price ?: "0"} ₽",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = course.startDate ?: "Дата не указана",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onFavoriteClick(course) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.Favorite,
                            contentDescription = if (isFavorite)
                                "Удалить из избранного"
                            else
                                "Добавить в избранное",
                            tint = if (isFavorite)
                                Color(0xFF4CAF50)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }

    // Snackbar для уведомлений (размещаем в Scaffold, а не внутри карточки)
    SnackbarHost(hostState = snackbarHostState)
}

// MARK: - Вспомогательные функции
/**
 * Форматирует timestamp в читаемую дату
 * Пример: 1672531200000 -> "01.01.2023"
 */
private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp)
    val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    return formatter.format(date)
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
        Button(
            onClick = onRetry
        ) {
            Text("Повторить попытку")
        }
        Text(
            text = "Проверьте подключение к базе данных",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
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
 * Компонент для отображения фотографии профиля
 * Показывает:
 * 1. Загруженную фотографию (если есть)
 * 2. Иконку по умолчанию (если нет фото)
 * 3. Кнопку удаления поверх фото (если есть фото)
 * 4. Иконку добавления фото (если нет фото)
 */
@Composable
private fun ProfileImageSection(
    profileBitmap: Bitmap?,
    isLoading: Boolean = false,
    onImageClick: () -> Unit,
    onDeleteImage: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(
                    enabled = !isLoading,
                    onClick = onImageClick
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                // Состояние загрузки - показываем индикатор
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                // Есть фотография - показываем ее
                profileBitmap != null -> {
                    val imageBitmap = remember(profileBitmap) {
                        profileBitmap.asImageBitmap()
                    }
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "Фото профиля",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Кнопка удаления поверх фото
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                    ) {
                        IconButton(
                            onClick = onDeleteImage,
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.5f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Удалить фото",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                // Нет фотографии - показываем иконку по умолчанию
                else -> {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Добавить фото",
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    // Индикатор добавления фото
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Добавить фото",
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    CircleShape
                                )
                                .padding(6.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }
        // Текст под фото
        Text(
            text = if (profileBitmap != null) "Изменить фото" else "Добавить фото",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Диалог подтверждения удаления фотографии профиля
 * Запрашивает подтверждение у пользователя перед удалением
 */
@Composable
private fun DeleteProfileImageDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Удалить фотографию?",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = "Вы уверены, что хотите удалить фотографию профиля?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Удалить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

/**
 * Обрабатывает выбранное изображение из галереи
 * Сохраняет изображение в файловую систему и обновляет пользователя
 */
private fun handleSelectedImage(
    uri: Uri,
    user: User,
    userRepository: UserRepository,
    onUserUpdated: (User) -> Unit,
    onSavingStart: () -> Unit,
    onSavingComplete: (Boolean, String, Bitmap?) -> Unit
) {
    onSavingStart()
    MainScope().launch {
        try {
            // Сохраняем изображение и получаем Bitmap
            val success = userRepository.updateProfileImage(user, uri)
            if (success) {
                // Получаем обновленного пользователя с новым URI
                val updatedUser = userRepository.getCurrentUser()
                if (updatedUser != null) {
                    // Получаем Bitmap для отображения
                    val bitmap = userRepository.getProfileImageBitmap(updatedUser)
                    onUserUpdated(updatedUser)
                    onSavingComplete(true, "Фотография сохранена!", bitmap)
                } else {
                    onSavingComplete(false, "Ошибка обновления пользователя", null)
                }
            } else {
                onSavingComplete(false, "Ошибка сохранения фотографии", null)
            }
        } catch (e: Exception) {
            onSavingComplete(false, "Ошибка: ${e.message}", null)
        }
    }
}

// MARK: - Preview компонентов
/**
 * Preview для главного экрана - отображается в Android Studio Design Tools
 */
@Preview(showBackground = true) // Отображение фона в preview
@Composable
fun DefaultPreview() {
    AplicationCourseTheme {
        // ИСПРАВЛЕНО: добавлены все обязательные параметры с заглушками
        MainScreen(
            onCourseClick = { /* Пустой обработчик для preview */ },
            onRefreshAccount = { /* Заглушка для обновления аккаунта */ },
            shouldRefreshAccount = false, // Значение по умолчанию для preview
            onAccountRefreshed = { /* Заглушка для сброса флага */ }
        )
    }
}

/**
 * Preview для фрагмента главной страницы
 */
@Preview(showBackground = true)
@Composable
fun HomeFragmentPreview() {
    AplicationCourseTheme {
        HomeFragment() // Preview фрагмента главной страницы
    }
}

/**
 * Preview для карточки курса В ИЗБРАННОМ (показывает обе кнопки)
 */
@Preview(showBackground = true)
@Composable
fun CourseCardFavoritePreview() {
    AplicationCourseTheme {
        // Preview карточки курса с тестовыми данными (курс в избранном)
        CourseCard(
            course = Course(
                id = 1,
                title = "Java-разработчик с нуля",
                text = "Освойте backend-разработку и программирование на Java, фреймворки Spring и Hibernate, научитесь создавать современные веб-приложения",
                price = "999",
                rate = "4.5",
                startDate = "22 Мая 2024",
                hasLike = true, // Курс в избранном - показывается кнопка "Перейти в избранное"
                publishDate = "2024-05-20",
                description = "",
                duration = 0,
                instructor = "",
                isActive = true
            ),
            onFavoriteClick = {}, // Пустой обработчик для preview
            onCourseClick = {}, // Пустой обработчик для preview
            onNavigateToFavorites = {}, // Пустой обработчик для preview
            onCoursePurchaseSuccess = {} // ИСПРАВЛЕНО: правильное имя параметра
        )
    }
}

/**
 * Preview для карточки курса НЕ В ИЗБРАННОМ (показывает только кнопку покупки)
 */
@Preview(showBackground = true)
@Composable
fun CourseCardNotFavoritePreview() {
    AplicationCourseTheme {
        // Preview карточки курса с тестовыми данными (курс НЕ в избранном)
            CourseCard(
                course = Course(
                    id = 1,
                    title = "Java-разработчик с нуля",
                    text = "Освойте backend-разработку и программирование на Java, фреймворки Spring и Hibernate, научитесь создавать современные веб-приложения",
                    price = "999",
                    rate = "4.5",
                    startDate = "22 Мая 2024",
                    hasLike = true, // Курс в избранном - показывается кнопка "Перейти в избранное"
                    publishDate = "2024-05-20",
                    description = "",
                    duration = 0,
                    instructor = "",
                    isActive = true
                ),
                onFavoriteClick = {}, // Пустой обработчик для preview
                onCourseClick = {}, // Пустой обработчик для preview
                onNavigateToFavorites = {}, // Пустой обработчик для preview
                onCoursePurchaseSuccess = {} // ИСПРАВЛЕНО: правильное имя параметра
            )
    }
}

/**
 * Preview для компонента сортировки
 */
@Preview(showBackground = true)
@Composable
fun SortingSectionPreview() {
    AplicationCourseTheme {
        // Preview компонента сортировки с тестовыми состояниями
        SortingSection(
            selectedCriteria = SortCriteria.DATE, // Критерий по дате
            sortOrder = SortOrder.DESCENDING, // Порядок по убыванию
            onCriteriaChanged = {}, // Пустой обработчик
            onOrderChanged = {} // Пустой обработчик
        )
    }
}

/**
 * Preview для фрагмента аккаунта
 */
@Preview(showBackground = true)
@Composable
fun AccountFragmentPreview() {
    AplicationCourseTheme {
        // Передаем заглушки для всех обязательных параметров
        AccountFragment(
            shouldRefreshAccount = false, // Значение по умолчанию для preview
            onAccountRefreshed = {
                // Пустая реализация для preview
                // В реальном приложении этот callback сбрасывает флаг обновления
            },
            onRefreshRequest = {
                // Пустая реализация для preview
                // В реальном приложении этот callback запрашивает обновление данных
            }
        )
    }
}

/**
 * Preview для расширенного профиля пользователя
 */
@Preview(showBackground = true)
@Composable
fun EnhancedUserProfileSectionPreview() {
    val context = LocalContext.current
    MaterialTheme {
        val mockUser = User(
            id = 1,
            email = "user@example.com",
            password = "password",
            fullname = "Иван Иванов",
            phone = "79991234567",
            aboutMe = "Я увлекаюсь программированием, изучаю Kotlin и Android разработку.",
            profileImageUri = null,
            isLoggedIn = true,
            createdAt = System.currentTimeMillis(),
            purchasedCourseNumber = 5 // Тестовое значение для счетчика курсов
        )
        EnhancedUserProfileSection(
            user = mockUser,
            purchasedCourseCount = mockUser.purchasedCourseNumber,
            userRepository = UserRepository(
                userDao = object : UserDao {
                    override suspend fun insertUser(user: User) {}
                    override suspend fun login(email: String, password: String): User? = null
                    override suspend fun getUserByEmail(email: String): User? = null
                    override suspend fun getLoggedInUser(): User? = mockUser
                    override suspend fun updateUser(user: User) {}
                    override suspend fun logoutAllUsers() {}
                    override suspend fun deleteAllUsers() {}
                    override suspend fun incrementPurchasedCourses(userId: Long) {}
                },
                context = context
            ),
            onUserUpdated = {},
            onShowPaymentDialog = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}