
package com.casajojo.app.data.remote.dto

data class RecipeDto(
    val id: Int,
    val name: String,
    val cuisine: String,
    val difficulty: String,
    val prepTimeMinutes: Int,
    val caloriesPerServing: Int,
    val rating: Double
)

data class RecipeListResponseDto(
    val recipes: List<RecipeDto> = emptyList()
)