package com.casajojo.app.data.remote.dto

data class CategoriaResponseDto(
    val idCategoria: Int,
    val codigoCategoria: String,
    val nombreCategoria: String,
    val activo: Boolean
)

data class PlatoResponseDto(
    val idPlato: Int,
    val nombrePlato: String,
    val descripcion: String,
    val precioPlato: Int,
    val disponible: Boolean,
    val idCategoria: Int,
    val codigoCategoria: String,
    val nombreCategoria: String
)

data class PlatoRequestDto(
    val idCategoria: Int,
    val nombrePlato: String,
    val descripcion: String = "",
    val precioPlato: Int,
    val disponible: Boolean = true
)