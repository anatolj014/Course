package com.example.aplicationcourse.ui.theme.room.dao

import androidx.room.*
import com.example.aplicationcourse.ui.theme.models.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun login(email: String, password: String): User?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE is_logged_in = 1 LIMIT 1")
    suspend fun getLoggedInUser(): User?

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET is_logged_in = 0")
    suspend fun logoutAllUsers()

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()

    /**
     * Увеличить счетчик купленных курсов
     * Вызывается после успешной покупки
     */
    @Query("UPDATE users SET purchased_courses_count = purchased_courses_count + 1 WHERE id = :userId")
    suspend fun incrementPurchasedCourses(userId: Long)

}