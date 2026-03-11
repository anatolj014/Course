// HomeFragment.kt
package com.example.aplicationcourse.ui.fragments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aplicationcourse.ui.theme.composable.CoursesList
import com.example.aplicationcourse.ui.theme.models.Course
import com.example.aplicationcourse.ui.viewmodel.CourseViewModel

/**
 * Главный фрагмент приложения - экран со списком курсов
 * Содержит поиск, фильтрацию и отображение курсов
 * @param viewModel - ViewModel для управления состоянием (внедряется через Hilt)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFragment(
    viewModel: CourseViewModel = hiltViewModel(),

            onCourseClick: (Course) -> Unit //  callback для навигации

) {
    // Получение состояния из ViewModel с преобразованием StateFlow в Compose State
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val searchState by viewModel.searchText.collectAsStateWithLifecycle()

    // Локальное состояние для текста поиска (синхронизируется с ViewModel)
    var searchText by remember { mutableStateOf(searchState) }

    // Загрузка курсов при первом запуске фрагмента
    LaunchedEffect(Unit) {
        viewModel.loadCourses()
    }

    // Синхронизация локального состояния с состоянием ViewModel
    LaunchedEffect(searchState) {
        searchText = searchState
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Строка поиска
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                    viewModel.onSearchTextChange(it) // Синхронизация с ViewModel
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
                            // Плейсхолдер когда поле пустое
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

        // Кнопка фильтрации/сортировки
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            OutlinedButton(
                onClick = { viewModel.toggleSortByDate() }, // Обработка клика на сортировку
                modifier = Modifier.wrapContentWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Sort,
                    contentDescription = "Сортировка по дате",
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("По дате добавления")
            }
        }

        // Основной контент - список курсов или состояния загрузки/пустоты
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                isLoading -> {
                    // Индикатор загрузки
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                courses.isEmpty() -> {
                    // Сообщение когда курсы не найдены
                    Text(
                        text = if (searchText.isNotEmpty()) "Курсы по запросу не найдены" else "Курсы не найдены",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    // Отображение списка курсов
                    CoursesList(
                        courses = courses,
                        onFavoriteClick = { course ->
                            viewModel.toggleFavorite(course)
                        },
                        onCourseClick = onCourseClick, // Передаем callback
                        modifier = Modifier.fillMaxSize()

                    )
                }
            }
        }
    }
}