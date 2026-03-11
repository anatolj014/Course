package com.example.aplicationcourse

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.aplicationcourse.ui.theme.models.Course
import com.example.aplicationcourse.ui.theme.CourseState


class CourseManagementScreen {
    @Composable
    fun CourseManagementScreen(
        viewModel: CourseViewModel = remember { CourseViewModel() }) {
        val state = viewModel.state

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = if (state.value.isEditing) "Редактирование курса" else "Добавление курса",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            CourseInputForm(
                state = state.value,
                onTitleChange = viewModel::onTitleChange,
                onDescriptionChange = viewModel::onDescriptionChange,
                onDurationChange = viewModel::onDurationChange,
                onInstructorChange = viewModel::onInstructorChange,
                onSubmit = if (state.value.isEditing) viewModel::updateCourse else viewModel::addCourse,
                onCancel = if (state.value.isEditing) { viewModel::cancelEditing } else null
            )

            Spacer(modifier = Modifier.height(24.dp))

            CourseList(
                courses = state.value.courses,
                onEditCourse = viewModel::startEditing,
                onRemoveCourse = viewModel::removeCourse
            )
        }
    }

    @Composable
    fun CourseInputForm(
        state: CourseState,
        onTitleChange: (String) -> Unit,
        onDescriptionChange: (String) -> Unit,
        onDurationChange: (String) -> Unit,
        onInstructorChange: (String) -> Unit,
        onSubmit: () -> Unit,
        onCancel: (() -> Unit)?
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = { Text("Название курса") },
                modifier = Modifier.fillMaxWidth(),
                isError = state.errorMessage != null
            )

            OutlinedTextField(
                value = state.description,
                onValueChange = onDescriptionChange,
                label = { Text("Описание курса") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                maxLines = 3
            )

            OutlinedTextField(
                value = state.duration,
                onValueChange = onDurationChange,
                label = { Text("Длительность (часы)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = state.errorMessage != null
            )

            OutlinedTextField(
                value = state.instructor,
                onValueChange = onInstructorChange,
                label = { Text("Преподаватель") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            state.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (onCancel != null) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Отмена")
                    }
                }

                Button(
                    onClick = onSubmit,
                    enabled = state.title.isNotBlank() && state.duration.isNotBlank()
                ) {
                    Text(if (state.isEditing) "Обновить" else "Добавить")
                }
            }
        }
    }

    @Composable
    fun CourseList(
        courses: List<Course>,
        onEditCourse: (Course) -> Unit,
        onNavigateToFavorites: (() -> Unit)? = null, // Добавлен опциональный параметр
        onRemoveCourse: (Int) -> Unit
    ) {
        if (courses.isEmpty()) {
            Text(
                "Курсов пока нет",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            return
        }

        Text(
            "Список курсов (${courses.size})",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn {
            items(courses) { course ->
                CourseItem(
                    course = course,
                    onEdit = { onEditCourse(course) },
                    onRemove = { onRemoveCourse(course.id!!) }
                )
            }
        }
    }

    @Composable
    fun CourseItem(
        course: Course,
        onEdit: () -> Unit,
        onRemove: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = course.title!!,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = course.description!!,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${course.duration} часов",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Преподаватель: ${course.instructor}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Редактировать"
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Удалить",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

