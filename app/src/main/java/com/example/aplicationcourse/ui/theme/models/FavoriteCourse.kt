package com.example.aplicationcourse.ui.theme.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity класс для таблицы избранных курсов в Room БД
 * @param id - уникальный идентификатор курса (Primary Key)
 * @param title - заголовок курса
 * @param text - описание курса
 * @param price - цена курса
 * @param rate - рейтинг курса
 * @param startDate - дата начала курса
 * @param publishDate - дата публикации курса
 */
@Entity(tableName = "favorite_courses")
data class FavoriteCourse(
    @PrimaryKey
    val id: Int,
    val title: String,
    val text: String,
    val price: String,
    val rate: String,
    val startDate: String,
    val publishDate: String = ""
)