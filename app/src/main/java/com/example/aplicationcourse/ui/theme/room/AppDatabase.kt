package com.example.aplicationcourse.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.aplicationcourse.ui.theme.models.FavoriteCourse

import com.example.aplicationcourse.ui.theme.models.User
import com.example.aplicationcourse.ui.theme.room.dao.UserDao

/**
 * Главный класс базы данных приложения
 * Содержит все сущности и предоставляет доступ к DAO
 *
 * @param version - версия БД (увеличивать при изменении схемы)
 * @param exportSchema - экспорт схемы для отладки (false в продакшене)
 */
@Database(
    entities = [FavoriteCourse::class, User::class], // Все сущности базы данных
    version = 3, // Увеличиваем версию т.к. добавляем новую таблицу User
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Получение DAO для работы с избранными курсами
     * @return FavoriteCourseDao интерфейс для операций с курсами
     */
    abstract fun favoriteCourseDao(): FavoriteCourseDao

    /**
     * Получение DAO для работы с пользователями
     * @return UserDao интерфейс для операций с пользователями
     */
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Singleton метод для получения экземпляра БД
         * Обеспечивает создание только одного экземпляра базы данных
         *
         * @param context - контекст приложения
         * @return экземпляр AppDatabase
         */
        fun getInstance(context: Context): AppDatabase {
            // Первая проверка вне synchronized блока для производительности
            return INSTANCE ?: synchronized(this) {
                // Вторая проверка внутри synchronized блока для безопасности
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        /**
         * Создание экземпляра базы данных с настройками
         *
         * @param context - контекст приложения
         * @return сконфигурированный экземпляр AppDatabase
         */
        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "app_database" // имя файла БД
            )
                .fallbackToDestructiveMigration() // Удаляет и пересоздает БД при миграции (для разработки)
                // .addMigrations(MIGRATION_1_2, MIGRATION_2_3) // Для продакшена добавить миграции
                .build()
        }

        /**
         * Дополнительный метод для получения БД (альтернативное название)
         *
         * @param context - контекст приложения
         * @return экземпляр AppDatabase
         */
        fun getDatabase(context: Context): AppDatabase {
            return getInstance(context)
        }

        /**
         * Метод для сброса экземпляра БД (для тестирования)
         */
        fun destroyInstance() {
            INSTANCE = null
        }
    }
}