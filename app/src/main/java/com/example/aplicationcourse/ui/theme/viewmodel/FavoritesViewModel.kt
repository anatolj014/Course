// FavoritesViewModel.kt
package com.example.aplicationcourse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicationcourse.data.repository.CourseRepository
import com.example.aplicationcourse.ui.theme.models.Course
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: CourseRepository
) : ViewModel() {

    private val _favoriteCourses = MutableStateFlow<List<Course>>(emptyList())
    val favoriteCourses: StateFlow<List<Course>> = _favoriteCourses.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _favoriteCourses.value = repository.getFavoriteCourses()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun removeFromFavorites(course: Course) {
        viewModelScope.launch {
            repository.removeFromFavorites(course)
            loadFavorites()
        }
    }
}