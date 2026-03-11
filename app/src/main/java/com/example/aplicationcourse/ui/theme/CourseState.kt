package com.example.aplicationcourse.ui.theme

import com.example.aplicationcourse.ui.theme.models.Course

data class CourseState(
    val courses: List<Course> = emptyList(),
    val title: String = "",
    val description: String = "",
    val duration: String = "",
    val instructor: String = "",
    val isEditing: Boolean = false,
    val editingCourseId: Int? = null,
    val errorMessage: String? = null

)