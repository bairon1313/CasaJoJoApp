package com.casajojo.app.data.repository

import com.casajojo.app.data.remote.PedidoApiService
import com.casajojo.app.data.remote.RetrofitClient
import com.casajojo.app.data.remote.dto.PedidoRequestDto
import com.casajojo.app.data.remote.dto.PedidoDetalleRequestDto
import com.casajojo.app.data.remote.dto.PedidoResponseDto
import com.casajojo.app.model.EstadoPedido
import com.casajojo.app.model.Pedido
import com.casajojo.app.model.Plato
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

class PedidoRepository(
    private val api: PedidoApiService = RetrofitClient.pedidoApi
) {

    // Instancia compartida para las pantallas de la aplicación.
    companion object {
        val instancia: PedidoRepository by lazy {
            PedidoRepository()
        }
    }

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    // Recupera todos los pedidos registrados.
    suspend fun cargarPedidos() {

        _pedidos.value = api.listarPedidos()
            .map { convertirPedido(it) }
    }

    // Recupera los pedidos de una jornada.
    suspend fun cargarPedidosPorJornada(fecha: String) {

        _pedidos.value = api.listarPedidosPorJornada(fecha)
            .map { convertirPedido(it) }
    }

    // Recupera el historial de un cliente.
    suspend fun obtenerPedidosCliente(idCliente: Int): List<Pedido> {

        return api.listarPedidosPorCliente(idCliente)
            .map { convertirPedido(it) }
    }

    // Registra un pedido en el backend.
    suspend fun agregarPedido(pedido: Pedido): Pedido {

        val solicitud = crearSolicitud(pedido)

        val registrado = convertirPedido(
            api.crearPedido(solicitud)
        )

        actualizarLista(registrado)

        return registrado
    }

    // Modifica un pedido existente.
    suspend fun editarPedido(pedido: Pedido): Pedido {

        val actualizado = convertirPedido(
            api.actualizarPedido(
                pedido.id,
                crearSolicitud(pedido)
            )
        )

        actualizarLista(actualizado)

        return actualizado
    }

    // Actualiza el estado del pedido.
    suspend fun actualizarEstado(
        idPedido: Int,
        nuevoEstado: EstadoPedido
    ) {

        val actualizado = convertirPedido(
            api.cambiarEstadoPedido(
                idPedido,
                nuevoEstado.name
            )
        )

        actualizarLista(actualizado)
    }

    // Cancela un pedido según las reglas del backend.
    suspend fun cancelarPedido(idPedido: Int) {

        val actualizado = convertirPedido(
            api.cancelarPedido(idPedido)
        )

        actualizarLista(actualizado)
    }

    // Eliminación lógica del pedido.
    suspend fun eliminarPedido(idPedido: Int) {

        val respuesta = api.eliminarPedido(idPedido)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        cargarPedidos()
    }

    // Construye la solicitud agrupando las cantidades.
    private fun crearSolicitud(pedido: Pedido): PedidoRequestDto {

        require(pedido.idCliente > 0) {
            "Cliente no identificado"
        }

        require(pedido.idMenu > 0) {
            "Menú no identificado"
        }

        require(pedido.fechaMenu.isNotBlank()) {
            "Fecha del menú no válida"
        }

        require(pedido.platosSeleccionados.isNotEmpty()) {
            "El pedido debe contener al menos un plato"
        }

        val detalles = pedido.platosSeleccionados
            .groupingBy { plato ->

                require(plato.idMenu == pedido.idMenu) {
                    "El plato no pertenece al menú seleccionado"
                }

                requireNotNull(plato.idMenuDetalle) {
                    "El plato no pertenece al menú diario"
                }
            }
            .eachCount()
            .map { (idMenuDetalle, cantidad) ->

                PedidoDetalleRequestDto(
                    idMenuDetalle = idMenuDetalle,
                    cantidad = cantidad
                )
            }

        return PedidoRequestDto(
            idCliente = pedido.idCliente,
            idMenu = pedido.idMenu,
            fechaMenu = pedido.fechaMenu,
            tipoCombinacion = pedido.tipoCombinacion,
            porcionDobleEnsalada = pedido.porcionDobleEnsalada,
            horaRetiro = pedido.horaRetiro,
            observaciones = pedido.observaciones,
            detalles = detalles
        )
    }

    // Convierte la respuesta del servidor al modelo Android.
    private fun convertirPedido(dto: PedidoResponseDto): Pedido {

        val platos = dto.detalles.flatMap { detalle ->

            List(detalle.cantidad) {

                Plato(
                    id = detalle.idPlato,
                    nombre = detalle.nombrePlato,
                    precio = detalle.precioUnitario,
                    categoria = detalle.categoriaPlato,
                    disponible = true,
                    idMenuDetalle = detalle.idMenuDetalle,
                    idMenu = dto.idMenu
                )
            }
        }

        return Pedido(
            id = dto.idPedido,
            nombreCliente = dto.nombreCliente,
            telefonoCliente = dto.telefonoCliente,
            platosSeleccionados = platos,
            observaciones = dto.observaciones,
            horaRetiro = dto.horaRetiro,
            estado = EstadoPedido.valueOf(dto.estado),
            idCliente = dto.idCliente,
            idMenu = dto.idMenu,
            fechaMenu = dto.fechaMenu,
            tipoCombinacion = dto.tipoCombinacion,
            porcionDobleEnsalada = dto.porcionDobleEnsalada,
            precioTotal = dto.precioTotal,
            pedidoMasivo = dto.pedidoMasivo,
            fechaCreacion = dto.fechaCreacion,
            fechaActualizacion = dto.fechaActualizacion
        )
    }

    // Sincroniza la lista local con la respuesta del backend.
    private fun actualizarLista(pedido: Pedido) {

        _pedidos.update { lista ->

            if (lista.any { it.id == pedido.id }) {

                lista.map {
                    if (it.id == pedido.id) pedido else it
                }

            } else {

                lista + pedido
            }
        }
    }
}