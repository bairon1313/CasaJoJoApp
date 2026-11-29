package com.casajojo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.repository.PedidoRepository
import com.casajojo.app.model.EstadoPedido
import com.casajojo.app.model.Pedido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

typealias ConteosEstadoMap = Map<EstadoPedido?, Int>

class CajaViewModel : ViewModel() {

    private val _filtroEstado = MutableStateFlow<EstadoPedido?>(null)
    val filtroEstado: StateFlow<EstadoPedido?> = _filtroEstado.asStateFlow()

    // Contadores reactivos para los chips de filtro (clave null = Todos)
    val conteosPorEstado: StateFlow<ConteosEstadoMap> = PedidoRepository.pedidos
        .map { lista ->
            buildMap {
                put(null, lista.size)
                EstadoPedido.entries.forEach { estado ->
                    put(estado, lista.count { it.estado == estado })
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = mapOf(null to 0)
        )

    // Pedidos filtrados: activos arriba por hora de retiro y entregados al final
    val pedidos: StateFlow<List<Pedido>> = combine(
        PedidoRepository.pedidos,
        _filtroEstado
    ) { lista, filtro ->
        val filtrados = if (filtro == null) lista else lista.filter { it.estado == filtro }
        filtrados.sortedWith(
            compareBy<Pedido> { it.estado == EstadoPedido.ENTREGADO }
                .thenBy { it.horaRetiro }
                .thenBy { it.id }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun seleccionarFiltro(estado: EstadoPedido?) {
        _filtroEstado.value = estado
    }

    fun avanzarEstado(pedido: Pedido) {
        val siguiente = pedido.estado.siguienteEstado() ?: return
        cambiarEstado(pedido.id, siguiente)
    }

    fun retrocederEstado(pedido: Pedido) {
        val anterior = pedido.estado.estadoAnterior() ?: return
        cambiarEstado(pedido.id, anterior)
    }

    fun marcarEnPreparacion(idPedido: Int) {
        cambiarEstado(idPedido, EstadoPedido.EN_PREPARACION)
    }

    fun marcarComoListo(idPedido: Int) {
        cambiarEstado(idPedido, EstadoPedido.LISTO)
    }

    fun marcarEntregado(idPedido: Int) {
        cambiarEstado(idPedido, EstadoPedido.ENTREGADO)
    }

    fun cambiarEstado(idPedido: Int, nuevoEstado: EstadoPedido) {
        PedidoRepository.actualizarEstado(idPedido, nuevoEstado)
    }
}