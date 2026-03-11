package com.example.aplicationcourse.ui.theme.composable

import androidx.compose.foundation.layout.Arrangement
import com.example.aplicationcourse.ui.theme.models.Course


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Composable компонент карточки курса
 * Отображает информацию о курсе в соответствии с макетом
 * @param course - данные курса для отображения
 * @param onFavoriteClick - callback при клике на избранное
 * @param onCourseClick - callback при клике на карточку курса
 * @param modifier - модификатор для настройки внешнего вида
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseCard(
    course: Course,
    onFavoriteClick: (Course) -> Unit,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        onClick = { onCourseClick(course) } // Обработка клика на карточку для перехода к деталям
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
                // Заголовок курса
                Text(
                    text = course.title ?: "Название не указано",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1, // Ограничение одной строкой
                    overflow = TextOverflow.Ellipsis // Обрезка с троеточием
                )

                // Рейтинг курса с иконкой звезды
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Рейтинг",
                        tint = Color(0xFFFFA000), // Оранжевый цвет для рейтинга
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = course.rate ?: "0.0", // Безопасное получение рейтинга
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Описание курса с ограничением в 2 строки
            Text(
                text = course.text ?: "Описание отсутствует", // Безопасное получение описания
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2, // Ключевое ограничение по ТЗ - 2 строки
                overflow = TextOverflow.Ellipsis, // Обрезка с троеточием если не помещается
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Нижняя строка: цена, дата и кнопка избранного
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Колонка с ценой и датой начала
                Column {
                    Text(
                        text = "${course.price ?: "0"} ₽", // Безопасное получение цены
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = course.startDate ?: "Дата не указана", // Безопасное получение даты
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Кнопка избранного с визуальной обратной связью
                IconButton(
                    onClick = { onFavoriteClick(course) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                // Зеленая заливка для избранного, прозрачная для обычного
                                if (course.hasLike == true) Color(0xFFE8F5E8) else Color.Transparent,
                                CircleShape // Круглая форма фона
                            )
                    ) {
                        Icon(
                            imageVector = if (course.hasLike == true) Icons.Default.Favorite else Icons.Outlined.Favorite,
                            contentDescription = if (course.hasLike == true) "Удалить из избранного" else "Добавить в избранное",
                            tint = if (course.hasLike == true) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// Preview для отладки в Android Studio
@Preview(showBackground = true)
@Composable
fun CourseCardPreview() {
    MaterialTheme {
        CourseCard(
            course = Course(
                id = 1,
                title = "Java-разработчик с нуля",
                text = "Освойте backend-разработку и программирование на Java, фреймворки Spring и Hibernate, научитесь создавать современные веб-приложения",
                price = "999",
                rate = "4.5",
                startDate = "22 Мая 2024",
                hasLike = true,
                publishDate = "2024-05-20",
                description = "",
                duration = 0,
                instructor = "",
                isActive = true
            ),
            onFavoriteClick = { /* dummy lambda for preview */ },
            onCourseClick = { /* dummy lambda for preview */ } // Добавлен параметр для Preview
        )
    }
}