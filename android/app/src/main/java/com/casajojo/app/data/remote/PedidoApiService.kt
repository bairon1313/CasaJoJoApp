package com.casajojo.app.data.remote

import com.casajojo.app.data.remote.dto.ClienteRequestDto
import com.casajojo.app.data.remote.dto.ClienteResponseDto
import com.casajojo.app.data.remote.dto.PedidoRequestDto
import com.casajojo.app.data.remote.dto.PedidoResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PedidoApiService {

    // ==========================
    // CLIENTES
    // ==========================

    @GET("api/clientes")
    suspend fun listarClientes(): List<ClienteResponseDto>

    @GET("api/clientes/activos")
    suspend fun listarClientesActivos(): List<ClienteResponseDto>

    @GET("api/clientes/{idCliente}")
    suspend fun buscarClientePorId(
        @Path("idCliente") idCliente: Int
    ): ClienteResponseDto

    @GET("api/clientes/telefono/{telefono}")
    suspend fun buscarClientePorTelefono(
        @Path("telefono") telefono: String
    ): ClienteResponseDto

    @GET("api/clientes/buscar")
    suspend fun buscarClientesPorNombre(
        @Query("nombre") nombre: String
    ): List<ClienteResponseDto>

    @POST("api/clientes")
    suspend fun crearCliente(
        @Body request: ClienteRequestDto
    ): ClienteResponseDto

    @POST("api/clientes/ingreso")
    suspend fun ingresarORegistrarCliente(
        @Body request: ClienteRequestDto
    ): ClienteResponseDto

    @PUT("api/clientes/{idCliente}")
    suspend fun actualizarCliente(
        @Path("idCliente") idCliente: Int,
        @Body request: ClienteRequestDto
    ): ClienteResponseDto

    @PATCH("api/clientes/{idCliente}/estado")
    suspend fun cambiarEstadoCliente(
        @Path("idCliente") idCliente: Int,
        @Query("activo") activo: Boolean
    ): ClienteResponseDto

    @DELETE("api/clientes/{idCliente}")
    suspend fun eliminarCliente(
        @Path("idCliente") idCliente: Int
    ): Response<Unit>


    // ==========================
    // PEDIDOS
    // ==========================

    @GET("api/pedidos")
    suspend fun listarPedidos(): List<PedidoResponseDto>

    @GET("api/pedidos/{idPedido}")
    suspend fun buscarPedidoPorId(
        @Path("idPedido") idPedido: Int
    ): PedidoResponseDto

    @GET("api/pedidos/estado/{estado}")
    suspend fun listarPedidosPorEstado(
        @Path("estado") estado: String
    ): List<PedidoResponseDto>

    @GET("api/pedidos/cliente/{idCliente}")
    suspend fun listarPedidosPorCliente(
        @Path("idCliente") idCliente: Int
    ): List<PedidoResponseDto>

    @GET("api/pedidos/jornada")
    suspend fun listarPedidosPorJornada(
        @Query("fechaMenu") fechaMenu: String
    ): List<PedidoResponseDto>

    @GET("api/pedidos/jornada/estado")
    suspend fun listarPedidosPorJornadaYEstado(
        @Query("fechaMenu") fechaMenu: String,
        @Query("estado") estado: String
    ): List<PedidoResponseDto>

    @GET("api/pedidos/operativos")
    suspend fun listarPedidosOperativos(
        @Query("fechaMenu") fechaMenu: String? = null
    ): List<PedidoResponseDto>

    @POST("api/pedidos")
    suspend fun crearPedido(
        @Body request: PedidoRequestDto
    ): PedidoResponseDto

    @PUT("api/pedidos/{idPedido}")
    suspend fun actualizarPedido(
        @Path("idPedido") idPedido: Int,
        @Body request: PedidoRequestDto
    ): PedidoResponseDto

    @PATCH("api/pedidos/{idPedido}/estado")
    suspend fun cambiarEstadoPedido(
        @Path("idPedido") idPedido: Int,
        @Query("estado") estado: String
    ): PedidoResponseDto

    @PATCH("api/pedidos/{idPedido}/cancelar")
    suspend fun cancelarPedido(
        @Path("idPedido") idPedido: Int
    ): PedidoResponseDto

    @DELETE("api/pedidos/{idPedido}")
    suspend fun eliminarPedido(
        @Path("idPedido") idPedido: Int
    ): Response<Unit>
}