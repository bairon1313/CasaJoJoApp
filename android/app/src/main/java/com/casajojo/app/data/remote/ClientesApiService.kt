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

interface ClientesApiService {

    // --- CLIENTES ---
    @GET("api/clientes")
    suspend fun listarClientes(): List<ClienteResponseDto>

    @POST("api/clientes/ingreso")
    suspend fun ingresarORegistrarCliente(@Body request: ClienteRequestDto): ClienteResponseDto

    // --- PEDIDOS / COMANDAS ---
    @GET("api/pedidos")
    suspend fun listarPedidos(): List<PedidoResponseDto>

    @GET("api/pedidos/estado/{estado}")
    suspend fun listarPedidosPorEstado(@Path("estado") estado: String): List<PedidoResponseDto>

    @POST("api/pedidos")
    suspend fun crearPedido(@Body request: PedidoRequestDto): PedidoResponseDto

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

    @DELETE("api/pedidos/{idPedido}")
    suspend fun eliminarPedido(@Path("idPedido") idPedido: Int): Response<Unit>
}