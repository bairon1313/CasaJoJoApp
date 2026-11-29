package com.casajojo.app.data.remote

import com.casajojo.app.data.remote.dto.CategoriaResponseDto
import com.casajojo.app.data.remote.dto.PlatoRequestDto
import com.casajojo.app.data.remote.dto.PlatoResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MenuApiService {

    @GET("api/categorias/activas")
    suspend fun listarCategoriasActivas(): List<CategoriaResponseDto>

    @GET("api/platos")
    suspend fun listarPlatos(): List<PlatoResponseDto>

    @GET("api/platos/disponibles")
    suspend fun listarPlatosDisponibles(): List<PlatoResponseDto>

    @POST("api/platos")
    suspend fun crearPlato(@Body request: PlatoRequestDto): PlatoResponseDto

    @PUT("api/platos/{idPlato}")
    suspend fun actualizarPlato(
        @Path("idPlato") idPlato: Int,
        @Body request: PlatoRequestDto
    ): PlatoResponseDto

    @PATCH("api/platos/{idPlato}/disponibilidad")
    suspend fun cambiarDisponibilidadPlato(
        @Path("idPlato") idPlato: Int,
        @Query("disponible") disponible: Boolean
    ): PlatoResponseDto

    @DELETE("api/platos/{idPlato}")
    suspend fun eliminarPlato(@Path("idPlato") idPlato: Int): Response<Unit>
}