package com.example.aplicationcourse.ui.theme.fragments

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aplicationcourse.data.local.AppDatabase
import com.example.aplicationcourse.ui.theme.models.Course
import com.example.aplicationcourse.ui.theme.repository.UserRepository
import com.example.aplicationcourse.ui.viewmodel.CourseViewModel
import com.example.aplicationcourse.ui.viewmodel.FavoritesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.FilterChip
import androidx.compose.ui.graphics.SolidColor
import com.example.aplicationcourse.ui.viewmodel.SortCriteria
import com.example.aplicationcourse.ui.viewmodel.SortOrder

// ============================================================
// Data class Course (модель данных)
// ============================================================
/**
 * Модель данных курса.
 * Содержит всю информацию о курсе: идентификатор, название, описание, длительность,
 * преподаватель, активен ли курс, избранное, текст, цена, даты публикации и начала, рейтинг.
 */
data class Course(
    val id: Int?,
    val title: String?,
    val description: String? = "",
    val duration: Int?,
    val instructor: String?,
    val isActive: Boolean? = true,
    var hasLike: Boolean? = false,
    val text: String?,
    val price: String?,
    val publishDate: String?,
    val startDate: String?,
    val rate: String?,
)

// ============================================================
// Вспомогательные компоненты
// ============================================================

/**
 * Компонент для отображения строки с информацией (заголовок и значение).
 * Используется в деталях курса.
 *
 * @param title Заголовок (например, "Продолжительность")
 * @param value Значение (например, "40 часов")
 * @param modifier Модификатор для настройки внешнего вида
 */
