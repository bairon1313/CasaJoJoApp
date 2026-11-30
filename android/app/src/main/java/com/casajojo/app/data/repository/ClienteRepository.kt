package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.PedidoApiService
import com.casajojo.app.data.remote.RetrofitClient
import com.casajojo.app.data.remote.dto.ClienteRequestDto
import com.casajojo.app.data.remote.dto.ClienteResponseDto

class ClienteRepository(
    private val api: PedidoApiService = RetrofitClient.pedidoApi
) {

    // Recupera un cliente existente o registra uno nuevo.
    suspend fun ingresarCliente(
        nombre: String,
        telefono: String
    ): ClienteResponseDto {

        val solicitud = ClienteRequestDto(
            nombre = nombre,
            telefono = telefono,
            activo = true
        )

        return api.ingresarORegistrarCliente(solicitud)
    }
}