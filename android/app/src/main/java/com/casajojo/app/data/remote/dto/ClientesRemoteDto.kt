package com.casajojo.app.data.remote.dto

data class ClienteRequestDto(
    val nombre: String,
    val telefono: String,
    val esPerfilEmpresa: Boolean = false,
    val nombreEmpresa: String = "",
    val activo: Boolean = true
)

data class ClienteResponseDto(
    val idCliente: Int,
    val nombre: String,
    val telefono: String,
    val esPerfilEmpresa: Boolean,
    val nombreEmpresa: String,
    val activo: Boolean
)

data class PedidoDetalleRequestDto(
    val idPlato: Int,
    val nombrePlato: String,
    val categoriaPlato: String,
    val precioUnitario: Int,
    val cantidad: Int = 1
)

data class PedidoRequestDto(
    val idCliente: Int,
    val tipoCombinacion: String,
    val porcionDobleEnsalada: Boolean,
    val horaRetiro: String,
    val observaciones: String,
    val detalles: List<PedidoDetalleRequestDto>
)

data class PedidoDetalleResponseDto(
    val idPedidoDetalle: Int,
    val idPlato: Int,
    val nombrePlato: String,
    val categoriaPlato: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val subtotal: Int
)

data class PedidoResponseDto(
    val idPedido: Int,
    val idCliente: Int,
    val nombreCliente: String,
    val telefonoCliente: String,
    val esPerfilEmpresa: Boolean,
    val nombreEmpresa: String,
    val tipoCombinacion: String,
    val porcionDobleEnsalada: Boolean,
    val horaRetiro: String,
    val observaciones: String,
    val precioTotal: Int,
    val estado: String,
    val fechaCreacion: String,
    val detalles: List<PedidoDetalleResponseDto> = emptyList()
)