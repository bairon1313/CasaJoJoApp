package com.casajojo.app.data.remote.dto

// Categorías de platos.
data class CategoriaResponseDto(
    val idCategoria: Int,
    val codigoCategoria: String,
    val nombreCategoria: String,
    val activo: Boolean
)

// Información de un plato del catálogo.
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

// Solicitud para crear o actualizar platos.
data class PlatoRequestDto(
    val idCategoria: Int,
    val nombrePlato: String,
    val descripcion: String = "",
    val precioPlato: Int,
    val disponible: Boolean = true
)

// Solicitud para crear o actualizar un menú diario.
data class MenuDiarioRequestDto(
    val fechaMenu: String
)

// Información del menú diario.
data class MenuDiarioResponseDto(
    val idMenu: Int,
    val fechaMenu: String,
    val estado: String
)

// Solicitud para agregar un plato al menú diario.
data class MenuDetalleRequestDto(
    val idMenu: Int,
    val idPlato: Int,
    val precioMenu: Int,
    val disponible: Boolean = true
)

// Información de un plato incorporado al menú diario.
data class MenuDetalleResponseDto(
    val idMenuDetalle: Int,
    val idMenu: Int,
    val fechaMenu: String,
    val idPlato: Int,
    val nombrePlato: String,
    val descripcion: String,
    val idCategoria: Int,
    val codigoCategoria: String,
    val nombreCategoria: String,
    val precioMenu: Int,
    val disponible: Boolean
)