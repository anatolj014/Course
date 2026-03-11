package com.example.aplicationcourse.ui.theme.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo


/**
 * Сущность пользователя для хранения в базе данных
 *
 * @param id - уникальный идентификатор пользователя
 * @param email - email пользователя (используется для входа)
 * @param password - зашифрованный пароль пользователя
 * @param isLoggedIn - флаг текущей сессии пользователя
 * @param createdAt - время создания записи
 */

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "password")
    val password: String,

    @ColumnInfo(name = "fullname")
    var fullname: String? = null,

    @ColumnInfo(name = "phone")
    var phone: String? = null,

    @ColumnInfo(name = "about_me")  // Новое поле для информации о себе
    var aboutMe: String? = null,

    @ColumnInfo(name = "is_logged_in")
    val isLoggedIn: Boolean = false,

    @ColumnInfo(name = "profile_image_uri")
    var profileImageUri: String? = null,

    // По умолчанию 0 - пользователь еще ничего не покупал
    @ColumnInfo(name = "purchased_courses_count")  // Имя колонки в базе
    var purchasedCourseNumber: Int = 0,  // Сам счетчик

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)