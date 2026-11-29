package com.casajojo.app.data.remote

import com.casajojo.app.data.remote.dto.CategoriaResponseDto
import com.casajojo.app.data.remote.dto.PlatoRequestDto
import com.casajojo.app.data.remote.dto.PlatoResponseDto
import com.casajojo.app.data.remote.dto.MenuDiarioRequestDto
import com.casajojo.app.data.remote.dto.MenuDiarioResponseDto
import com.casajojo.app.data.remote.dto.MenuDetalleRequestDto
import com.casajojo.app.data.remote.dto.MenuDetalleResponseDto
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

    // ==========================
    // CATEGORÍAS
    // ==========================

    @GET("api/categorias")
    suspend fun listarCategorias(): List<CategoriaResponseDto>

    @GET("api/categorias/activas")
    suspend fun listarCategoriasActivas(): List<CategoriaResponseDto>


    // ==========================
    // PLATOS
    // ==========================

    @GET("api/platos")
    suspend fun listarPlatos(): List<PlatoResponseDto>

    @GET("api/platos/disponibles")
    suspend fun listarPlatosDisponibles(): List<PlatoResponseDto>

    @GET("api/platos/{idPlato}")
    suspend fun buscarPlatoPorId(
        @Path("idPlato") idPlato: Int
    ): PlatoResponseDto

    @GET("api/platos/categoria/{codigoCategoria}")
    suspend fun listarPlatosPorCategoria(
        @Path("codigoCategoria") codigoCategoria: String
    ): List<PlatoResponseDto>

    @POST("api/platos")
    suspend fun crearPlato(
        @Body request: PlatoRequestDto
    ): PlatoResponseDto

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
    suspend fun eliminarPlato(
        @Path("idPlato") idPlato: Int
    ): Response<Unit>


    // ==========================
    // MENÚ DIARIO
    // ==========================

    @GET("api/menus")
    suspend fun listarMenus(): List<MenuDiarioResponseDto>

    @GET("api/menus/{idMenu}")
    suspend fun buscarMenuPorId(
        @Path("idMenu") idMenu: Int
    ): MenuDiarioResponseDto

    @GET("api/menus/fecha")
    suspend fun buscarMenuPorFecha(
        @Query("fechaMenu") fechaMenu: String
    ): MenuDiarioResponseDto

    @GET("api/menus/publicado")
    suspend fun obtenerMenuPublicado(
        @Query("fechaMenu") fechaMenu: String
    ): MenuDiarioResponseDto

    @POST("api/menus")
    suspend fun crearMenu(
        @Body request: MenuDiarioRequestDto
    ): MenuDiarioResponseDto

    @PUT("api/menus/{idMenu}")
    suspend fun actualizarMenu(
        @Path("idMenu") idMenu: Int,
        @Body request: MenuDiarioRequestDto
    ): MenuDiarioResponseDto

    @PATCH("api/menus/{idMenu}/publicar")
    suspend fun publicarMenu(
        @Path("idMenu") idMenu: Int
    ): MenuDiarioResponseDto

    @PATCH("api/menus/{idMenu}/cerrar")
    suspend fun cerrarMenu(
        @Path("idMenu") idMenu: Int
    ): MenuDiarioResponseDto

    @DELETE("api/menus/{idMenu}")
    suspend fun eliminarMenu(
        @Path("idMenu") idMenu: Int
    ): Response<Unit>


    // ==========================
    // DETALLES DEL MENÚ
    // ==========================

    @GET("api/menu-detalles/menu/{idMenu}")
    suspend fun listarDetallesMenu(
        @Path("idMenu") idMenu: Int
    ): List<MenuDetalleResponseDto>

    @GET("api/menu-detalles/menu/{idMenu}/disponibles")
    suspend fun listarDetallesDisponibles(
        @Path("idMenu") idMenu: Int
    ): List<MenuDetalleResponseDto>

    @POST("api/menu-detalles")
    suspend fun agregarDetalleMenu(
        @Body request: MenuDetalleRequestDto
    ): MenuDetalleResponseDto

    @PUT("api/menu-detalles/{idMenuDetalle}")
    suspend fun actualizarDetalleMenu(
        @Path("idMenuDetalle") idMenuDetalle: Int,
        @Body request: MenuDetalleRequestDto
    ): MenuDetalleResponseDto

    @PATCH("api/menu-detalles/{idMenuDetalle}/disponibilidad")
    suspend fun cambiarDisponibilidadDetalle(
        @Path("idMenuDetalle") idMenuDetalle: Int,
        @Query("disponible") disponible: Boolean
    ): MenuDetalleResponseDto

    @DELETE("api/menu-detalles/{idMenuDetalle}")
    suspend fun eliminarDetalleMenu(
        @Path("idMenuDetalle") idMenuDetalle: Int
    ): Response<Unit>
}