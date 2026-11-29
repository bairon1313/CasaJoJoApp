package com.casajojo.app.data.remote

import com.casajojo.app.data.remote.dto.RecipeListResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ExternalApiService {

    @GET("recipes")
    suspend fun getRecipes(@Query("limit") limit: Int = 20): RecipeListResponseDto
}