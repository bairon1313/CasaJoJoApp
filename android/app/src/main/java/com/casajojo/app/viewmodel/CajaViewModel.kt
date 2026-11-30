package com.casajojo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casajojo.app.data.repository.PedidoRepository
import com.casajojo.app.model.EstadoPedido
import com.casajojo.app.model.Pedido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

typealias ConteosEstadoMap = Map<EstadoPedido?, Int>

class CajaViewModel(
    private val repository: PedidoRepository = PedidoRepository.instancia
) : ViewModel() {

    private val _filtroEstado = MutableStateFlow<EstadoPedido?>(null)
    val filtroEstado = _filtroEstado.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    // Contadores reactivos por estado.
    val conteosPorEstado: StateFlow<ConteosEstadoMap> =
        repository.pedidos
            .map { lista ->

                buildMap<EstadoPedido?, Int> {

                    put(null, lista.size)

                    EstadoPedido.entries.forEach { estado ->

                        put(
                            estado,
                            lista.count { it.estado == estado }
                        )
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = mapOf(null to 0)
            )

    // Filtra y prioriza los pedidos pendientes.
    val pedidos: StateFlow<List<Pedido>> = combine(
        repository.pedidos,
        _filtroEstado
    ) { lista, filtro ->

        val filtrados = if (filtro == null) {
            lista
        } else {
            lista.filter { it.estado == filtro }
        }

        filtrados.sortedWith(
            compareBy<Pedido> {
                it.estado == EstadoPedido.ENTREGADO ||
                        it.estado == EstadoPedido.CANCELADO
            }
                .thenBy { it.fechaMenu }
                .thenBy { it.horaRetiro }
                .thenBy { it.id }
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Recupera los pedidos al iniciar el ViewModel.
    init {
        cargarPedidos()
    }

    fun cargarPedidos() {

        ejecutarOperacion {
            repository.cargarPedidos()
        }
    }

    fun seleccionarFiltro(estado: EstadoPedido?) {
        _filtroEstado.value = estado
    }

    // Avanza al siguiente estado permitido.
    fun avanzarEstado(pedido: Pedido) {

        val siguiente = pedido.estado.siguienteEstado() ?: return

        cambiarEstado(pedido.id, siguiente)
    }

    // Impide retroceder el estado de un pedido.
    fun retrocederEstado(pedido: Pedido) {

        _error.value =
            "No se puede retroceder el estado del pedido #${pedido.id}"
    }

    fun marcarEnPreparacion(idPedido: Int) {

        cambiarEstado(
            idPedido,
            EstadoPedido.EN_PREPARACION
        )
    }

    fun marcarComoListo(idPedido: Int) {

        cambiarEstado(
            idPedido,
            EstadoPedido.LISTO
        )
    }

    fun marcarEntregado(idPedido: Int) {

        cambiarEstado(
            idPedido,
            EstadoPedido.ENTREGADO
        )
    }

    // Valida la transición antes de enviarla al backend.
    fun cambiarEstado(
        idPedido: Int,
        nuevoEstado: EstadoPedido
    ) {

        if (_cargando.value) return

        val pedido = repository.pedidos.value
            .firstOrNull { it.id == idPedido }

        if (pedido == null) {

            _error.value = "Pedido no encontrado"

            return
        }

        if (pedido.estado.siguienteEstado() != nuevoEstado) {

            _error.value = "El cambio de estado no está permitido"

            return
        }

        ejecutarOperacion {

            repository.actualizarEstado(
                idPedido,
                nuevoEstado
            )
        }
    }

    // Limpia el mensaje de error.
    fun limpiarError() {
        _error.value = null
    }

    // Centraliza las corrutinas y el manejo de errores.
    private fun ejecutarOperacion(
        operacion: suspend () -> Unit
    ) {

        if (_cargando.value) return

        _cargando.value = true
        _error.value = null

        viewModelScope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _error.value = when (e.code()) {

                    400 -> "La operación no está permitida"

                    404 -> "Pedido no encontrado"

                    409 -> "Conflicto con el estado actual del pedido"

                    503 -> "Servicio temporalmente no disponible"

                    else -> "Error del servidor: ${e.code()}"
                }

            } catch (e: IOException) {

                _error.value = "No se pudo conectar con el servidor"

            } catch (e: Exception) {

                _error.value = e.message ?: "Error inesperado"

            } finally {

                _cargando.value = false
            }
        }
    }
}