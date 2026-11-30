package com.casajojo.app.model

data class Pedido(
    val id: Int=0,
    val nombreCliente: String,
    val telefonoCliente: String,
    val platosSeleccionados: List<Plato>,
    val observaciones: String="",
    val horaRetiro: String,
    val estado: EstadoPedido= EstadoPedido.RECIBIDO,

    // Identificadores del backend.
    val idCliente: Int = 0,
    val idMenu: Int = 0,
    val fechaMenu: String = "",

    // Información del pedido.
    val tipoCombinacion: String = "ESTANDAR",
    val porcionDobleEnsalada: Boolean = false,
    val precioTotal: Long = 0L,
    val pedidoMasivo: Boolean = false,
    val fechaCreacion: String = "",
    val fechaActualizacion: String = ""
)
