package com.example.aplicationcourse.ui.theme.composable


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.aplicationcourse.ui.theme.models.Course

/**
 * Composable компонент для отображения списка курсов
 * Использует LazyColumn для эффективного отображения больших списков
 * @param courses - список курсов для отображения
 * @param onFavoriteClick - callback при клике на избранное в любой карточке
 * @param modifier - модификатор для настройки внешнего вида
 */
@Composable
fun CoursesList(
    courses: List<Course>,
    onFavoriteClick: (Course) -> Unit,
    onCourseClick: (Course) -> Unit, // Добавляем callback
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
                onCourseClick = onCourseClick // Передаем callback
            )
        }
    }
}