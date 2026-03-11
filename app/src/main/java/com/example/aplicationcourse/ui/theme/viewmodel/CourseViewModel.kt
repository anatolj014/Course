// CourseViewModel.kt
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

/**
 * Перечисление для критериев сортировки курсов
 * Определяет возможные параметры, по которым можно сортировать курсы
 */
enum class SortCriteria {
    DATE,       // Сортировка по дате публикации
    PRICE,      // Сортировка по цене
    NAME,       // Сортировка по названию курса
    RATING,      // Сортировка по рейтингу
    STARTDATE,       // Сортировка по дате публикации

}

/**
 * Перечисление для направления сортировки
 * Определяет порядок сортировки - по возрастанию или убыванию
 */
enum class SortOrder {
    ASCENDING,  // Сортировка по возрастанию (от меньшего к большему)
    DESCENDING  // Сортировка по убыванию (от большего к меньшему)
}

/**
 * ViewModel для главного экрана с курсами
 * Управляет состоянием UI, обработкой данных и бизнес-логикой
 * Отвечает за загрузку курсов, поиск, сортировку и управление избранным
 * @param repository - репозиторий для работы с данными курсов
 */
@HiltViewModel
class CourseViewModel @Inject constructor(
    private val repository: CourseRepository
) : ViewModel() {

    // MARK: - Private State Flows

    /**
     * Приватный StateFlow для хранения исходного списка всех курсов
     * Не изменяется фильтрацией и сортировкой, служит источником данных
     */
    private val _courses = MutableStateFlow<List<Course>>(emptyList())

    /**
     * Приватный StateFlow для хранения отфильтрованного и отсортированного списка курсов
     * Используется для отображения в UI после применения всех фильтров и сортировок
     */
    private val _filteredCourses = MutableStateFlow<List<Course>>(emptyList())

    /**
     * Приватный StateFlow для хранения текста поискового запроса
     * Синхронизируется с UI и используется для фильтрации курсов
     */
    private val _searchText = MutableStateFlow("")

    /**
     * Приватный StateFlow для индикации состояния загрузки данных
     * true - данные загружаются, false - загрузка завершена
     */
    private val _isLoading = MutableStateFlow(false)

    /**
     * Приватный StateFlow для хранения текущего критерия сортировки
     * Определяет, по какому параметру сортируются курсы (дата, цена, название, рейтинг)
     */
    private val _sortCriteria = MutableStateFlow(SortCriteria.DATE)

    /**
     * Приватный StateFlow для хранения текущего порядка сортировки
     * Определяет направление сортировки (возрастание или убывание)
     */
    private val _sortOrder = MutableStateFlow(SortOrder.DESCENDING)

    // MARK: - Public State Flows

    /**
     * Публичный StateFlow для доступа к списку всех курсов из UI
     * Только для чтения, преобразуется из приватного _courses
     */
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    /**
     * Публичный StateFlow для доступа к отфильтрованному списку курсов из UI
     * Только для чтения, преобразуется из приватного _filteredCourses
     */
    val filteredCourses: StateFlow<List<Course>> = _filteredCourses.asStateFlow()

    /**
     * Публичный StateFlow для доступа к тексту поиска из UI
     * Только для чтения, преобразуется из приватного _searchText
     */
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    /**
     * Публичный StateFlow для доступа к состоянию загрузки из UI
     * Только для чтения, преобразуется из приватного _isLoading
     */
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /**
     * Публичный StateFlow для доступа к текущему критерию сортировки из UI
     * Только для чтения, преобразуется из приватного _sortCriteria
     */
    val sortCriteria: StateFlow<SortCriteria> = _sortCriteria.asStateFlow()

    /**
     * Публичный StateFlow для доступа к текущему порядку сортировки из UI
     * Только для чтения, преобразуется из приватного _sortOrder
     */
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    // MARK: - Initialization

    /**
     * Блок инициализации ViewModel
     * Автоматически запускает загрузку курсов при создании ViewModel
     */
    init {
        loadCourses()
    }

    // MARK: - Public Methods

    /**
     * Загружает список курсов из репозитория
     * Обновляет состояния загрузки и применяет текущие фильтры после загрузки
     * Обрабатывает возможные исключения при загрузке данных
     */
    fun loadCourses() {
        _isLoading.value = true // Устанавливаем состояние загрузки
        viewModelScope.launch {
            try {
                // Загрузка курсов из репозитория (может включать сетевые запросы и работу с БД)
                val loadedCourses = repository.getAllCourses()
                _courses.value = loadedCourses // Сохраняем загруженные курсы
                applyFilters() // Применяем текущие фильтры и сортировку к новым данным
            } catch (e: Exception) {
                // Обработка ошибок загрузки - логируем исключение
                e.printStackTrace()
                // В реальном приложении здесь можно показать Snackbar или другое уведомление
            } finally {
                _isLoading.value = false // Снимаем состояние загрузки независимо от результата
            }
        }
    }

    /**
     * Обрабатывает изменение текста поискового запроса
     * Обновляет состояние поиска и применяет фильтры
     * @param text - новый текст поискового запроса
     */
    fun onSearchTextChange(text: String) {
        _searchText.value = text // Обновляем текст поиска
        applyFilters() // Немедленно применяем фильтры с новым поисковым запросом
    }

    /**
     * Устанавливает новый критерий сортировки
     * @param criteria - новый критерий сортировки (дата, цена, название, рейтинг)
     */
    fun setSortCriteria(criteria: SortCriteria) {
        _sortCriteria.value = criteria // Обновляем критерий сортировки
        applyFilters() // Немедленно применяем сортировку с новым критерием
    }

    /**
     * Устанавливает новый порядок сортировки
     * @param order - новый порядок сортировки (возрастание или убывание)
     */
    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order // Обновляем порядок сортировки
        applyFilters() // Немедленно применяем сортировку с новым порядком
    }

    /**
     * Переключает состояние "избранное" для указанного курса
     * Обновляет данные в репозитории и локальное состояние
     * @param course - курс, для которого переключается состояние избранного
     */
    fun toggleFavorite(course: Course) {
        viewModelScope.launch {
            try {
                // Переключаем состояние избранного в репозитории (обновляет БД)
                repository.toggleFavorite(course)
                // Обновляем локальное состояние курса для немедленного отражения в UI
                _courses.value = _courses.value.map {
                    if (it.id == course.id) it.copy(hasLike = !it.hasLike!!) else it
                }
                applyFilters() // Применяем фильтры к обновленному списку курсов
            } catch (e: Exception) {
                // Обработка ошибок при обновлении избранного
                e.printStackTrace()
                // В реальном приложении здесь можно показать уведомление об ошибке
            }
        }
    }

    // MARK: - Private Methods

    /**
     * Приватный метод для применения всех активных фильтров и сортировки
     * Объединяет поисковый запрос, критерии сортировки и порядок сортировки
     * Обновляет _filteredCourses с результатами
     */
    private fun applyFilters() {
        // Начинаем с исходного списка всех курсов
        var result = _courses.value

        // Применяем поисковый фильтр, если есть текст для поиска
        if (_searchText.value.isNotBlank()) {
            result = applySearchFilter(result)
        }

        // Применяем сортировку согласно выбранным критериям
        result = applySorting(result)

        // Обновляем состояние отфильтрованных курсов для UI
        _filteredCourses.value = result
    }

    /**
     * Применяет поисковый фильтр к списку курсов
     * Ищет совпадения в названии и описании курса
     * @param courses - исходный список курсов для фильтрации
     * @return отфильтрованный список курсов, соответствующих поисковому запросу
     */
    private fun applySearchFilter(courses: List<Course>): List<Course> {
        return courses.filter { course ->
            // Проверяем совпадение в названии курса (игнорируя регистр)
            course.title?.contains(_searchText.value, ignoreCase = true) == true ||
                    // ИЛИ проверяем совпадение в описании курса (игнорируя регистр)
                    course.text?.contains(_searchText.value, ignoreCase = true) == true
        }
    }

    /**
     * Применяет сортировку к списку курсов согласно текущим настройкам
     * Учитывает как критерий сортировки, так и порядок
     * @param courses - список курсов для сортировки
     * @return отсортированный список курсов
     */
    private fun applySorting(courses: List<Course>): List<Course> {
        // Сначала применяем сортировку по выбранному критерию
        val sortedList = when (_sortCriteria.value) {
            SortCriteria.DATE -> sortByDate(courses)
            SortCriteria.PRICE -> sortByPrice(courses)
            SortCriteria.NAME -> sortByName(courses)
            SortCriteria.RATING -> sortByRating(courses)
            SortCriteria.STARTDATE -> sortByStartDate(courses)


        }

        // Затем применяем порядок сортировки (возрастание/убывание)
        return if (_sortOrder.value == SortOrder.DESCENDING) {
            sortedList.reversed() // Для убывания переворачиваем отсортированный список
        } else {
            sortedList // Для возрастания оставляем как есть
        }
    }

    /**
     * Сортирует курсы по дате публикации
     * Обрабатывает возможные null значения и разные форматы дат
     * @param courses - список курсов для сортировки
     * @return список курсов, отсортированный по дате публикации
     */
    private fun sortByDate(courses: List<Course>): List<Course> {
        return courses.sortedBy { course ->
            // Используем дату публикации как основную для сортировки
            // В реальном приложении здесь может быть парсинг даты из строки
            course.publishDate ?: "" // Для null дат используем пустую строку (будут в начале при возрастании)
        }
    }
    private fun sortByStartDate(courses: List<Course>): List<Course> {
        return courses.sortedBy { course ->
            // Используем дату публикации как основную для сортировки
            // В реальном приложении здесь может быть парсинг даты из строки
            course.startDate ?: "" // Для null дат используем пустую строку (будут в начале при возрастании)
        }
    }

    /**
     * Сортирует курсы по цене
     * Извлекает числовое значение из строки цены, обрабатывая валюту и форматирование
     * @param courses - список курсов для сортировки
     * @return список курсов, отсортированный по цене
     */
    private fun sortByPrice(courses: List<Course>): List<Course> {
        return courses.sortedBy { course ->
            // Извлекаем числовое значение цены из строки
            course.price?.let { priceString ->
                // Удаляем все нецифровые символы (валюту, пробелы и т.д.)
                val numericPrice = priceString.replace("[^\\d]".toRegex(), "")
                // Преобразуем в Int, если возможно, иначе используем 0
                numericPrice.toIntOrNull() ?: 0
            } ?: 0 // Для null цен используем 0
        }
    }

    /**
     * Сортирует курсы по названию
     * Использует лексикографическое сравнение строк
     * @param courses - список курсов для сортировки
     * @return список курсов, отсортированный по названию
     */
    private fun sortByName(courses: List<Course>): List<Course> {
        return courses.sortedBy { course ->
            // Используем название курса для сортировки
            course.title ?: "" // Для null названий используем пустую строку
        }
    }

    /**
     * Сортирует курсы по рейтингу
     * Преобразует строковый рейтинг в числовой для корректной сортировки
     * @param courses - список курсов для сортировки
     * @return список курсов, отсортированный по рейтингу
     */
    private fun sortByRating(courses: List<Course>): List<Course> {
        return courses.sortedBy { course ->
            // Преобразуем строковый рейтинг в Float для числовой сортировки
            course.rate?.toFloatOrNull() ?: 0f // Для null рейтингов используем 0.0
        }
    }

    // MARK: - Backward Compatibility Methods

    /**
     * Метод для обратной совместимости с существующим кодом
     * Переключает сортировку по дате как toggle
     * В новой системе устанавливает критерий DATE и переключает порядок
     */
    fun toggleSortByDate() {
        if (_sortCriteria.value == SortCriteria.DATE) {
            // Если уже сортируем по дате - меняем порядок
            _sortOrder.value = if (_sortOrder.value == SortOrder.ASCENDING) {
                SortOrder.DESCENDING
            } else {
                SortOrder.ASCENDING
            }
        } else {
            // Если сортируем по другому критерию - переключаем на дату
            _sortCriteria.value = SortCriteria.DATE
        }
        applyFilters() // Применяем изменения
    }

    /**
     * Универсальный метод для применения сортировки из UI
     * Объединяет установку критерия и порядка в одном вызове
     * @param criteria - критерий сортировки
     * @param order - порядок сортировки
     */
    fun applySorting(criteria: SortCriteria, order: SortOrder) {
        _sortCriteria.value = criteria
        _sortOrder.value = order
        applyFilters()
    }
}