@Composable
private fun InfoRow(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Компонент для отображения карточки курса в списке.
 * Содержит основную информацию о курсе и кнопки действий (избранное, покупка).
 *
 * @param course Объект курса
 * @param onFavoriteClick Обработчик нажатия на иконку избранного
 * @param onCourseClick Обработчик клика по карточке (переход к деталям)
 * @param onNavigateToFavorites Обработчик перехода в избранное (может быть null)
 * @param onCoursePurchase Обработчик покупки курса (передаёт курс)
 * @param modifier Модификатор
 */
@Composable
fun CourseCard(
    course: Course,
    onFavoriteClick: (Course) -> Unit,
    onCourseClick: (Course) -> Unit = {},
    onNavigateToFavorites: (() -> Unit)? = null,
    onCoursePurchase: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onCourseClick(course) },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Заголовок и цена
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = course.title ?: "Без названия",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${course.price ?: "0"} ₽",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Краткое описание (обрезаем до 2 строк)
            Text(
                text = course.text ?: "Описание отсутствует",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Рейтинг и продолжительность
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Рейтинг",
                        tint = Color(0xFFFFA000),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = course.rate ?: "0.0",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = "${course.duration ?: 0} ч",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Кнопки действий (избранное, переход в избранное, покупка)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Кнопка избранного
                IconButton(
                    onClick = { onFavoriteClick(course) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (course.hasLike == true) Color(0xFFE8F5E8) else Color.Transparent
                        )
                ) {
                    Icon(
                        imageVector = if (course.hasLike == true) Icons.Default.Favorite else Icons.Outlined.Favorite,
                        contentDescription = if (course.hasLike == true) "Удалить из избранного" else "Добавить в избранное",
                        tint = if (course.hasLike == true) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Кнопка перехода в избранное (если курс в избранном и передан обработчик)
                if (course.hasLike == true && onNavigateToFavorites != null) {
                    Button(
                        onClick = onNavigateToFavorites,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "В избранное",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Кнопка покупки (если передан обработчик)
                if (onCoursePurchase != null) {
                    Button(
                        onClick = onCoursePurchase,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "Купить",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Компонент для отображения секции сортировки (критерии и порядок).
 *
 * @param selectedCriteria Текущий выбранный критерий сортировки
 * @param sortOrder Текущий порядок сортировки (возрастание/убывание)
 * @param onCriteriaChanged Обработчик изменения критерия
 * @param onOrderChanged Обработчик изменения порядка
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortingSection(
    selectedCriteria: SortCriteria,
    sortOrder: SortOrder,
    onCriteriaChanged: (SortCriteria) -> Unit,
    onOrderChanged: (SortOrder) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Сортировать по:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Кнопки выбора критерия
            SortCriteria.values().forEach { criteria ->
                FilterChip(
                    selected = selectedCriteria == criteria,
                    onClick = { onCriteriaChanged(criteria) },
                    label = {
                        Text(
                            text = when (criteria) {
                                SortCriteria.PRICE -> "Цене"
                                SortCriteria.RATING -> "Рейтингу"
                                SortCriteria.DATE -> "Дате"
                                SortCriteria.NAME -> "Имя"
                                SortCriteria.STARTDATE -> "Дата"
                            }
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Кнопки порядка сортировки
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SortOrder.values().forEach { order ->
                FilterChip(
                    selected = sortOrder == order,
                    onClick = { onOrderChanged(order) },
                    label = {
                        Text(
                            text = when (order) {
                                SortOrder.ASCENDING -> "По возрастанию"
                                SortOrder.DESCENDING -> "По убыванию"
                            }
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ============================================================
// CoursesList — список курсов
// ============================================================

/**
 * Компонент для отображения списка курсов в виде LazyColumn.
 *
 * @param courses Список курсов
 * @param onFavoriteClick Обработчик нажатия на иконку избранного
 * @param onCourseClick Обработчик клика по карточке
 * @param onNavigateToFavorites Обработчик перехода в избранное (может быть null)
 * @param onCoursePurchase Обработчик покупки курса (принимает курс)
 * @param modifier Модификатор
 */
@Composable
fun CoursesList(
    courses: List<Course>,
    onFavoriteClick: (Course) -> Unit,
    onCourseClick: (Course) -> Unit = {},
    onNavigateToFavorites: (() -> Unit)? = null,
    onCoursePurchase: (Course) -> Unit,  // обязательный параметр (можно сделать необязательным, если нужно)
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
                onCoursePurchase = { onCoursePurchase(course) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ============================================================
// PaymentDialog — диалог оплаты (обновлённый)
// ============================================================

/**
 * Диалог оплаты курса банковской картой.
 * Содержит поля для ввода номера карты, срока действия и CSV-кода.
 * При успешной оплате вызывает onPaymentComplete с введёнными данными.
 *
 * @param course – покупаемый курс (для отображения информации)
 * @param onDismiss – колбэк при закрытии диалога без оплаты
 * @param onPaymentComplete – колбэк при успешной оплате, передаёт данные карты:
 *                           номер карты, срок действия (MM/YY), CSV-код
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDialog(
    course: Course,
    onDismiss: () -> Unit,
    onPaymentComplete: (cardNumber: String, expiryDate: String, csvCode: String) -> Unit
) {
    // Состояния для полей формы оплаты
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var csvCode by remember { mutableStateOf("") }
    // Состояние загрузки (имитация обработки платежа)
    var isLoading by remember { mutableStateOf(false) }

    // Для запуска корутин
    val scope = rememberCoroutineScope()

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
                // Заголовок диалога с названием курса и ценой
                Text(
                    text = "Оплата курса",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Отображаем название и цену курса
                Text(
                    text = course.title ?: "Курс",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Цена: ${course.price} ₽",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Поле "Номер карты"
                Text(
                    text = "Номер карты",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = cardNumber,
                    onValueChange = { newValue ->
                        // Разрешаем только цифры, максимум 16 символов
                        if (newValue.all { it.isDigit() } && newValue.length <= 16) {
                            cardNumber = newValue
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(8.dp)
                        )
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

                // Строка с датой истечения и CSV-кодом
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Поле "Срок действия"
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
                                if (newValue.length <= 5 && newValue.all { it.isDigit() || it == '/' }) {
                                    expiryDate = newValue
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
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

                    // Поле "CSV"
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
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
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
                    // Кнопка отмены
                    Button(
                        onClick = onDismiss,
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

                    // Кнопка оплаты
                    Button(
                        onClick = {
                            // Имитация обработки платежа
                            isLoading = true
                            scope.launch {
                                // Имитируем задержку сети
                                delay(1500)
                                // Вызываем колбэк с данными карты
                                onPaymentComplete(cardNumber, expiryDate, csvCode)
                                isLoading = false
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        enabled = !isLoading &&
                                cardNumber.length == 16 &&
                                expiryDate.isNotEmpty() &&
                                csvCode.length == 3
                    ) {
                        if (isLoading) {
                            Text(
                                text = "Обработка...",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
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

// ============================================================
// Функция отправки email с деталями покупки
// ============================================================

/**
 * Функция для отправки email с деталями покупки.
 * Использует Intent.ACTION_SEND для выбора почтового клиента.
 *
 * @param context Контекст для запуска Intent
 * @param recipientEmail Адрес получателя
 * @param course Объект курса
 * @param cardNumber Номер карты (первые 6 и последние 4 цифры будут скрыты)
 * @param expiryDate Срок действия карты
 * @param csvCode CSV-код (будет скрыт)
 */
fun sendPurchaseEmail(
    context: android.content.Context,
    recipientEmail: String,
    course: Course,
    cardNumber: String,
    expiryDate: String,
    csvCode: String
) {
    // Маскируем номер карты: показываем только первые 6 и последние 4 цифры
    val maskedCardNumber = if (cardNumber.length == 16) {
        cardNumber.substring(0, 6) + " ****** " + cardNumber.substring(12, 16)
    } else {
        "**** **** **** ${cardNumber.takeLast(4)}"
    }

    // Маскируем CSV
    val maskedCsv = "***"

    // Формируем текст письма
    val emailBody = buildString {
        append("✅ Новая покупка курса\n")
        append("━━━━━━━━━━━━━━━━━━━━━\n")
        append("📚 Курс: ${course.title ?: "Не указан"}\n")
        append("💰 Цена: ${course.price ?: "Не указана"} ₽\n")
        append("🆔 ID курса: ${course.id ?: "Не указан"}\n")
        append("\n💳 Данные карты:\n")
        append("   Номер: $maskedCardNumber\n")
        append("   Срок: $expiryDate\n")
        append("   CSV: $maskedCsv\n")
        append("\n🕐 Дата и время покупки: ${
            SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        }\n")
        append("━━━━━━━━━━━━━━━━━━━━━\n")
        append("Письмо сформировано автоматически.")
    }

    // Создаём Intent для отправки email
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "message/rfc822"
        putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
        putExtra(Intent.EXTRA_SUBJECT, "Покупка курса: ${course.title}")
        putExtra(Intent.EXTRA_TEXT, emailBody)
    }

    // Проверяем, есть ли приложение для обработки intent
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(Intent.createChooser(intent, "Отправить email через"))
    } else {
        Log.e("sendPurchaseEmail", "Нет приложения для отправки email")
        // Можно показать уведомление пользователю
    }
}

// ============================================================
// FeedbackDialog — диалог обратной связи (полная версия)
// ============================================================

/**
 * Диалог формы обратной связи.
 * Содержит три обязательных поля: ФИО, мобильный телефон, адрес.
 * Для каждого поля отображается обводка: бирюзовая, если поле заполнено, красная — если пустое.
 * Поле телефона автоматически очищается от префиксов 8 или +7, остаётся только 10 цифр.
 * Поле адреса отображается курсивом.
 *
 * @param onDismiss колбэк при закрытии диалога (например, нажатие «Отмена»)
 * @param onSubmit колбэк при успешной отправке формы
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedbackDialog(
    onDismiss: () -> Unit,
    onSubmit: () -> Unit
) {
    // Состояния для полей формы
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telegram by remember { mutableStateOf("") }

    // Состояние для отслеживания процесса отправки
    var isSending by remember { mutableStateOf(false) }

    // Snackbar для уведомлений
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Валидация email (простая проверка наличия @ и .)
    val isValidEmail = email.contains('@') && email.contains('.') && email.length > 5

    // Валидация Telegram (должен начинаться с @ и содержать хотя бы 1 символ после @)
    val isValidTelegram = telegram.startsWith("@") && telegram.length > 1

    // Цвет обводки: бирюзовый, если поле не пустое (и валидно для email/telegram), иначе красный
    val borderColorFullName = if (fullName.isNotBlank()) Color(0xFF40E0D0) else Color.Red
    val borderColorMobile = if (mobile.isNotBlank()) Color(0xFF40E0D0) else Color.Red
    val borderColorAddress = if (address.isNotBlank()) Color(0xFF40E0D0) else Color.Red
    val borderColorEmail = if (email.isNotBlank() && isValidEmail) Color(0xFF40E0D0) else Color.Red
    val borderColorTelegram = if (telegram.isNotBlank() && isValidTelegram) Color(0xFF40E0D0) else Color.Red

    // Email получателя (ЗАМЕНИТЕ НА ВАШ АДРЕС)
    val recipientEmail = "d4nilin.anat@yandex.ru" // ← ИЗМЕНИТЕ ЭТО!

    Dialog(onDismissRequest = onDismiss) {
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
                    .verticalScroll(rememberScrollState())
            ) {
                // Заголовок
                Text(
                    text = "Обратная связь",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Поле "ФИО"
                Text(
                    text = "ФИО *",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            color = borderColorFullName,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (fullName.isEmpty()) {
                                Text(
                                    text = "Введите ваше полное имя",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Поле "Мобильный телефон"
                Text(
                    text = "Мобильный телефон *",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = mobile,
                    onValueChange = { newValue ->
                        // Фильтруем ввод: оставляем только цифры
                        val digits = newValue.filter { it.isDigit() }
                        // Удаляем префикс 8 или 7 в начале
                        val cleaned = when {
                            digits.startsWith("8") && digits.length > 1 -> digits.substring(1)
                            digits.startsWith("7") && digits.length > 1 -> digits.substring(1)
                            else -> digits
                        }
                        // Ограничиваем длину 10 символами
                        if (cleaned.length <= 10) {
                            mobile = cleaned
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            color = borderColorMobile,
                            shape = RoundedCornerShape(8.dp)
                        )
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
                            if (mobile.isEmpty()) {
                                Text(
                                    text = "10 цифр, без 8 или +7",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Поле "Адрес"
                Text(
                    text = "Адрес *",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = address,
                    onValueChange = { address = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            color = borderColorAddress,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                        fontStyle = FontStyle.Italic // курсив для адреса
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (address.isEmpty()) {
                                Text(
                                    text = "Введите ваш адрес",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Поле "Email"
                Text(
                    text = "Email *",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            color = borderColorEmail,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize
                    ),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Email
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (email.isEmpty()) {
                                Text(
                                    text = "example@mail.com",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                // Подсказка о невалидном email
                if (email.isNotBlank() && !isValidEmail) {
                    Text(
                        text = "Введите корректный email адрес",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Поле "Telegram"
                Text(
                    text = "Telegram *",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = telegram,
                    onValueChange = { newValue ->
                        // Автоматически добавляем @ в начало, если его нет
                        val processed = if (newValue.isNotEmpty() && !newValue.startsWith("@")) {
                            "@$newValue"
                        } else {
                            newValue
                        }
                        // Ограничиваем длину (макс 32 символа для юзернейма в Telegram)
                        if (processed.length <= 32) {
                            telegram = processed
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            color = borderColorTelegram,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (telegram.isEmpty()) {
                                Text(
                                    text = "@username",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                // Подсказка о невалидном Telegram
                if (telegram.isNotBlank() && !isValidTelegram) {
                    Text(
                        text = "Telegram должен начинаться с @ и содержать имя пользователя",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Индикатор отправки
                if (isSending) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⏳ Отправка данных...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Кнопки: Отмена и Отправить
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Кнопка отмены
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        enabled = !isSending
                    ) {
                        Text(
                            text = "Отмена",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Кнопка отправки
                    Button(
                        onClick = {
                            scope.launch {
                                isSending = true

                                try {
                                    // Создаем JSON объект с данными формы
                                    val jsonData = JSONObject().apply {
                                        put("fullName", fullName)
                                        put("mobile", mobile)
                                        put("address", address)
                                        put("email", email)
                                        put("telegram", telegram)
                                        put("timestamp", System.currentTimeMillis())
                                        put("date", SimpleDateFormat(
                                            "yyyy-MM-dd HH:mm:ss",
                                            Locale.getDefault()
                                        ).format(Date()))
                                    }

                                    // Форматируем JSON с отступами для читаемости
                                    val prettyJson = jsonData.toString(4)

                                    // Логируем для отладки
                                    Log.d("FeedbackDialog", "Sending JSON: $prettyJson")

                                    // СОЗДАЕМ INTENT ДЛЯ ОТПРАВКИ EMAIL
                                    val intent = android.content.Intent(
                                        android.content.Intent.ACTION_SEND
                                    ).apply {
                                        type = "message/rfc822" // MIME тип для email
                                        putExtra(
                                            android.content.Intent.EXTRA_EMAIL,
                                            arrayOf(recipientEmail) // КОМУ (фиксированный адрес)
                                        )
                                        putExtra(
                                            android.content.Intent.EXTRA_SUBJECT,
                                            "📦 Новая заявка с формы обратной связи"
                                        )
                                        putExtra(
                                            android.content.Intent.EXTRA_TEXT,
                                            buildString {
                                                append("Получена новая заявка от пользователя\n\n")
                                                append("👤 ФИО: $fullName\n")
                                                append("📱 Телефон: $mobile\n")
                                                append("🏠 Адрес: $address\n")
                                                append("📧 Email: $email\n")
                                                append("✈️ Telegram: $telegram\n\n")
                                                append("📋 JSON данные:\n")
                                                append(prettyJson)
                                                append("\n\n---\n")
                                                append("Отправлено из приложения ${
                                                    SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date())
                                                }")
                                            }
                                        )
                                    }

                                    // Проверяем, есть ли приложение для обработки intent
                                    if (intent.resolveActivity(context.packageManager) != null) {
                                        context.startActivity(
                                            android.content.Intent.createChooser(
                                                intent,
                                                "Отправить заявку через email"
                                            )
                                        )

                                        // Показываем уведомление об успехе
                                        snackbarHostState.showSnackbar(
                                            "✅ Данные отправлены на $recipientEmail",
                                            duration = SnackbarDuration.Short
                                        )

                                        // Вызываем колбэк успешной отправки
                                        onSubmit()

                                        // Сбрасываем поля формы
                                        fullName = ""
                                        mobile = ""
                                        address = ""
                                        email = ""
                                        telegram = ""
                                    } else {
                                        // Если нет email-клиента, показываем ошибку
                                        snackbarHostState.showSnackbar(
                                            "❌ Не найдено приложение для отправки email",
                                            duration = SnackbarDuration.Long
                                        )
                                    }

                                } catch (e: Exception) {
                                    Log.e("FeedbackDialog", "Error sending email", e)
                                    snackbarHostState.showSnackbar(
                                        "❌ Ошибка: ${e.message}",
                                        duration = SnackbarDuration.Long
                                    )
                                } finally {
                                    isSending = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        enabled = !isSending &&
                                fullName.isNotBlank() &&
                                mobile.isNotBlank() &&
                                address.isNotBlank() &&
                                email.isNotBlank() && isValidEmail &&
                                telegram.isNotBlank() && isValidTelegram
                    ) {
                        Text(
                            text = if (isSending) "Отправка..." else "Отправить",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Snackbar для уведомлений
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

// ============================================================
// BottomActionButtonsSection — нижняя панель с кнопками
// ============================================================

/**
 * Компонент для отображения кнопок действий в нижней части экрана деталей курса.
 *
 * @param isFavorite Состояние избранного (true — курс в избранном)
 * @param onToggleFavorite Обработчик переключения избранного
 * @param onBuyClick Обработчик нажатия на кнопку "Купить"
 * @param onFeedbackClick Обработчик нажатия на кнопку "Обратная связь"
 * @param onNavigateToFavorites Обработчик перехода в избранное (может быть null)
 */
@Composable
private fun BottomActionButtonsSection(
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBuyClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onNavigateToFavorites: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // КНОПКА "КУПИТЬ В ОДИН КЛИК" - ВСЕГДА ВИДНА
        Button(
            onClick = onBuyClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = "Купить в один клик",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // КНОПКА "ОБРАТНАЯ СВЯЗЬ" - ВСЕГДА ВИДНА
        Button(
            onClick = onFeedbackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Text(
                text = "Обратная связь",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        // КНОПКА "ПЕРЕЙТИ В ИЗБРАННОЕ" - ПОЯВЛЯЕТСЯ ТОЛЬКО КОГДА КУРС В ИЗБРАННОМ
        if (isFavorite && onNavigateToFavorites != null) {
            Button(
                onClick = onNavigateToFavorites,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Избранное",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Перейти в избранное",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // КНОПКА ДОБАВЛЕНИЯ/УДАЛЕНИЯ ИЗ ИЗБРАННОГО - ВСЕГДА ВИДНА
        Button(
            onClick = onToggleFavorite,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFavorite) Color(0xFF4CAF50) else MaterialTheme.colorScheme.secondary
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.Favorite,
                    contentDescription = if (isFavorite) "В избранном" else "Добавить в избранное",
                    modifier = Modifier.size(20.dp),
                    tint = if (isFavorite) Color.White else MaterialTheme.colorScheme.onSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isFavorite) "В ИЗБРАННОМ" else "ДОБАВИТЬ В ИЗБРАННОЕ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isFavorite) Color.White else MaterialTheme.colorScheme.onSecondary
                )
            }
        }
    }
}

// ============================================================
// CourseDetails — экран детальной информации о курсе
// ============================================================

/**
 * Главный экран детальной информации о курсе.
 *
 * @param courseId идентификатор курса (может быть null, тогда показывается первый курс из списка)
 * @param onBackClick колбэк для возврата на предыдущий экран
 * @param onNavigateToFavorites колбэк для перехода в раздел избранного (может быть null)
 * @param onRefreshAccount колбэк для обновления данных аккаунта после покупки
 * @param viewModel ViewModel, предоставляющая данные о курсах (внедряется через Hilt)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetails(
    courseId: Int? = null,
    onBackClick: () -> Unit,
    onNavigateToFavorites: (() -> Unit)? = null,
    onRefreshAccount: () -> Unit = {},
    viewModel: CourseViewModel = hiltViewModel()
) {
    // Получаем список курсов из ViewModel
    val courses by viewModel.courses.collectAsStateWithLifecycle()

    // Находим нужный курс по ID или берём первый (для демонстрации)
    val course = remember(courses, courseId) {
        courses.find { it.id == courseId } ?: courses.firstOrNull()
    }

    // Локальное состояние для избранного (синхронизируется с ViewModel)
    var isFavorite by remember(course) {
        mutableStateOf(course?.hasLike ?: false)
    }

    // Состояние для отображения диалога оплаты
    var showPaymentDialog by remember { mutableStateOf(false) }

    // Состояние для отображения диалога обратной связи
    var showFeedbackDialog by remember { mutableStateOf(false) }

    // Snackbar для уведомлений
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Получаем экземпляр базы данных и репозитория пользователя
    val database by remember {
        mutableStateOf(AppDatabase.getInstance(context))
    }
    val userRepository by remember {
        mutableStateOf(UserRepository(database.userDao(), context))
    }

    // При изменении курса обновляем состояние избранного
    LaunchedEffect(course) {
        isFavorite = course?.hasLike ?: false
    }

    // Если курс не найден, показываем заглушку
    if (course == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Курс не найден",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    // Основная структура экрана с верхней панелью, нижней панелью и контентом
    Scaffold(
        topBar = {
            // Верхняя панель с кнопкой назад и кнопкой избранного
            TopAppBar(
                title = {
                    Text(
                        text = "Детали курса",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    // Кнопка избранного в верхней панели
                    IconButton(
                        onClick = {
                            isFavorite = !isFavorite
                            viewModel.toggleFavorite(course)
                            scope.launch {
                                val message = if (isFavorite) "Курс добавлен в избранное" else "Курс удален из избранного"
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isFavorite) Color(0xFFE8F5E8) else Color.Transparent
                                )
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.Favorite,
                                contentDescription = if (isFavorite) "Удалить из избранного" else "Добавить в избранное",
                                tint = if (isFavorite) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            // Нижняя панель с кнопками действий
            BottomActionButtonsSection(
                isFavorite = isFavorite,
                onToggleFavorite = {
                    isFavorite = !isFavorite
                    viewModel.toggleFavorite(course)
                    scope.launch {
                        val message = if (isFavorite) "Курс добавлен в избранное" else "Курс удален из избранного"
                        snackbarHostState.showSnackbar(message)
                    }
                },
                onBuyClick = { showPaymentDialog = true },
                onFeedbackClick = { showFeedbackDialog = true },
                onNavigateToFavorites = onNavigateToFavorites
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        // Основной контент с прокруткой
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Карточка с основной информацией о курсе
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = course.title ?: "Название не указано",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Рейтинг и цена в одной строке
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Рейтинг",
                                tint = Color(0xFFFFA000),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text(
                                text = course.rate ?: "0.0",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "/5.0",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${course.price} ₽",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Даты начала и публикации
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Дата начала",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = course.startDate ?: "Не указана",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Column {
                            Text(
                                text = "Дата публикации",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = course.publishDate ?: "Не указана",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Карточка с описанием курса
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Описание курса",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = course.text ?: "Описание отсутствует",
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Карточка с дополнительной информацией
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Дополнительная информация",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoRow(
                        title = "Продолжительность",
                        value = "${course.duration ?: 0} часов",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InfoRow(
                        title = "Преподаватель",
                        value = course.instructor ?: "Не указан",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InfoRow(
                        title = "Статус",
                        value = if (course.isActive == true) "Активный" else "Неактивный",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    InfoRow(
                        title = "ID курса",
                        value = course.id?.toString() ?: "Не указан",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Добавляем отступ внизу для компенсации нижней панели
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Диалог оплаты (показывается при showPaymentDialog = true)
    if (showPaymentDialog) {
        PaymentDialog(
            course = course,  // передаём курс
            onDismiss = { showPaymentDialog = false },
            onPaymentComplete = { cardNumber, expiryDate, csvCode ->
                showPaymentDialog = false
                scope.launch {
                    try {
                        val currentUser = withContext(Dispatchers.IO) {
                            userRepository.getCurrentUser()
                        }
                        if (currentUser != null) {
                            val purchaseSuccess = withContext(Dispatchers.IO) {
                                userRepository.handleCoursePurchase()
                            }
                            if (purchaseSuccess) {
                                snackbarHostState.showSnackbar(
                                    "Курс '${course.title}' успешно куплен!",
                                    duration = SnackbarDuration.Short
                                )
                                onRefreshAccount()

                                // ОТПРАВКА EMAIL С ДАННЫМИ ПОКУПКИ
                                sendPurchaseEmail(
                                    context = context,
                                    recipientEmail = "d4nilin.anat@yandex.ru",
                                    course = course,
                                    cardNumber = cardNumber,
                                    expiryDate = expiryDate,
                                    csvCode = csvCode
                                )

                                Log.d("CourseDetails", "✅ Курс куплен: ${course.title}")
                            } else {
                                snackbarHostState.showSnackbar(
                                    "Ошибка при обновлении счетчика курсов",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        } else {
                            snackbarHostState.showSnackbar(
                                "Ошибка: пользователь не авторизован",
                                duration = SnackbarDuration.Short
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("CourseDetails", "💥 Ошибка покупки курса", e)
                        snackbarHostState.showSnackbar(
                            "Ошибка при покупке курса: ${e.message}",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        )
    }

    // Диалог обратной связи (показывается при showFeedbackDialog = true)
    if (showFeedbackDialog) {
        FeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSubmit = {
                scope.launch {
                    snackbarHostState.showSnackbar("Форма обратной связи отправлена")
                }
                showFeedbackDialog = false
            }
        )
    }
}

// ============================================================
// HomeFragment — главный экран со списком курсов и поиском
// ============================================================

/**
 * Фрагмент главной страницы со списком курсов, поиском и расширенной системой сортировки
 *
 * @param viewModel - ViewModel для управления состоянием курсов
 * @param onCourseClick - callback для навигации к деталям курса
 * @param onNavigateToFavorites - callback для перехода в раздел избранного
 * @param onCoursePurchaseSuccess - callback для уведомления об успешной покупке (обновление профиля)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFragment(
    viewModel: CourseViewModel = hiltViewModel(),
    onCourseClick: (Course) -> Unit = {},
    onNavigateToFavorites: () -> Unit = {},
    onCoursePurchaseSuccess: () -> Unit = {}
) {
    // Локальное состояние для текста поиска
    var searchText by remember { mutableStateOf("") }

    // Получение состояния из ViewModel
    val courses by viewModel.filteredCourses.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val searchState by viewModel.searchText.collectAsStateWithLifecycle()
    val currentSortCriteria by viewModel.sortCriteria.collectAsStateWithLifecycle()
    val currentSortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

    // Добавляем SnackbarHost для показа уведомлений
    val snackbarHostState = remember { SnackbarHostState() }

    // Состояние для диалога оплаты
    var showPaymentDialog by remember { mutableStateOf(false) }
    var selectedCourseForPurchase by remember { mutableStateOf<Course?>(null) }

    // Для запуска корутин в обработчиках событий
    val scope = rememberCoroutineScope()

    /**
     * Функция для обработки покупки курса
     * Эта функция будет передана в CourseCard
     */
    val handleCoursePurchase: suspend (Course) -> Unit = { course ->
        try {
            // Имитация успешной покупки
            delay(1000) // Имитация сетевой задержки

            // Показываем Snackbar об успешной покупке
            snackbarHostState.showSnackbar(
                message = "Курс '${course.title}' успешно куплен!",
                duration = SnackbarDuration.Short
            )

            // Уведомляем родительский компонент об успешной покупке
            onCoursePurchaseSuccess()

            Log.d("HomeFragment", "✅ Курс куплен: ${course.title}")

        } catch (e: Exception) {
            // Показываем Snackbar об ошибке
            snackbarHostState.showSnackbar(
                message = "Ошибка при покупке курса",
                duration = SnackbarDuration.Short
            )
            Log.e("HomeFragment", "Ошибка покупки курса", e)
        }
    }

    // Эффект для загрузки курсов при первом запуске фрагмента
    LaunchedEffect(Unit) {
        viewModel.loadCourses()
    }

    // Эффект для синхронизации локального состояния поиска с состоянием ViewModel
    LaunchedEffect(searchState) {
        searchText = searchState
    }

    // Основной контейнер фрагмента с Snackbar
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
            // Строка поиска
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Кастомное поле ввода для поиска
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

            // Расширенная система сортировки
            SortingSection(
                selectedCriteria = currentSortCriteria, // Type mismatch: inferred type is com.example.aplicationcourse.ui.viewmodel.SortCriteria but com.example.aplicationcourse.ui.theme.fragments.SortCriteria was expected
                sortOrder = currentSortOrder,
                onCriteriaChanged = { criteria ->
                    viewModel.setSortCriteria(criteria)
                },
                onOrderChanged = { order ->
                    viewModel.setSortOrder(order)
                }
            )

            // Основной контент - список курсов или состояния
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
                            onFavoriteClick = { course ->
                                viewModel.toggleFavorite(course)
                            },
                            onCourseClick = onCourseClick,
                            onNavigateToFavorites = onNavigateToFavorites,
                            onCoursePurchase = { course ->
                                // Сохраняем выбранный курс для покупки
                                selectedCourseForPurchase = course
                                // Показываем диалог оплаты
                                showPaymentDialog = true
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }

    // Диалог оплаты курса
    if (showPaymentDialog && selectedCourseForPurchase != null) {
        PaymentDialog(
            course = selectedCourseForPurchase!!,
            onDismiss = {
                showPaymentDialog = false
                selectedCourseForPurchase = null
            },
            onPaymentComplete = { cardNumber, expiryDate, csvCode ->
                showPaymentDialog = false
                selectedCourseForPurchase?.let { course ->
                    // Запускаем корутину для обработки покупки
                    scope.launch {
                        handleCoursePurchase(course)
                        // Также можно отправить email, но в HomeFragment у нас нет доступа к контексту?
                        // Для простоты здесь не отправляем, но можно добавить аналогично CourseDetails
                    }
                }
                selectedCourseForPurchase = null
            }
        )
    }
}

// ============================================================
// FavoritesFragment — экран избранных курсов
// ============================================================

/**
 * Фрагмент для отображения курсов, добавленных в избранное
 * @param viewModel - ViewModel для управления избранными курсами
 * @param onCourseClick - callback для навигации к деталям курса
 * @param onCoursePurchase - callback для покупки курса (передаётся в CoursesList)
 */
@Composable
fun FavoritesFragment(
    viewModel: FavoritesViewModel = hiltViewModel(),
    onCourseClick: (Course) -> Unit = {},
    onCoursePurchase: (Course) -> Unit = {}
) {
    var selectedCourseForPurchase by remember { mutableStateOf<Course?>(null) }

    // Получение состояния из ViewModel
    val favoriteCourses by viewModel.favoriteCourses.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    // Эффект для загрузки избранных курсов при запуске фрагмента
    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }

    // Snackbar для уведомлений
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                    onFavoriteClick = { course ->
                        viewModel.removeFromFavorites(course)
                    },
                    onCourseClick = onCourseClick,
                    onNavigateToFavorites = null,
                    onCoursePurchase = { course ->
                        selectedCourseForPurchase = course
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }

        // Диалог оплаты, если выбран курс
        selectedCourseForPurchase?.let { course ->
            PaymentDialog(
                course = course,
                onDismiss = { selectedCourseForPurchase = null },
                onPaymentComplete = { cardNumber, expiryDate, csvCode ->
                    selectedCourseForPurchase = null
                    scope.launch {
                        // Здесь можно вызвать логику покупки, аналогично HomeFragment
                        snackbarHostState.showSnackbar("Курс '${course.title}' куплен!")
                        // Можно также отправить email
                        onCoursePurchase(course) // вызываем переданный колбэк
                    }
                }
            )
        }
    }
}

// ============================================================
// Preview функции для отладки
// ============================================================

@Preview(showBackground = true)
@Composable
fun CourseDetailsPreview() {
    MaterialTheme {
        CourseDetails(
            courseId = 1,
            onBackClick = {},
            onNavigateToFavorites = {},
            onRefreshAccount = {},
            viewModel = hiltViewModel() // в preview hiltViewModel может не работать, но для预览 оставим
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PaymentDialogPreview() {
    MaterialTheme {
        PaymentDialog(
            course = Course(
                id = 1,
                title = "Android разработка",
                description = "",
                duration = 40,
                instructor = "Иван Иванов",
                isActive = true,
                hasLike = false,
                text = "Подробное описание курса по Android разработке",
                price = "5000",
                publishDate = "01.01.2024",
                startDate = "01.02.2024",
                rate = "4.8"
            ),
            onDismiss = {},
            onPaymentComplete = { _, _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeFragmentPreview() {
    MaterialTheme {
        HomeFragment(
            onCourseClick = {},
            onNavigateToFavorites = {},
            onCoursePurchaseSuccess = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritesFragmentPreview() {
    MaterialTheme {
        FavoritesFragment(
            onCourseClick = {},
            onCoursePurchase = {}
        )
    }
}