package com.example.aplicationcourse

import androidx.compose.runtime.mutableStateOf
import com.example.aplicationcourse.ui.theme.models.Course
import com.example.aplicationcourse.ui.theme.CourseState
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel


class CourseViewModel : ViewModel() {
    private val _state = mutableStateOf(CourseState())
    val state: State<CourseState> = _state
    private val _selectedCourses = mutableStateOf(setOf<String>())
    val selectedCourses: State<Set<String>> =_selectedCourses

    private var nextId = 1

    fun onTitleChange(title: String) {
        _state.value = _state.value.copy(title = title, errorMessage = null)
    }

    fun onDescriptionChange(description: String) {
        _state.value = _state.value.copy(description = description)
    }

    fun onDurationChange(duration: String) {
        _state.value = _state.value.copy(duration = duration)
    }

    fun onInstructorChange(instructor: String) {
        _state.value = _state.value.copy(instructor = instructor)
    }

    fun addCourse() {
        val currentState = _state.value

        if (currentState.title.isBlank()) {
            _state.value = currentState.copy(errorMessage = "Название курса не может быть пустым")
            return
        }

        if (currentState.duration.toIntOrNull() == null) {
            _state.value = currentState.copy(errorMessage = "Длительность должна быть числом")
            return
        }

        val newCourse = Course(
            id = nextId++,
            title = currentState.title,
            description = currentState.description,
            duration = currentState.duration.toInt(),
            instructor = currentState.instructor,
            isActive = true,
            hasLike = true,
            text = TODO(),
            price = TODO(),
            publishDate = TODO(),
            startDate = TODO(),
            rate = TODO()
        )

        _state.value = currentState.copy(
            courses = currentState.courses + newCourse,
            title = "",
            description = "",
            duration = "",
            instructor = "",
            errorMessage = null
        )
    }

    fun removeCourse(courseId: Int) {
        _state.value = _state.value.copy(
            courses = _state.value.courses.filter { it.id != courseId }
        )
    }

    fun startEditing(course: Course) {
        _state.value = _state.value.copy(
            isEditing = true,
            editingCourseId = course.id,
            title = course.title!!,
            description = course.description!!,
            duration = course.duration.toString(),
            instructor = course.instructor!!,
            errorMessage = null
        )
    }

    fun updateCourse() {
        val currentState = _state.value
        val courseId = currentState.editingCourseId ?: return

        if (currentState.title.isBlank()) {
            _state.value = currentState.copy(errorMessage = "Название курса не может быть пустым")
            return
        }

        val updatedCourses = _state.value.courses.map { course ->
            if (course.id == courseId) {
                course.copy(
                    title = currentState.title,
                    description = currentState.description,
                    duration = currentState.duration.toIntOrNull() ?: course.duration,
                    instructor = currentState.instructor
                )
            } else {
                course
            }
        }

        _state.value = currentState.copy(
            courses = updatedCourses,
            isEditing = false,
            editingCourseId = null,
            title = "",
            description = "",
            duration = "",
            instructor = "",
            errorMessage = null
        )
    }

    fun cancelEditing() {
        _state.value = _state.value.copy(
            isEditing = true,
            editingCourseId = null,
            title = "",
            description = "",
            duration = "",
            instructor = "",
            errorMessage = null
        )
    }
    fun toggleCourseSelection( courseName: String){
        _selectedCourses.value= if (_selectedCourses.value.contains(courseName)){
            _selectedCourses.value- courseName
        }else{
            _selectedCourses.value+ courseName
        }
    }
}
