// CourseRepository.kt
package com.example.aplicationcourse.data.repository

import android.database.sqlite.SQLiteConstraintException
import android.util.Log
import com.example.aplicationcourse.data.local.AppDatabase
import com.example.aplicationcourse.network.ApiService
import com.example.aplicationcourse.ui.theme.models.Course
import com.example.aplicationcourse.ui.theme.models.FavoriteCourse
import javax.inject.Inject

/**
 * Repository класс для управления данными курсов
 * Объединяет работу с API и локальной БД
 * @param apiService - для сетевых запросов
 * @param database - для локального хранения избранного
 */
class CourseRepository @Inject constructor(
    private val apiService: ApiService,
    private val database: AppDatabase
) {
    private val favoriteDao = database.favoriteCourseDao()




    /**
     * Получение всех курсов с синхронизацией избранного
     * @return список курсов с актуальным состоянием hasLike
     */
    suspend fun getAllCourses(): List<Course> {
        return try {
            // Загрузка курсов из API
            val apiCourses = apiService.getCourses().courses // size = 5  //debbuging shows size 5   ApiResponse(courses=[Course(id=100, title=Java-разработчик с нуля, description=null, duration=null, instructor=null, isActive=null, hasLike=false, text=Освойте backend-разработку и программирование на Java, фреймворки Spring и Maven, работу с базами данных и API. Создайте свой собственный проект, собрав портфолио и став востребованным специалистом для любой IT компании., price=999, publishDate=2024-02-02, startDate=2024-05-22, rate=4.9), Course(id=101, title=3D-дженералист, description=null, duration=null, instructor=null, isActive=null, hasLike=false, text=Освой профессию 3D-дженералиста и стань универсальным специалистом, который умеет создавать 3D-модели, текстуры и анимации, а также может строить карьеру в геймдеве, кино, рекламе или дизайне., price=12 000, publishDate=2024-01-20, startDate=2024-09-10, rate=3.9), Course(id=102, title=Python Advanced. Для продвинутых, description=null, duration=null, instructor=null, isActive=null, hasLike=true, text=Вы узнаете, как разрабатывать гибкие и высокопроизводительные серверные приложения на языке Kotlin. Преподаватели на вебинарах покажут пример того, как разрабатывается проект маркетплейса: от идеи и постановки задачи – до конечного решения, price=1 299, publishDate=2024-08-10, startDate=2024-10-12, rate=4.3), Course(id=103, title=Системный аналитик, description=null, duration=null, instructor=null, isActive=null, hasLike=false, text=Освоите навыки системной аналитики с нуля за 9 месяцев. Будет очень много практики на реальных проектах, чтобы вы могли сразу стартовать в IT., price=1 199, publishDate=2024-01-13, startDate=2024-04-15, rate=4.5), Course(id=104, title=Аналитик данных, description=null, duration=null, instructor=null, isActive=null, hasLike=false, text=В этом уроке вы узнаете, кто такой аналитик данных и какие задачи он решает. А главное — мы расскажем, чему вы научитесь по завершении программы обучения профессии «Аналитик данных»., price=899, publishDate=2024-03-12, startDate=2024-06-20, rate=4.7)])
            // Получение ID избранных курсов из БД
            val favoriteIds = favoriteDao.getAll().map { it.id }

            // Синхронизация состояния избранного
            apiCourses.map { course ->
                //course.copy()  // Cannot find a parameter with this name: hasLike

                course.copy(hasLike = course.id in favoriteIds)  // Cannot find a parameter with this name: hasLike

            }
        } catch (e: Exception) {
            val x = e.message.toString()   // debbuging shows error   java.lang.IllegalStateException: A migration from 2 to 3 was required but not found. Please provide the necessary Migration path via RoomDatabase.Builder.addMigration(Migration ...) or allow for destructive migrations via one of the RoomDatabase.Builder.fallbackToDestructiveMigration* methods.
            Log.e("CourseRepository", "ошибка загрузки курсов", e)
            // В случае ошибки возвращаем пустой список
            emptyList()
        }
    }

    /**
     * Добавление курса в избранное
     * @param course - курс для добавления
     */
    suspend fun addToFavorites(course: Course): Boolean {
        return try {
            val existingFavorite = favoriteDao.getById(course.id!!)
            if (existingFavorite == null) {
                val favoriteCourse = FavoriteCourse(
                    id = course.id!!,
                    title = course.title!!,
                    text = course.text!!,
                    price = course.price!!,
                    rate = course.rate!!,
                    startDate = course.startDate!!,
                    publishDate = course.publishDate!!
                )
                favoriteDao.insert(favoriteCourse)
                true
            } else {
                false // уже добавлен
            }
        } catch (e: SQLiteConstraintException) {
            e.printStackTrace()
            false // Insert failed
        } catch (e: Exception) {
            e.printStackTrace()
            false // Other error
        }
    }
    /**
     * Удаление курса из избранного
     * @param course - курс для удаления
     */
    suspend fun removeFromFavorites(course: Course) {
        val favoriteCourse = favoriteDao.getById(course.id!!)
        favoriteCourse?.let {
            favoriteDao.delete(it)
        }
    }

    /**
     * Получение всех избранных курсов
     * @return список избранных курсов
     */
    suspend fun getFavoriteCourses(): List<Course> {
        return favoriteDao.getAll().map { favorite ->
            Course(
                id = favorite.id,
                title = favorite.title,
                text = favorite.text,
                price = favorite.price,
                rate = favorite.rate,
                startDate = favorite.startDate,
                hasLike = true, // Все курсы из БД помечены как избранные
                publishDate = favorite.publishDate,
                description = "", // значение по умолчанию
                duration = 0, // значение по умолчанию
                instructor = "", // значение по умолчанию
                isActive = false // значение по умолчанию
            )
        }
    }

    /**
     * Переключение состояния избранного для курса
     * @param course - курс для переключения
     */
    suspend fun toggleFavorite(course: Course) {
        val isCurrentlyFavorite = favoriteDao.getById(course.id!!) != null

        if (isCurrentlyFavorite) {
            removeFromFavorites(course)
        } else {
            addToFavorites(course)
        }

//        if (course.hasLike!!) {
//            removeFromFavorites(course)
//        } else {
//            addToFavorites(course)
//        }
    }
}