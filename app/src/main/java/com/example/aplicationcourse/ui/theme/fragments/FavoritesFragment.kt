// FavoritesFragment.kt
package com.example.aplicationcourse.ui.fragments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aplicationcourse.ui.theme.composable.CoursesList
import com.example.aplicationcourse.ui.theme.models.Course
import com.example.aplicationcourse.ui.viewmodel.FavoritesViewModel

/**
 * Фрагмент для отображения избранных курсов
 * Показывает курсы, добавленные пользователем в избранное
 * @param viewModel - ViewModel для управления состоянием избранного
 * @param onCourseClick - callback при клике на карточку курса для перехода к деталям
 */
@Composable
fun FavoritesFragment(
    viewModel: FavoritesViewModel = hiltViewModel(),
    onCourseClick: (Course) -> Unit = {} // Добавляем callback с значением по умолчанию
) {
    // Получение состояния из ViewModel с преобразованием StateFlow в Compose State
    val favoriteCourses by viewModel.favoriteCourses.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    // Загрузка избранных курсов при запуске фрагмента
    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            // Индикатор загрузки
            isLoading -> {
                CircularProgressIndicator()
            }
            // Экран пустого состояния когда нет избранных курсов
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
            // Отображение списка избранных курсов
            else -> {
                CoursesList(
                    courses = favoriteCourses,
                    onFavoriteClick = { course ->
                        viewModel.removeFromFavorites(course) // Удаление из избранного
                    },
                    onCourseClick = onCourseClick, // Передаем callback для навигации к деталям курса
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }
    }
}