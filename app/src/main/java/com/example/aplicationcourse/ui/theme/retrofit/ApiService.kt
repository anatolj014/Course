// ApiService.kt
package com.example.aplicationcourse.network

import com.example.aplicationcourse.ui.theme.models.ApiResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

/**
 * Интерфейс для работы с API курсов
 * Использует Retrofit для сетевых запросов
 */
interface ApiService {

    /**
     * GET запрос для получения списка курсов
     * @return ApiResponse с списком курсов
     */
    @GET("uc?id=15arTK7XT2b7Yv4BJsmDctA4Hg-BbS8-q&export=download")
    suspend fun getCourses(): ApiResponse

    companion object {
        // Базовый URL для Google Drive API
        private const val BASE_URL = "https://drive.usercontent.google.com/"

        /**
         * Фабричный метод для создания экземпляра ApiService
         * @return настроенный экземпляр ApiService
         */
        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create()) // Конвертер JSON в Kotlin объекты
                .build()
                .create(ApiService::class.java)
        }
    }
}