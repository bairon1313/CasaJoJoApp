package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.ExternalApiService
import com.casajojo.app.data.remote.RetrofitClient
import com.casajojo.app.data.remote.dto.RecipeDto

class RecipeRepository(
        private val api: ExternalApiService = RetrofitClient.externalApi
) {

    // Recupera las recetas desde la API externa.
    suspend fun obtenerRecetas(
            limite: Int = 20
    ): List<RecipeDto> {

        require(limite > 0) {
            "El límite de recetas debe ser mayor que cero"
        }

        return api.getRecipes(limite).recipes
    }
}