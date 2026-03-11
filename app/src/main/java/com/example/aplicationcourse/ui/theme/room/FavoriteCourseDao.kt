// FavoriteCourseDao.kt
package com.example.aplicationcourse.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.aplicationcourse.ui.theme.models.FavoriteCourse
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) для работы с таблицей избранных курсов
 * Содержит методы для CRUD операций
 */
@Dao
interface FavoriteCourseDao {

    /**
     * Получение всех избранных курсов
     * @return список избранных курсов
     */
    @Query("SELECT * FROM favorite_courses")
    suspend fun getAll(): List<FavoriteCourse>

    /**
     * Получение всех избранных курсов как Flow для наблюдения
     * @return Flow списка избранных курсов
     */
    @Query("SELECT * FROM favorite_courses")
    fun getAllFlow(): Flow<List<FavoriteCourse>>

    /**
     * Добавление курса в избранное
     * @param course - курс для добавления
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(course: FavoriteCourse)

    /**
     * Удаление курса из избранного
     * @param course - курс для удаления
     */
    @Delete
    suspend fun delete(course: FavoriteCourse)

    /**
     * Получение курса по ID
     * @param courseId - ID курса
     * @return курс или null если не найден
     */
    @Query("SELECT * FROM favorite_courses WHERE id = :courseId")
    suspend fun getById(courseId: Int): FavoriteCourse?

    /**
     * Проверка наличия курса в избранном
     * @param courseId - ID курса
     * @return true если курс в избранном
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_courses WHERE id = :courseId)")
    suspend fun isFavorite(courseId: Int): Boolean

    /**
     * Удаление курса из избранного по ID
     * @param courseId - ID курса для удаления
     */
    @Query("DELETE FROM favorite_courses WHERE id = :courseId")
    suspend fun deleteById(courseId: Int)
}